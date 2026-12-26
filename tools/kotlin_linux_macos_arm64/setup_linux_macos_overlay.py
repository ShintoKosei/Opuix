#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Generic, cache-aware Linux -> macOS arm64 Kotlin/Native overlay provisioner.

Sets up (or refreshes from warm cache) a self-contained Kotlin/Native cross-linking
overlay directory so a Linux x86_64 host can link native `macos_arm64` executables
and libraries using Apple CLT Swift/Clang resources + LLVM 18 Darwin tools.

On every run (both cold miss and warm cache hit):
1. Creates `<work-dir>/apple-usr/lib/swift` and `<work-dir>/apple-usr/lib/clang`
   pointing at the active runner's Apple CLT Swift/Clang resources.
2. Runs `scripts/toolchain.py` to build `<work-dir>/apple-toolchain`.
3. On warm cache hit, refreshes `kn/konan/konan.properties` idempotently with the
   current runner's SDKROOT, APPLE_TOOLCHAIN, and `--min-macos` deployment target.
4. On cold cache miss, stores downloaded Kotlin/Native `.tar.gz` archives and
   Maven build inputs in `--archive-cache-dir` (outside `<work-dir>`), runs
   `scripts/build_fast.py` and `scripts/prepare.py`, and writes a cache stamp.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

_BASE = Path(__file__).resolve().parent
_SCRIPTS = _BASE / "scripts"
sys.path.insert(0, str(_SCRIPTS))

import macho as macho_mod  # noqa: E402
import prepare as prepare_mod  # noqa: E402
import sdk as sdk_mod  # noqa: E402


def _sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def _patch_fingerprint(kotlin_version: str) -> str:
    h = hashlib.sha256()
    for rel in (f"kotlin-{kotlin_version}.patch", "xtool-libclang.patch"):
        p = _BASE / rel
        if not p.is_file():
            raise RuntimeError(f"Missing overlay patch file: {p}")
        h.update(rel.encode("utf-8"))
        h.update(b"\0")
        h.update(_sha256_file(p).encode("ascii"))
        h.update(b"\n")
    return h.hexdigest()


def _remove_path(path: Path) -> None:
    if not os.path.lexists(path):
        return
    if path.is_symlink() or path.is_file():
        path.unlink()
    elif hasattr(os.path, "isjunction") and os.path.isjunction(path):
        os.rmdir(path)
    else:
        shutil.rmtree(path)


def _symlink_dir(target: Path, link_path: Path) -> None:
    _remove_path(link_path)
    link_path.parent.mkdir(parents=True, exist_ok=True)
    try:
        os.symlink(target, link_path, target_is_directory=True)
    except OSError:
        if os.name == "nt":
            res = subprocess.run(
                ["cmd.exe", "/c", "mklink", "/J", str(link_path), str(target)],
                capture_output=True,
                text=True,
            )
            if res.returncode == 0 and link_path.exists():
                return
        shutil.copytree(target, link_path, symlinks=True)


def _detect_llvm_home(raw: str | None) -> Path:
    if raw and raw.strip():
        cand = Path(raw.strip()).expanduser().resolve()
        if not cand.is_dir():
            raise RuntimeError(f"LLVM home directory does not exist: {cand}")
        return cand
    for candidate in (Path("/usr/lib/llvm-18"), Path("/usr/lib/llvm-19"), Path("/usr/lib/llvm-20"), Path("/usr")):
        bin_dir = candidate / "bin"
        if not bin_dir.is_dir():
            continue
        for probe in ("ld64.lld", "ld64.lld-18", "ld64.lld-19", "ld64.lld-20", "clang-18", "clang-19", "clang-20", "clang"):
            if (bin_dir / probe).is_file():
                return candidate
    raise RuntimeError(
        "Unable to locate LLVM home directory; pass --llvm-home or set LLVM_HOME (e.g. /usr or /usr/lib/llvm-18)"
    )


def _detect_clt_swift_dir(raw: str | None, sdkroot: Path | None) -> Path:
    candidates: list[Path] = []
    if raw and raw.strip():
        candidates.append(Path(raw.strip()).expanduser())
    env_clt = (os.environ.get("CLT_SWIFT_DIR") or "").strip()
    if env_clt:
        candidates.append(Path(env_clt).expanduser())
    for key in ("SWIFT_RESOURCE_DIR_MACOS", "SWIFT_RESOURCE_DIR"):
        env_swift_res = (os.environ.get(key) or "").strip()
        if env_swift_res:
            p = Path(env_swift_res).expanduser()
            candidates.append(p)
            candidates.append(p.parent)
    if sdkroot is not None:
        candidates.append(sdkroot.parent / "clt-swift")
        candidates.append(sdkroot.parent.parent / "clt-swift")

    for cand in candidates:
        if not cand.is_dir():
            continue
        if (cand / "swift").is_dir() or (cand / "lib" / "swift").is_dir():
            return cand.resolve()

    raise RuntimeError(
        "Unable to locate Apple CLT Swift resource directory; pass --clt-swift-dir or set CLT_SWIFT_DIR "
        "(expected a directory containing swift/ and clang/)"
    )


