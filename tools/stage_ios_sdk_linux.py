#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Streaming pure-Linux iPhoneOS SDK stager and scrubber for Opuix CI.

Streams either a dedicated `iphoneos-sdk.tar.zst` (IOS_SDK_ARCHIVE_URL) or a
slim `xcode-slim.tar.zst` (XCODE_ARCHIVE_URL) directly through `zstd -dc | tar`
so the full Xcode archive is never written to disk, verifies optional SHA-256
with constant-time comparison, stages `iPhoneOS.sdk` + sibling
`usr/lib/swift/iphoneos` + bridged `libclang_rt.ios*.a`, exports
`IPHONEOS_SDKROOT` to `$GITHUB_ENV`, and cleans everything unconditionally.

Usage:
    python3 tools/stage_ios_sdk_linux.py stage
    python3 tools/stage_ios_sdk_linux.py cleanup
    python3 tools/stage_ios_sdk_linux.py --self-test
"""

from __future__ import annotations

import hashlib
import hmac
import io
import json
import os
import shutil
import subprocess
import sys
import tarfile
import tempfile
from pathlib import Path
from typing import Mapping, Sequence

CHUNK_SIZE = 1 << 20  # 1 MiB
RAW_DIR_NAME = "opuix-ios-sdk-raw"
OUT_DIR_NAME = "opuix-ios-sdk"
BRIDGED_MANIFEST_NAME = "opuix-ios-sdk-bridged.txt"

XCODE_SLIM_PATTERNS = (
    "*Platforms/iPhoneOS.platform/Developer/SDKs/iPhoneOS*.sdk*",
    "*Toolchains/XcodeDefault.xctoolchain/usr/lib/swift/iphoneos*",
    "*Toolchains/XcodeDefault.xctoolchain/usr/lib/clang/*/lib/darwin/libclang_rt.ios*.a",
)


def _escape_curl_config_value(val: str) -> str:
    return val.replace("\\", "\\\\").replace('"', '\\"').replace("\r", "").replace("\n", "")


def _write_curl_config(url: str, headers_raw: str) -> Path:
    fd, cfg_path = tempfile.mkstemp(prefix="opuix-curl-", suffix=".cfg")
    try:
        os.chmod(cfg_path, 0o600)
        lines = [f'url = "{_escape_curl_config_value(url)}"']
        for line in headers_raw.splitlines():
            stripped = line.strip()
            if not stripped:
                continue
            lines.append(f'header = "{_escape_curl_config_value(stripped)}"')
        content = "\n".join(lines) + "\n"
        os.write(fd, content.encode("utf-8"))
    finally:
        os.close(fd)
    return Path(cfg_path)


def _append_github_env(key: str, value: str, environ: Mapping[str, str]) -> None:
    env_file = environ.get("GITHUB_ENV", "").strip()
    if not env_file:
        return
    with open(env_file, "a", encoding="utf-8", newline="\n") as fh:
        fh.write(f"{key}={value}\n")


def _append_scrub_manifest(paths: Sequence[Path], environ: Mapping[str, str]) -> None:
    manifest_raw = environ.get("MACOS_CROSS_SCRUB_MANIFEST", "").strip()
    if not manifest_raw:
        return
    manifest_path = Path(manifest_raw)
    data: dict[str, list[str]] = {}
    if manifest_path.is_file():
        try:
            loaded = json.loads(manifest_path.read_text(encoding="utf-8"))
            if isinstance(loaded, dict):
                data = {k: list(v) for k, v in loaded.items() if isinstance(v, list)}
        except (OSError, ValueError):
            data = {}
    scrub = data.setdefault("scrub_paths", [])
    for p in paths:
        s = str(p)
        if s not in scrub:
            scrub.append(s)
    manifest_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def _has_sdk_settings(sdk_dir: Path) -> bool:
    return (sdk_dir / "SDKSettings.json").is_file() or (sdk_dir / "SDKSettings.plist").is_file()


def _copy_or_move_dir(src: Path, dst: Path) -> None:
    if dst.exists():
        shutil.rmtree(dst)
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copytree(src, dst, symlinks=True)


def _assemble_sdk_layout(
    raw_dir: Path,
    out_dir: Path,
    bridged_manifest: Path,
    environ: Mapping[str, str],
) -> tuple[Path, bool, list[Path]]:
    # 1. Resolve iPhoneOS*.sdk (handles symlink iPhoneOS.sdk <-> versioned dir).
    sdk_candidates: list[Path] = []
    for cand in sorted(raw_dir.rglob("iPhoneOS*.sdk")):
        try:
            resolved = cand.resolve()
        except OSError:
            continue
        if not resolved.is_dir() or not str(resolved).startswith(str(raw_dir.resolve())):
            continue
        if _has_sdk_settings(resolved) and resolved not in sdk_candidates:
            sdk_candidates.append(resolved)

    if not sdk_candidates:
        raise RuntimeError(
            "Extracted archive did not contain a real iPhoneOS*.sdk directory with SDKSettings.json or SDKSettings.plist."
        )

    # Prefer a versioned directory over generic name if multiple exist.
    sdk_candidates.sort(key=lambda p: (p.name == "iPhoneOS.sdk", p.name))
    chosen_sdk = sdk_candidates[0]
    target_sdk = out_dir / "iPhoneOS.sdk"
    _copy_or_move_dir(chosen_sdk, target_sdk)
    if not _has_sdk_settings(target_sdk):
        raise RuntimeError(f"Staged SDK is missing SDKSettings.json/plist: {target_sdk}")

    # 2. Place usr/lib/swift/iphoneos as sibling to iPhoneOS.sdk (matches ld64_wrapper.py).
    swift_found = False
    for cand in sorted(raw_dir.rglob("iphoneos")):
        if cand.is_dir() and cand.parent.name == "swift" and cand.parent.parent.name == "lib":
            target_swift = out_dir / "usr" / "lib" / "swift" / "iphoneos"
            _copy_or_move_dir(cand, target_swift)
            swift_found = True
            break

    # 3. Bridge libclang_rt.ios*.a next to APPLE_CLANG_RT_OSX.
    rt_libs = sorted(p for p in raw_dir.rglob("libclang_rt.ios*.a") if p.is_file())
    bridged_paths: list[Path] = []
    if rt_libs:
        osx_rt_raw = environ.get("APPLE_CLANG_RT_OSX", "").strip()
        if not osx_rt_raw:
            raise RuntimeError(
                "APPLE_CLANG_RT_OSX is not set; run ShintoKosei/macos-cross-action/actions/setup@v1 before staging iOS SDK."
            )
        target_rt_dir = Path(osx_rt_raw).parent
        if not target_rt_dir.is_dir():
            raise RuntimeError(f"Target clang runtime directory does not exist: {target_rt_dir}")
        for lib in rt_libs:
            dest = target_rt_dir / lib.name
            shutil.copy2(lib, dest)
            bridged_paths.append(dest)
        bridged_manifest.write_text(
            "".join(f"{p}\n" for p in bridged_paths),
            encoding="utf-8",
            newline="\n",
        )

    return target_sdk, swift_found, bridged_paths


def _stream_extract(
    url: str,
    headers_raw: str,
    expected_sha256: str,
    mode: str,
    raw_dir: Path,
) -> tuple[int, bool]:
    curl_bin = shutil.which("curl")
    zstd_bin = shutil.which("zstd")
    tar_bin = shutil.which("tar")
    if not curl_bin or not zstd_bin or not tar_bin:
        raise RuntimeError(
            f"Missing required streaming tools on PATH (curl={bool(curl_bin)}, zstd={bool(zstd_bin)}, tar={bool(tar_bin)})."
        )

    cfg_path = _write_curl_config(url, headers_raw)
    tar_cmd = [tar_bin, "-xf", "-", "-C", str(raw_dir)]
    if mode == "xcode-slim":
        tar_cmd.extend(["--wildcards", *XCODE_SLIM_PATTERNS])

    hasher = hashlib.sha256()
    total_bytes = 0
    curl_proc = zstd_proc = tar_proc = None
    try:
        curl_proc = subprocess.Popen(
            [curl_bin, "-fsSL", "--retry", "3", "--retry-delay", "2", "-K", str(cfg_path)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )
        zstd_proc = subprocess.Popen(
            [zstd_bin, "-dc"],
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )
        tar_proc = subprocess.Popen(
            tar_cmd,
            stdin=zstd_proc.stdout,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.PIPE,
        )
        assert zstd_proc.stdout is not None
        zstd_proc.stdout.close()

        assert curl_proc.stdout is not None
        assert zstd_proc.stdin is not None
        while True:
            chunk = curl_proc.stdout.read(CHUNK_SIZE)
            if not chunk:
                break
            hasher.update(chunk)
            total_bytes += len(chunk)
            zstd_proc.stdin.write(chunk)
        zstd_proc.stdin.close()

        _, curl_err = curl_proc.communicate()
        _, zstd_err = zstd_proc.communicate()
        _, tar_err = tar_proc.communicate()

        if curl_proc.returncode != 0:
            raise RuntimeError(
                f"Streaming download failed (curl exit {curl_proc.returncode}; URL redacted)."
            )
        if zstd_proc.returncode != 0:
            raise RuntimeError(
                f"zstd decompression failed (exit {zstd_proc.returncode}): {zstd_err.decode('utf-8', 'replace').strip()}"
            )
        if tar_proc.returncode != 0:
            raise RuntimeError(
                f"tar extraction failed (exit {tar_proc.returncode}): {tar_err.decode('utf-8', 'replace').strip()}"
            )
    finally:
        for proc in (curl_proc, zstd_proc, tar_proc):
            if proc is not None and proc.poll() is None:
                proc.kill()
        cfg_path.unlink(missing_ok=True)

    sha_verified = False
    expected = expected_sha256.strip().lower()
    if expected:
        actual = hasher.hexdigest().lower()
        if not hmac.compare_digest(actual, expected):
            raise RuntimeError(
                f"SHA-256 mismatch on streamed {mode} archive: got {actual}, expected {expected}"
            )
        sha_verified = True

    return total_bytes, sha_verified


def _runner_temp(environ: Mapping[str, str]) -> Path:
    return Path(environ.get("RUNNER_TEMP") or tempfile.gettempdir()).resolve()


def cmd_cleanup(environ: Mapping[str, str] | None = None) -> int:
    env = os.environ if environ is None else environ
    temp_root = _runner_temp(env)
    bridged_manifest = temp_root / BRIDGED_MANIFEST_NAME
    removed = 0

    if bridged_manifest.is_file():
        for line in bridged_manifest.read_text(encoding="utf-8", errors="replace").splitlines():
            target = Path(line.strip())
            if line.strip() and target.exists():
                target.unlink(missing_ok=True)
                removed += 1
        bridged_manifest.unlink(missing_ok=True)

    for dirname in (RAW_DIR_NAME, OUT_DIR_NAME):
        target_dir = temp_root / dirname
        if target_dir.exists():
            shutil.rmtree(target_dir, ignore_errors=True)
            removed += 1

    print(f"[stage_ios_sdk_linux] Cleanup complete (removed {removed} path(s)).", flush=True)
    return 0


def cmd_stage(environ: Mapping[str, str] | None = None) -> int:
    env = os.environ if environ is None else environ
    ios_sdk_url = env.get("IOS_SDK_ARCHIVE_URL", "").strip()
    xcode_url = env.get("XCODE_ARCHIVE_URL", "").strip()

    if ios_sdk_url:
        mode = "ios-sdk"
        url = ios_sdk_url
        expected_sha = env.get("IOS_SDK_ARCHIVE_SHA256", "").strip()
        headers_raw = env.get("IOS_SDK_ARCHIVE_HEADERS", "") or env.get("XCODE_ARCHIVE_HEADERS", "")
    elif xcode_url:
        mode = "xcode-slim"
        url = xcode_url
        expected_sha = env.get("XCODE_ARCHIVE_SHA256", "").strip()
        headers_raw = env.get("XCODE_ARCHIVE_HEADERS", "")
    else:
        sys.stderr.write(
            "ERROR: Missing iOS SDK source secret. Configure XCODE_ARCHIVE_URL (or IOS_SDK_ARCHIVE_URL) in repository Secrets.\n"
        )
        return 1

    temp_root = _runner_temp(env)
    raw_dir = temp_root / RAW_DIR_NAME
    out_dir = temp_root / OUT_DIR_NAME
    bridged_manifest = temp_root / BRIDGED_MANIFEST_NAME
    cmd_cleanup(env)
    raw_dir.mkdir(parents=True, exist_ok=True)
    out_dir.mkdir(parents=True, exist_ok=True)

    try:
        total_bytes, sha_verified = _stream_extract(url, headers_raw, expected_sha, mode, raw_dir)
        target_sdk, swift_found, bridged_paths = _assemble_sdk_layout(
            raw_dir, out_dir, bridged_manifest, env
        )
    except Exception:
        cmd_cleanup(env)
        raise
    finally:
        if raw_dir.exists():
            shutil.rmtree(raw_dir, ignore_errors=True)

    _append_github_env("IPHONEOS_SDKROOT", str(target_sdk), env)
    ios_rt_main = next((p for p in bridged_paths if p.name == "libclang_rt.ios.a"), None)
    if ios_rt_main is not None:
        _append_github_env("APPLE_CLANG_RT_IOS", str(ios_rt_main), env)
    _append_scrub_manifest([out_dir, raw_dir, *bridged_paths], env)

    print(
        f"[stage_ios_sdk_linux] OK mode={mode} streamed={total_bytes / (1024 * 1024):.2f} MiB "
        f"sha256={'verified' if sha_verified else 'skipped'} "
        f"IPHONEOS_SDKROOT={target_sdk} swift_iphoneos={swift_found} "
        f"bridged_clang_rt={len(bridged_paths)}",
        flush=True,
    )
    return 0


def cmd_self_test() -> int:
    with tempfile.TemporaryDirectory(prefix="opuix-ios-sdk-selftest-") as td:
        base = Path(td)
        temp_root = base / "runner-temp"
        raw_dir = temp_root / RAW_DIR_NAME
        out_dir = temp_root / OUT_DIR_NAME
        osx_rt_dir = base / "osx-rt"
        osx_rt_dir.mkdir(parents=True, exist_ok=True)
        osx_rt = osx_rt_dir / "libclang_rt.osx.a"
        osx_rt.write_bytes(b"!<arch>\n")
        env_file = base / "github_env.txt"
        env_file.write_text("", encoding="utf-8")

        raw_dir.mkdir(parents=True, exist_ok=True)
        out_dir.mkdir(parents=True, exist_ok=True)

        # Build synthetic Xcode layout with versioned SDK + symlink + swift + clang-rt.
        tar_buf = io.BytesIO()
        with tarfile.open(fileobj=tar_buf, mode="w") as tf:
            def add_bytes(name: str, payload: bytes) -> None:
                ti = tarfile.TarInfo(name)
                ti.size = len(payload)
                tf.addfile(ti, io.BytesIO(payload))

            add_bytes(
                "Xcode.app/Contents/Developer/Platforms/iPhoneOS.platform/Developer/SDKs/iPhoneOS18.0.sdk/SDKSettings.json",
                b'{"CanonicalName":"iphoneos18.0"}',
            )
            link = tarfile.TarInfo(
                "Xcode.app/Contents/Developer/Platforms/iPhoneOS.platform/Developer/SDKs/iPhoneOS.sdk"
            )
            link.type = tarfile.SYMTYPE
            link.linkname = "iPhoneOS18.0.sdk"
            tf.addfile(link)
            add_bytes(
                "Xcode.app/Contents/Developer/Toolchains/XcodeDefault.xctoolchain/usr/lib/swift/iphoneos/libswiftCore.tbd",
                b"--- !tapi-tbd\n",
            )
            add_bytes(
                "Xcode.app/Contents/Developer/Toolchains/XcodeDefault.xctoolchain/usr/lib/clang/16/lib/darwin/libclang_rt.ios.a",
                b"!<arch>\n",
            )

        tar_buf.seek(0)
        with tarfile.open(fileobj=tar_buf, mode="r:") as tf:
            tf.extractall(raw_dir, filter="data")

        env = {
            "RUNNER_TEMP": str(temp_root),
            "APPLE_CLANG_RT_OSX": str(osx_rt),
            "GITHUB_ENV": str(env_file),
        }
        bridged_manifest = temp_root / BRIDGED_MANIFEST_NAME
        target_sdk, swift_found, bridged = _assemble_sdk_layout(raw_dir, out_dir, bridged_manifest, env)
        assert _has_sdk_settings(target_sdk), f"Missing SDKSettings in {target_sdk}"
        assert swift_found is True, "Expected usr/lib/swift/iphoneos to be staged"
        assert (out_dir / "usr" / "lib" / "swift" / "iphoneos" / "libswiftCore.tbd").is_file()
        assert len(bridged) == 1 and (osx_rt_dir / "libclang_rt.ios.a").is_file()

        # Verify curl config escaping does not leak raw newlines.
        cfg = _write_curl_config("https://example.invalid/a.tar.zst", 'Authorization: Bearer "tok"\nX-Test: 1\n')
        try:
            cfg_txt = cfg.read_text(encoding="utf-8")
            assert 'url = "https://example.invalid/a.tar.zst"' in cfg_txt
            assert 'header = "Authorization: Bearer \\"tok\\""' in cfg_txt
            assert 'header = "X-Test: 1"' in cfg_txt
        finally:
            cfg.unlink(missing_ok=True)

        # Verify cleanup scrubs everything including bridged libclang_rt.ios.a.
        assert cmd_cleanup(env) == 0
        assert not out_dir.exists()
        assert not raw_dir.exists()
        assert not (osx_rt_dir / "libclang_rt.ios.a").exists()
        assert not bridged_manifest.exists()

    print("[stage_ios_sdk_linux] SELF-TEST PASSED.")
    return 0


def main(argv: Sequence[str] | None = None) -> int:
    args = list(sys.argv[1:] if argv is None else argv)
    cmd = args[0] if args else ""
    if cmd == "stage":
        return cmd_stage()
    if cmd == "cleanup":
        return cmd_cleanup()
    if cmd == "--self-test":
        return cmd_self_test()
    sys.stderr.write("Usage: python3 tools/stage_ios_sdk_linux.py <stage|cleanup|--self-test>\n")
    return 2


if __name__ == "__main__":
    raise SystemExit(main())