def _has_versioned_clang_subdir(clang_dir: Path) -> bool:
    if not clang_dir.is_dir():
        return False
    for child in clang_dir.iterdir():
        if child.is_dir() and ((child / "lib" / "darwin").is_dir() or (child / "include").is_dir()):
            return True
    return False


def stage_apple_usr(work_dir: Path, clt_swift_dir: Path) -> Path:
    """Create `<work-dir>/apple-usr/lib/{swift,clang}` symlinks pointing into `clt_swift_dir`.

    When `clt_swift_dir` contains a versioned `clang/<ver>/` directory (the layout produced by
    Apple CLT extraction and Xcode toolchains), `<work>/apple-usr/lib/clang` links to
    `<clt-swift>/clang` so Kotlin/Native's MacOSBasedLinker finds
    `lib/clang/<ver>/lib/darwin/libclang_rt.osx.a`, while `swift/clang` resolves builtin headers.
    Otherwise falls back to `<clt-swift>/swift/clang` (wrapping in a version subdir if it directly
    contains `lib/darwin`).
    """
    lib_root = clt_swift_dir if (clt_swift_dir / "swift").is_dir() else (clt_swift_dir / "lib")
    swift_src = lib_root / "swift"
    if not swift_src.is_dir():
        raise RuntimeError(f"Missing swift/ directory under CLT Swift dir: {clt_swift_dir}")

    apple_usr = work_dir / "apple-usr"
    apple_usr_lib = apple_usr / "lib"
    apple_usr_lib.mkdir(parents=True, exist_ok=True)

    _symlink_dir(swift_src.resolve(), apple_usr_lib / "swift")

    clang_parent = lib_root / "clang"
    swift_clang = swift_src / "clang"
    clang_dst = apple_usr_lib / "clang"

    if _has_versioned_clang_subdir(clang_parent):
        _symlink_dir(clang_parent.resolve(), clang_dst)
    elif swift_clang.is_dir():
        resolved_sc = swift_clang.resolve()
        if (resolved_sc / "lib" / "darwin").is_dir() and not _has_versioned_clang_subdir(resolved_sc):
            _remove_path(clang_dst)
            clang_dst.mkdir(parents=True, exist_ok=True)
            _symlink_dir(resolved_sc, clang_dst / "current")
        else:
            _symlink_dir(resolved_sc, clang_dst)
    else:
        raise RuntimeError(
            f"Missing clang headers/runtime under {clt_swift_dir} "
            "(expected either clang/<ver>/ or swift/clang/)"
        )

    stddef = apple_usr_lib / "swift" / "clang" / "include" / "stddef.h"
    if not stddef.is_file():
        raise RuntimeError(f"Missing Apple builtin clang header after staging: {stddef}")

    return apple_usr


def _is_warm_cache(
    work_dir: Path,
    kotlin_version: str,
    targets: list[str],
    expected_patch_fp: str,
) -> bool:
    stamp_path = work_dir / ".overlay-stamp.json"
    if not stamp_path.is_file():
        return False
    try:
        stamp = json.loads(stamp_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return False
    if stamp.get("kotlin_version") != kotlin_version:
        return False
    if stamp.get("patch_fingerprint") != expected_patch_fp:
        return False
    cached_targets = set(stamp.get("targets") or [])
    if not set(targets).issubset(cached_targets):
        return False

    konanc = work_dir / "kn" / "bin" / ("konanc.bat" if os.name == "nt" else "konanc")
    props = work_dir / "kn" / "konan" / "konan.properties"
    if not (work_dir / "patched-utils.jar").is_file() or not konanc.is_file() or not props.is_file():
        return False

    for target in targets:
        if not (work_dir / "kn" / "konan" / "targets" / target).is_dir():
            return False
        if not (work_dir / "kn" / "klib" / "platform" / target).is_dir():
            return False

    for comp in ("kotlin-native-utils", "kotlin-compiler-embeddable"):
        mod_dir = work_dir / "maven" / "org/jetbrains/kotlin" / comp / kotlin_version
        for ext in ("jar", "pom"):
            if not (mod_dir / f"{comp}-{kotlin_version}.{ext}").is_file():
                return False

    return True


def _write_stamp(
    work_dir: Path,
    kotlin_version: str,
    targets: list[str],
    patch_fp: str,
) -> None:
    stamp_path = work_dir / ".overlay-stamp.json"
    payload = {
        "kotlin_version": kotlin_version,
        "targets": list(targets),
        "patch_fingerprint": patch_fp,
    }
    tmp = stamp_path.with_name(f"{stamp_path.name}.{os.getpid()}.tmp")
    tmp.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
    os.replace(tmp, stamp_path)


def _write_env_file(path: Path, values: dict[str, str]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("a", encoding="utf-8", newline="\n") as fh:
        for k, v in values.items():
            fh.write(f"{k}={v}\n")


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Provision or refresh a cached Linux -> Apple (macos_arm64) Kotlin/Native overlay."
    )
    parser.add_argument(
        "--work-dir",
        default=os.environ.get("XTOOL_WORK"),
        help="Overlay working/cache directory (env fallback: XTOOL_WORK)",
    )
    parser.add_argument(
        "--kotlin-version",
        default=os.environ.get("KOTLIN_VERSION") or "2.5.0",
        help="Kotlin/Native release version (env fallback: KOTLIN_VERSION, default: 2.5.0)",
    )
    parser.add_argument(
        "--target",
        default=(os.environ.get("XTOOL_KONAN_TARGETS") or os.environ.get("XTOOL_KONAN_TARGET") or "macos_arm64"),
        help="Konan target or comma-separated list (env fallback: XTOOL_KONAN_TARGETS / XTOOL_KONAN_TARGET, default: macos_arm64)",
    )
    parser.add_argument(
        "--sdkroot",
        default=None,
        help="Apple SDK root directory (env fallback: MACOSX_SDKROOT / SDKROOT / XTOOL_APPLE_SDKROOT)",
    )
    parser.add_argument(
        "--clt-swift-dir",
        default=None,
        help="Extracted Apple CLT Swift/Clang resource directory (env fallback: CLT_SWIFT_DIR or <sdkroot>/../clt-swift)",
    )
    parser.add_argument(
        "--llvm-home",
        default=os.environ.get("LLVM_HOME"),
        help="LLVM installation root containing bin/ld64.lld etc. (env fallback: LLVM_HOME, default: auto-detect)",
    )
    parser.add_argument(
        "--min-macos",
        default=(os.environ.get("MACOS_MIN") or os.environ.get("MACOSX_DEPLOYMENT_TARGET") or "13.0"),
        help="Minimum macOS deployment version (env fallback: MACOS_MIN / MACOSX_DEPLOYMENT_TARGET, default: 13.0)",
    )
    parser.add_argument(
        "--archive-cache-dir",
        default=os.environ.get("KOTLIN_RELEASE_ARCHIVES"),
        help="Directory outside --work-dir for downloaded .tar.gz archives on cold miss (env fallback: KOTLIN_RELEASE_ARCHIVES)",
    )
    parser.add_argument(
        "--write-env",
        default=None,
        help="Optional KEY=VALUE file (e.g. GITHUB_ENV) to append resolved overlay variables",
    )
    parser.add_argument(
        "--force-rebuild",
        action="store_true",
        help="Force a cold rebuild even when a warm cache is present",
    )
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)

    if not args.work_dir or not str(args.work_dir).strip():
        raise SystemExit("setup_linux_macos_overlay.py: --work-dir or XTOOL_WORK is required")
    work_dir = Path(args.work_dir).expanduser().resolve()
    work_dir.mkdir(parents=True, exist_ok=True)

    kotlin_version = str(args.kotlin_version).strip()
    if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+(-[A-Za-z0-9._-]+)?", kotlin_version):
        raise SystemExit(f"Invalid --kotlin-version: {kotlin_version!r}")

    try:
        targets = sdk_mod.parse_targets(raw=str(args.target))
        min_macos = macho_mod.normalize_macos_min(str(args.min_macos), default="13.0")
        ios_min = macho_mod.normalize_ios_min(os.environ.get("IOS_MIN"), default="17.0")
    except ValueError as exc:
        raise SystemExit(str(exc)) from exc

    child_env = dict(os.environ)
    if args.sdkroot and str(args.sdkroot).strip():
        explicit_sdk = Path(args.sdkroot).expanduser().resolve()
        if not explicit_sdk.is_dir():
            raise SystemExit(f"Missing --sdkroot directory: {explicit_sdk}")
        child_env["SDKROOT"] = str(explicit_sdk)
        child_env["XTOOL_APPLE_SDKROOT"] = str(explicit_sdk)
        if targets == ["macos_arm64"]:
            child_env["MACOSX_SDKROOT"] = str(explicit_sdk)
            child_env["XTOOL_MACOS_SDKROOT"] = str(explicit_sdk)

    sdk_roots: dict[str, Path] = {}
    sdk_versions: dict[str, str] = {}
    for target in targets:
        try:
            t_sdk = sdk_mod.resolve_sdk_for_target(target, targets, env=child_env)
            if not t_sdk.is_dir():
                raise SystemExit(f"Missing required SDK directory for {target}: {t_sdk}")
            t_ver = sdk_mod.validate_sdk(t_sdk, target, env=child_env)
        except ValueError as exc:
            raise SystemExit(str(exc)) from exc
        sdk_roots[target] = t_sdk
        sdk_versions[target] = t_ver

    primary_sdk = sdk_roots[targets[0]]
    clt_swift_dir = _detect_clt_swift_dir(args.clt_swift_dir, primary_sdk)
    llvm_home = _detect_llvm_home(args.llvm_home)

    if args.archive_cache_dir and str(args.archive_cache_dir).strip():
        archive_cache_dir = Path(args.archive_cache_dir).expanduser().resolve()
    else:
        tmp_base = Path(os.environ.get("RUNNER_TEMP") or tempfile.gettempdir()).expanduser().resolve()
        archive_cache_dir = tmp_base / f"kn-release-archives-{kotlin_version}"

    # 1. Stage <work>/apple-usr/lib/{swift,clang} symlinks for this runner
    apple_usr = stage_apple_usr(work_dir, clt_swift_dir)

    # 2. Construct <work>/apple-toolchain executable view via toolchain.py
    apple_tc = work_dir / "apple-toolchain"
    subprocess.run(
        [sys.executable, str(_SCRIPTS / "toolchain.py"), str(apple_tc), str(llvm_home), str(apple_usr)],
        check=True,
        env=child_env,
    )

    host_key = "mingw_x64" if os.name == "nt" else "linux_x64"
    patch_fp = _patch_fingerprint(kotlin_version)

    # 3. Warm cache hit vs cold miss
    if not args.force_rebuild and _is_warm_cache(work_dir, kotlin_version, targets, patch_fp):
        props_file = work_dir / "kn" / "konan" / "konan.properties"
        prepare_mod.write_konan_properties_overlay(
            props_file,
            host_key=host_key,
            apple_tc=apple_tc,
            targets=targets,
            sdk_roots=sdk_roots,
            sdk_versions=sdk_versions,
            ios_min=ios_min,
            macos_min=min_macos,
        )
        print(
            f"[overlay] Warm cache hit at {work_dir}; refreshed toolchain view and konan.properties "
            f"(targets={','.join(targets)}, min_macos={min_macos}).",
            flush=True,
        )
    else:
        archive_cache_dir.mkdir(parents=True, exist_ok=True)
        child_env.update(
            {
                "XTOOL_WORK": str(work_dir),
                "KOTLIN_VERSION": kotlin_version,
                "XTOOL_KONAN_TARGET": targets[0],
                "XTOOL_KONAN_TARGETS": ",".join(targets),
                "APPLE_TOOLCHAIN": str(apple_tc),
                "LLVM_HOME": str(llvm_home),
                "MACOS_MIN": min_macos,
                "IOS_MIN": ios_min,
                "KOTLIN_RELEASE_ARCHIVES": str(archive_cache_dir),
            }
        )
        if "KOTLIN_MAVEN_CACHE" not in child_env:
            child_env["KOTLIN_MAVEN_CACHE"] = str(archive_cache_dir / "maven-cache")

        print(
            f"[overlay] Cold cache miss at {work_dir}; building Kotlin {kotlin_version} overlay "
            f"(archives -> {archive_cache_dir})...",
            flush=True,
        )
        subprocess.run([sys.executable, str(_SCRIPTS / "build_fast.py")], check=True, env=child_env)
        subprocess.run([sys.executable, str(_SCRIPTS / "prepare.py")], check=True, env=child_env)
        src_tmp = work_dir / "src"
        if src_tmp.is_dir():
            shutil.rmtree(src_tmp, ignore_errors=True)
        _write_stamp(work_dir, kotlin_version, targets, patch_fp)
        print(f"[overlay] Cold build complete at {work_dir}.", flush=True)

    exported = {
        "XTOOL_WORK": str(work_dir),
        "APPLE_TOOLCHAIN": str(apple_tc),
        "KOTLIN_VERSION": kotlin_version,
        "XTOOL_KONAN_TARGET": targets[0],
        "XTOOL_KONAN_TARGETS": ",".join(targets),
        "MACOS_MIN": min_macos,
        "SDKROOT": str(primary_sdk),
        "LLVM_HOME": str(llvm_home),
    }
    if "macos_arm64" in sdk_roots:
        exported["MACOSX_SDKROOT"] = str(sdk_roots["macos_arm64"])

    if args.write_env:
        _write_env_file(Path(args.write_env), exported)

    print(
        f"[overlay] Ready: XTOOL_WORK={work_dir} APPLE_TOOLCHAIN={apple_tc} "
        f"SDKROOT={primary_sdk} MACOS_MIN={min_macos}",
        flush=True,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
