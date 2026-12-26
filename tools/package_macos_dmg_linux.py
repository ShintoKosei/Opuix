#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Project-agnostic Linux -> macOS arm64 native .app / .dmg packager and verifier.

Assembles a native Apple Silicon (arm64) macOS `.app` bundle strictly on Linux:
1. Validates the input Mach-O arm64 executable (`MH_EXECUTE` + macOS `LC_BUILD_VERSION`).
2. Copies it to `<App.app>/Contents/MacOS/<app_name>` (`0o755`) and optionally strips
   local symbols (`--strip-mode local` -> `llvm-strip -x`, default), all symbols, or none.
3. Copies optional `.icns` icon and repeatable `--resource-dir <[dest_subdir=]src_dir>` trees
   into `<App.app>/Contents/Resources/`.
4. Writes `<App.app>/Contents/PkgInfo` (`APPL????`), `<App.app>/Contents/Info.plist`, and a
   sibling `<out_dir>/Info.plist` (preventing same-file copy collisions in external packagers),
   applying all repeatable `--plist-key KEY=VALUE` overrides.
5. Optionally signs the bundle (`--sign` with `rcodesign` + `--entitlements`) and builds a
   standalone UDIF `.dmg` (`--build-dmg`).
6. Verifies an assembled `.app` + `.dmg` (`--verify-all`): dynamic `CFBundleExecutable` lookup,
   Mach-O ARM64 `MH_EXECUTE` + `LC_BUILD_VERSION(platform=1)` + valid `LC_CODE_SIGNATURE`,
   absence of `Contents/runtime` and `*.jar`, required `--expect-resource` files, DMG size
   bounds, and UDIF `koly` v4 trailer.
"""
from __future__ import annotations

import argparse
import base64
import os
import plistlib
import re
import shutil
import stat
import struct
import subprocess
import sys
import tempfile
from pathlib import Path

MH_MAGIC_64 = 0xFEEDFACF
CPU_TYPE_ARM64 = 0x0100000C
MH_EXECUTE = 2
LC_CODE_SIGNATURE = 0x1D
LC_BUILD_VERSION = 0x32
PLATFORM_MACOS = 1


def _redact_cmd(cmd: list[str]) -> str:
    redacted: list[str] = []
    redact_next = False
    for arg in cmd:
        if redact_next:
            redacted.append("***")
            redact_next = False
        elif arg in {"--p12-password", "--p12-password-file"}:
            redacted.append(arg)
            redact_next = True
        elif arg.startswith("--p12-password="):
            redacted.append("--p12-password=***")
        elif arg.startswith("--p12-password-file="):
            redacted.append("--p12-password-file=***")
        else:
            redacted.append(arg)
    return " ".join(redacted)


def run_cmd(cmd: list[str], *, env: dict[str, str] | None = None, desc: str = "") -> None:
    safe_cmd = _redact_cmd(cmd)
    label = desc or " ".join(cmd[:4])
    print(f"[exec] {label}: {safe_cmd}", flush=True)
    proc = subprocess.run(cmd, env=env, text=True, capture_output=True)
    if proc.stdout.strip():
        print(proc.stdout.strip(), flush=True)
    if proc.returncode != 0:
        if proc.stderr.strip():
            print(proc.stderr.strip(), file=sys.stderr, flush=True)
        raise RuntimeError(f"Command failed (rc={proc.returncode}): {safe_cmd}")
    if proc.stderr.strip():
        print(proc.stderr.strip(), flush=True)


def format_macho_version(packed: int) -> str:
    major = (packed >> 16) & 0xFFFF
    minor = (packed >> 8) & 0xFF
    patch = packed & 0xFF
    return f"{major}.{minor}.{patch}" if patch else f"{major}.{minor}"


def assert_macho_arm64_macos(
    path: Path,
    *,
    expected_filetype: int = MH_EXECUTE,
    require_macos_platform: bool = True,
    require_signature: bool = False,
) -> dict[str, object]:
    """Validate a 64-bit little-endian ARM64 Mach-O image and return parsed metadata."""
    if not path.is_file():
        raise AssertionError(f"Missing Mach-O binary: {path}")
    data = path.read_bytes()
    if len(data) < 32:
        raise AssertionError(f"Truncated 64-bit Mach-O binary ({len(data)} B): {path}")

    magic, cputype, _cpusubtype, filetype, ncmds, sizeofcmds, _flags, _reserved = struct.unpack_from(
        "<IIIIIIII", data, 0
    )
    if magic != MH_MAGIC_64:
        raise AssertionError(f"{path}: expected 64-bit LE Mach-O magic 0x{MH_MAGIC_64:08X}, got 0x{magic:08X}")
    if cputype != CPU_TYPE_ARM64:
        raise AssertionError(f"{path}: expected ARM64 cputype 0x{CPU_TYPE_ARM64:08X}, got 0x{cputype:08X}")
    if filetype != expected_filetype:
        raise AssertionError(f"{path}: expected Mach-O filetype {expected_filetype}, got {filetype}")

    end = 32 + sizeofcmds
    if end > len(data):
        raise AssertionError(f"{path}: Mach-O load commands extend past EOF ({end} > {len(data)})")

    build_versions: list[tuple[int, int, int]] = []
    valid_sig: tuple[int, int] | None = None
    off = 32
    for _ in range(ncmds):
        if off + 8 > end:
            raise AssertionError(f"{path}: truncated Mach-O load command header at offset {off}")
        cmd, cmdsize = struct.unpack_from("<II", data, off)
        if cmdsize < 8 or off + cmdsize > end:
            raise AssertionError(f"{path}: invalid Mach-O load command size {cmdsize} at offset {off}")
        if cmd == LC_BUILD_VERSION:
            if cmdsize < 24:
                raise AssertionError(f"{path}: truncated LC_BUILD_VERSION (size={cmdsize}) at offset {off}")
            platform, minos, sdk = struct.unpack_from("<III", data, off + 8)
            build_versions.append((platform, minos, sdk))
        elif cmd == LC_CODE_SIGNATURE:
            if cmdsize < 16:
                raise AssertionError(f"{path}: truncated LC_CODE_SIGNATURE (size={cmdsize}) at offset {off}")
            dataoff, datasize = struct.unpack_from("<II", data, off + 8)
            if datasize > 0 and dataoff + datasize <= len(data):
                valid_sig = (dataoff, datasize)
        off += cmdsize

    if off != end:
        raise AssertionError(f"{path}: inconsistent Mach-O load command table size ({off} != {end})")

    if require_macos_platform:
        if not build_versions:
            raise AssertionError(f"{path}: missing LC_BUILD_VERSION (0x32) load command")
        macos_versions = [bv for bv in build_versions if bv[0] == PLATFORM_MACOS]
        if not macos_versions:
            found_plats = [bv[0] for bv in build_versions]
            raise AssertionError(
                f"{path}: LC_BUILD_VERSION platform mismatch (expected {PLATFORM_MACOS} macOS, found {found_plats})"
            )

    if require_signature and valid_sig is None:
        raise AssertionError(f"{path}: missing valid LC_CODE_SIGNATURE (0x1D) with datasize > 0 in bounds")

    return {
        "magic": magic,
        "cputype": cputype,
        "filetype": filetype,
        "size": len(data),
        "build_versions": build_versions,
        "code_signature": valid_sig,
    }


def resolve_input_binary(binary_arg: str | None, bin_dir_arg: str | None, app_name: str) -> Path:
    if binary_arg and bin_dir_arg:
        raise ValueError("Pass only one of --binary or --bin-dir, not both")
    if binary_arg:
        p = Path(binary_arg).expanduser().resolve()
        if not p.is_file():
            raise FileNotFoundError(f"Input binary does not exist: {p}")
        return p
    if bin_dir_arg:
        bdir = Path(bin_dir_arg).expanduser().resolve()
        if not bdir.is_dir():
            raise FileNotFoundError(f"Input --bin-dir does not exist: {bdir}")
        for name in (f"{app_name}.kexe", app_name):
            cand = bdir / name
            if cand.is_file():
                return cand
        kexes = sorted(p for p in bdir.glob("*.kexe") if p.is_file())
        if len(kexes) == 1:
            return kexes[0]
        files = sorted(p for p in bdir.iterdir() if p.is_file() and not p.name.endswith(".dSYM"))
        if len(files) == 1:
            return files[0]
        raise FileNotFoundError(
            f"Could not uniquely locate executable for {app_name!r} inside {bdir} "
            f"(candidates: {[p.name for p in files]})"
        )
    raise ValueError("Assembly mode requires either --binary <path> or --bin-dir <dir>")


def parse_resource_dir_spec(spec: str) -> tuple[str, Path]:
    """Parse `<[dest_subdir=]src_dir>` into `(relative_dest_subdir, resolved_src_dir)`."""
    if "=" in spec:
        raw_sub, raw_src = spec.split("=", 1)
        sub = raw_sub.strip().replace("\\", "/").strip("/")
        if sub:
            parts = Path(sub).parts
            if any(part in ("", ".", "..") for part in parts) or Path(sub).is_absolute():
                raise ValueError(f"Unsafe resource destination subdir in --resource-dir: {spec!r}")
    else:
        sub = ""
        raw_src = spec
    src = Path(raw_src.strip()).expanduser().resolve()
    if not src.is_dir():
        raise FileNotFoundError(f"Resource directory does not exist: {src} (from --resource-dir {spec!r})")
    return sub, src


def parse_plist_key_spec(spec: str) -> tuple[str, object]:
    """Parse `KEY=VALUE`, converting `true`/`false` to booleans."""
    if "=" not in spec:
        raise ValueError(f"Invalid --plist-key {spec!r}: expected KEY=VALUE")
    key, raw_val = spec.split("=", 1)
    key = key.strip()
    if not key:
        raise ValueError(f"Empty key in --plist-key {spec!r}")
    low = raw_val.strip().lower()
    if low == "true":
        return key, True
    if low == "false":
        return key, False
    return key, raw_val


def validate_safe_rel_path(raw: str, flag_name: str) -> Path:
    norm = raw.strip().replace("\\", "/")
    if not norm or norm.startswith("/"):
        raise ValueError(f"Invalid {flag_name} {raw!r}: must be a non-empty relative path")
    p = Path(norm)
    if p.is_absolute() or any(part == ".." for part in p.parts):
        raise ValueError(f"Unsafe {flag_name} {raw!r}: parent traversal is not allowed")
    return p


def resolve_strip_tool() -> str:
    env_bin = (os.environ.get("LLVM_STRIP_BIN") or "").strip()
    if env_bin and Path(env_bin).is_file():
        return env_bin
    for name in ("llvm-strip-18", "llvm-strip", "llvm-strip-19", "llvm-strip-20", "llvm-strip-21"):
        found = shutil.which(name)
        if found:
            return found
    raise RuntimeError(
        "Required Mach-O strip tool not found in PATH (expected llvm-strip-18 or llvm-strip; "
        "set LLVM_STRIP_BIN or pass --strip-mode none)"
    )


def strip_executable(exe_path: Path, strip_mode: str) -> None:
    if strip_mode == "none":
        return
    strip_bin = resolve_strip_tool()
    if strip_mode == "local":
        run_cmd([strip_bin, "-x", str(exe_path)], desc="strip local symbols (llvm-strip -x)")
    elif strip_mode == "all":
        run_cmd([strip_bin, str(exe_path)], desc="strip executable (llvm-strip)")
    else:
        raise ValueError(f"Unsupported --strip-mode {strip_mode!r}")


def resolve_rcodesign() -> str:
    for env_var in ("RCODESIGN_BIN", "IOS_ON_LINUX_RCODESIGN"):
        val = (os.environ.get(env_var) or "").strip()
        if val and Path(val).is_file():
            return val
    found = shutil.which("rcodesign")
    if found:
        return found
    raise RuntimeError("Required signing tool 'rcodesign' not found in PATH (set RCODESIGN_BIN)")


def sign_app_bundle(app_bundle: Path, entitlements: Path | None) -> None:
    rcodesign = resolve_rcodesign()
    sign_env = {k: v for k, v in os.environ.items() if k != "RCODESIGN_BIN"}

    p12_b64 = os.environ.get("MACOS_CERT_P12_BASE64", "").strip()
    p12_pwd = os.environ.get("MACOS_CERT_P12_PASSWORD", "")

    p12_tmp: Path | None = None
    p12_pwd_tmp: Path | None = None
    try:
        cmd = [rcodesign, "sign"]
        if p12_b64:
            fd, p12_name = tempfile.mkstemp(prefix="macos_cert_", suffix=".p12")
            os.close(fd)
            p12_tmp = Path(p12_name)
            p12_tmp.chmod(0o600)
            p12_tmp.write_bytes(base64.b64decode(p12_b64))
            cmd.extend(["--p12-file", str(p12_tmp), "--code-signature-flags", "runtime"])
            if p12_pwd:
                pwd_fd, pwd_name = tempfile.mkstemp(prefix="macos_cert_pwd_", suffix=".txt")
                os.close(pwd_fd)
                p12_pwd_tmp = Path(pwd_name)
                p12_pwd_tmp.chmod(0o600)
                p12_pwd_tmp.write_bytes(p12_pwd.encode("utf-8"))
                cmd.extend(["--p12-password-file", str(p12_pwd_tmp)])
        if entitlements is not None:
            cmd.extend(["--entitlements-xml-file", str(entitlements)])
        cmd.append(str(app_bundle))
        run_cmd(cmd, env=sign_env, desc=f"sign {app_bundle.name}")
    finally:
        if p12_tmp is not None:
            p12_tmp.unlink(missing_ok=True)
        if p12_pwd_tmp is not None:
            p12_pwd_tmp.unlink(missing_ok=True)


def write_info_plist(
    *,
    app_name: str,
    display_name: str,
    bundle_id: str,
    version: str,
    build_version: str,
    min_macos: str,
    icon_filename: str | None,
    extra_keys: dict[str, object],
    destinations: list[Path],
) -> None:
    plist_data: dict[str, object] = {
        "CFBundleDevelopmentRegion": "en",
        "CFBundleDisplayName": display_name,
        "CFBundleExecutable": app_name,
        "CFBundleIdentifier": bundle_id,
        "CFBundleInfoDictionaryVersion": "6.0",
        "CFBundleName": app_name,
        "CFBundlePackageType": "APPL",
        "CFBundleShortVersionString": version,
        "CFBundleSignature": "????",
        "CFBundleVersion": build_version,
        "LSMinimumSystemVersion": min_macos,
        "NSHighResolutionCapable": True,
        "NSSupportsAutomaticGraphicsSwitching": True,
    }
    if icon_filename:
        plist_data["CFBundleIconFile"] = icon_filename
    plist_data.update(extra_keys)

    for dest in destinations:
        dest.parent.mkdir(parents=True, exist_ok=True)
        with dest.open("wb") as fh:
            plistlib.dump(plist_data, fh, fmt=plistlib.FMT_XML, sort_keys=True)


def build_standalone_dmg(app_bundle: Path, dmg_out: Path, volume_name: str) -> None:
    """Optional standalone Linux UDIF DMG builder using genisoimage/mkisofs + dmg tool."""
    dmg_tool = shutil.which("dmg")
    if not dmg_tool:
        raise RuntimeError("Standalone --build-dmg requires 'dmg' tool in PATH")
    geniso = shutil.which("genisoimage") or shutil.which("mkisofs")
    if not geniso:
        raise RuntimeError("Standalone --build-dmg requires 'genisoimage' or 'mkisofs' in PATH")

    dmg_out.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="macos_dmg_") as tmp_str:
        tmp_dir = Path(tmp_str)
        staging = tmp_dir / "stage"
        staging.mkdir()
        shutil.copytree(app_bundle, staging / app_bundle.name, symlinks=True)
        os.symlink("/Applications", staging / "Applications")

        raw_img = tmp_dir / "raw.img"
        run_cmd(
            [geniso, "-V", volume_name, "-D", "-R", "-apple", "-no-pad", "-o", str(raw_img), str(staging)],
            desc="build HFS+/ISO staging image",
        )
        run_cmd([dmg_tool, "build", str(raw_img), str(dmg_out)], desc="compress UDIF DMG")


def assemble_app_bundle(args: argparse.Namespace) -> Path:
    for required_attr, flag in (
        ("app_name", "--app-name"),
        ("bundle_id", "--bundle-id"),
        ("version", "--version"),
        ("out_dir", "--out-dir"),
    ):
        val = getattr(args, required_attr, None)
        if not val or not str(val).strip():
            raise ValueError(f"Assembly mode requires {flag}")

    app_name = str(args.app_name).strip()
    if "/" in app_name or "\\" in app_name or app_name in (".", ".."):
        raise ValueError(f"Invalid --app-name: {app_name!r}")
    display_name = (args.display_name or app_name).strip()
    volume_name = (args.volume_name or display_name).strip()
    bundle_id = str(args.bundle_id).strip()
    version = str(args.version).strip()
    build_version = (args.build_version or version).strip()
    min_macos = str(args.min_macos).strip()
    if not re.fullmatch(r"[0-9]+\.[0-9]+(\.[0-9]+)?", min_macos):
        raise ValueError(f"Invalid --min-macos version {min_macos!r} (expected e.g. 13.0)")

    input_binary = resolve_input_binary(args.binary, args.bin_dir, app_name)
    pre_meta = assert_macho_arm64_macos(
        input_binary,
        expected_filetype=MH_EXECUTE,
        require_macos_platform=True,
        require_signature=False,
    )
    print(
        f"[input] Validated ARM64 macOS executable {input_binary.name} "
        f"({pre_meta['size']:,} B)",
        flush=True,
    )

    icon_path: Path | None = None
    if args.icon:
        icon_path = Path(args.icon).expanduser().resolve()
        if not icon_path.is_file():
            raise FileNotFoundError(f"Missing --icon file: {icon_path}")

    entitlements_path: Path | None = None
    if args.entitlements:
        entitlements_path = Path(args.entitlements).expanduser().resolve()
        if not entitlements_path.is_file():
            raise FileNotFoundError(f"Missing --entitlements file: {entitlements_path}")

    resource_specs = [parse_resource_dir_spec(s) for s in (args.resource_dir or [])]
    extra_plist: dict[str, object] = {}
    for kv in args.plist_key or []:
        k, v = parse_plist_key_spec(kv)
        extra_plist[k] = v

    out_dir = Path(args.out_dir).expanduser().resolve()
    out_dir.mkdir(parents=True, exist_ok=True)
    app_bundle = out_dir / f"{app_name}.app"
    if app_bundle.exists():
        shutil.rmtree(app_bundle)

    contents_dir = app_bundle / "Contents"
    macos_dir = contents_dir / "MacOS"
    resources_dir = contents_dir / "Resources"
    macos_dir.mkdir(parents=True, exist_ok=True)
    resources_dir.mkdir(parents=True, exist_ok=True)

    # 1. Copy executable, strip according to --strip-mode, and chmod 0o755
    exe_path = macos_dir / app_name
    shutil.copy2(input_binary, exe_path)
    strip_executable(exe_path, args.strip_mode)
    exe_path.chmod(0o755)

    # 2. Copy optional icon
    icon_filename: str | None = None
    if icon_path is not None:
        icon_filename = f"{app_name}.icns"
        shutil.copy2(icon_path, resources_dir / icon_filename)

    # 3. Copy repeatable resource directories
    for dest_subdir, src_dir in resource_specs:
        target_dir = (resources_dir / dest_subdir) if dest_subdir else resources_dir
        target_dir.mkdir(parents=True, exist_ok=True)
        shutil.copytree(src_dir, target_dir, dirs_exist_ok=True)
        print(f"[resources] Copied {src_dir} -> {target_dir}", flush=True)

    # 4. Write PkgInfo + Info.plist (both inside bundle and as sibling in out_dir)
    (contents_dir / "PkgInfo").write_bytes(b"APPL????")
    write_info_plist(
        app_name=app_name,
        display_name=display_name,
        bundle_id=bundle_id,
        version=version,
        build_version=build_version,
        min_macos=min_macos,
        icon_filename=icon_filename,
        extra_keys=extra_plist,
        destinations=[contents_dir / "Info.plist", out_dir / "Info.plist"],
    )

    # 5. Optional signing and standalone DMG creation
    if args.sign:
        sign_app_bundle(app_bundle, entitlements_path)

    if args.build_dmg:
        build_standalone_dmg(app_bundle, Path(args.build_dmg).expanduser().resolve(), volume_name)

    final_size = exe_path.stat().st_size
    print(
        f"[done] Assembled {app_bundle} "
        f"(executable={exe_path.name}, {final_size:,} B / {final_size / 1024 / 1024:.2f} MiB)",
        flush=True,
    )
    return app_bundle


def verify_all(
    app_bundle: Path,
    dmg_path: Path,
    *,
    min_dmg_mib: float = 6.0,
    max_dmg_mib: float = 26.0,
    expect_resources: list[str] | None = None,
) -> None:
    print(f"=== Verifying native macOS arm64 artifacts: app={app_bundle}, dmg={dmg_path} ===", flush=True)

    if not app_bundle.is_dir():
        raise AssertionError(f"Missing .app bundle directory: {app_bundle}")

    # 1. Read CFBundleExecutable dynamically from Contents/Info.plist
    info_plist_path = app_bundle / "Contents" / "Info.plist"
    if not info_plist_path.is_file():
        raise AssertionError(f"Missing Contents/Info.plist: {info_plist_path}")
    with info_plist_path.open("rb") as fh:
        plist_data = plistlib.load(fh)
    exec_name = plist_data.get("CFBundleExecutable")
    if not isinstance(exec_name, str) or not exec_name.strip():
        raise AssertionError(f"Contents/Info.plist missing non-empty string CFBundleExecutable: {info_plist_path}")
    exec_name = exec_name.strip()

    # 2. Verify main Mach-O ARM64 executable + LC_BUILD_VERSION(platform==1) + LC_CODE_SIGNATURE(0x1D)
    exe_path = app_bundle / "Contents" / "MacOS" / exec_name
    meta = assert_macho_arm64_macos(
        exe_path,
        expected_filetype=MH_EXECUTE,
        require_macos_platform=True,
        require_signature=True,
    )
    bv = [b for b in meta["build_versions"] if b[0] == PLATFORM_MACOS][0]
    sig_off, sig_size = meta["code_signature"]
    print(
        f"  [PASS] Executable Mach-O ARM64 + macOS LC_BUILD_VERSION + LC_CODE_SIGNATURE: {exe_path} "
        f"({meta['size'] / 1024 / 1024:.2f} MiB, minos={format_macho_version(bv[1])}, "
        f"sdk={format_macho_version(bv[2])}, sig={sig_size:,} B @ 0x{sig_off:X})",
        flush=True,
    )

    # 3. Assert NO Contents/runtime and ZERO *.jar files inside .app
    runtime_path = app_bundle / "Contents" / "runtime"
    if runtime_path.exists() or runtime_path.is_symlink():
        raise AssertionError(f"Unexpected JVM runtime directory present in native .app: {runtime_path}")
    jars = sorted(str(p.relative_to(app_bundle)) for p in app_bundle.rglob("*.jar"))
    if jars:
        raise AssertionError(f"Unexpected JAR files inside native .app ({len(jars)} found): {jars[:10]}")
    print("  [PASS] Native bundle hygiene verified: no Contents/runtime and 0 *.jar files", flush=True)

    # 4. Check all --expect-resource paths inside .app/Contents/Resources/ (or relative to .app)
    for raw_rel in expect_resources or []:
        rel = validate_safe_rel_path(raw_rel, "--expect-resource")
        cand_res = app_bundle / "Contents" / "Resources" / rel
        cand_app = app_bundle / rel
        if cand_res.exists():
            print(f"  [PASS] Expected resource present: Contents/Resources/{rel.as_posix()}", flush=True)
        elif cand_app.exists():
            print(f"  [PASS] Expected resource present: {rel.as_posix()}", flush=True)
        else:
            raise AssertionError(
                f"Missing expected resource {raw_rel!r}: checked {cand_res} and {cand_app}"
            )

    # 5. Check DMG size bounds [min_dmg_mib, max_dmg_mib] and UDIF koly v4 trailer
    if min_dmg_mib < 0 or max_dmg_mib <= 0 or min_dmg_mib > max_dmg_mib:
        raise ValueError(f"Invalid DMG size bounds: [{min_dmg_mib}, {max_dmg_mib}] MiB")
    if not dmg_path.is_file():
        raise AssertionError(f"Missing DMG file: {dmg_path}")
    dmg_size = dmg_path.stat().st_size
    dmg_mib = dmg_size / (1024 * 1024)
    if dmg_size < 512:
        raise AssertionError(f"DMG truncated (< 512 B): {dmg_path} ({dmg_size} B)")
    if dmg_mib < min_dmg_mib or dmg_mib > max_dmg_mib:
        raise AssertionError(
            f"DMG size out of bounds ({dmg_mib:.2f} MiB not in [{min_dmg_mib:.2f}, {max_dmg_mib:.2f}] MiB): {dmg_path}"
        )
    with dmg_path.open("rb") as fh:
        fh.seek(-512, os.SEEK_END)
        trailer = fh.read(512)
    sig = trailer[0:4]
    version, header_size = struct.unpack(">II", trailer[4:12])
    if sig != b"koly" or version != 4 or header_size != 512:
        raise AssertionError(
            f"Invalid UDIF koly trailer in {dmg_path}: sig={sig!r}, version={version}, header_size={header_size}"
        )
    print(
        f"  [PASS] UDIF DMG verified: {dmg_path} "
        f"({dmg_size:,} B / {dmg_mib:.2f} MiB in [{min_dmg_mib:.2f}, {max_dmg_mib:.2f}] MiB, "
        f"koly v{version}, hdr={header_size} B)",
        flush=True,
    )
    print("ALL NATIVE MACOS ARM64 ARTIFACT ASSERTIONS PASSED.", flush=True)


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Project-agnostic Linux -> macOS arm64 native .app / .dmg packager and verifier."
    )

    asm = parser.add_argument_group("assembly options")
    asm.add_argument("--binary", default=None, help="Path to compiled macOS arm64 Mach-O executable")
    asm.add_argument("--bin-dir", default=None, help="Directory containing compiled macOS arm64 executable (e.g. MyApp.kexe)")
    asm.add_argument("--app-name", default=None, help="Application bundle/executable name (e.g. MyApp)")
    asm.add_argument("--display-name", default=None, help="CFBundleDisplayName (defaults to --app-name)")
    asm.add_argument("--volume-name", default=None, help="DMG volume label for --build-dmg (defaults to --display-name)")
    asm.add_argument("--bundle-id", default=None, help="CFBundleIdentifier (e.g. com.example.app)")
    asm.add_argument("--version", default=None, help="CFBundleShortVersionString (e.g. 1.0.0)")
    asm.add_argument("--build-version", default=None, help="CFBundleVersion (defaults to --version)")
    asm.add_argument("--min-macos", default="13.0", help="LSMinimumSystemVersion (default: 13.0)")
    asm.add_argument("--out-dir", default=None, help="Output directory for <AppName>.app and sibling Info.plist")
    asm.add_argument("--icon", default=None, help="Optional .icns icon path copied to Contents/Resources/<app-name>.icns")
    asm.add_argument(
        "--resource-dir",
        action="append",
        default=[],
        metavar="[DEST_SUBDIR=]SRC_DIR",
        help="Repeatable resource directory to copy into Contents/Resources/[DEST_SUBDIR]",
    )
    asm.add_argument(
        "--plist-key",
        action="append",
        default=[],
        metavar="KEY=VALUE",
        help="Repeatable Info.plist entry (parses true/false booleans)",
    )
    asm.add_argument(
        "--strip-mode",
        choices=("local", "all", "none"),
        default="local",
        help="Executable symbol stripping mode: local (llvm-strip -x, default), all, or none",
    )
    asm.add_argument("--sign", action="store_true", help="Sign assembled .app bundle with rcodesign")
    asm.add_argument("--entitlements", default=None, help="Optional entitlements XML plist path (used with --sign)")
    asm.add_argument("--build-dmg", default=None, help="Optional standalone output UDIF .dmg path")

    ver = parser.add_argument_group("verification options")
    ver.add_argument("--verify-all", action="store_true", help="Verify assembled .app bundle and .dmg image")
    ver.add_argument("--app", default=None, help=".app bundle path for --verify-all")
    ver.add_argument("--dmg", default=None, help=".dmg path for --verify-all")
    ver.add_argument("--min-dmg-mib", type=float, default=6.0, help="Minimum expected DMG size in MiB (default: 6.0)")
    ver.add_argument("--max-dmg-mib", type=float, default=26.0, help="Maximum expected DMG size in MiB (default: 26.0)")
    ver.add_argument(
        "--expect-resource",
        action="append",
        default=[],
        metavar="REL_PATH",
        help="Repeatable relative path expected inside .app/Contents/Resources/ (or relative to .app)",
    )
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    if args.verify_all and not (args.binary or args.bin_dir or args.app_name or args.out_dir):
        if not args.app or not args.dmg:
            raise SystemExit("--verify-all requires both --app and --dmg")
        verify_all(
            Path(args.app).expanduser().resolve(),
            Path(args.dmg).expanduser().resolve(),
            min_dmg_mib=args.min_dmg_mib,
            max_dmg_mib=args.max_dmg_mib,
            expect_resources=args.expect_resource,
        )
        return 0

    app_bundle = assemble_app_bundle(args)
    if args.verify_all:
        dmg_target = args.dmg or args.build_dmg
        if not dmg_target:
            raise SystemExit("--verify-all requires --dmg (or --build-dmg)")
        verify_all(
            app_bundle,
            Path(dmg_target).expanduser().resolve(),
            min_dmg_mib=args.min_dmg_mib,
            max_dmg_mib=args.max_dmg_mib,
            expect_resources=args.expect_resource,
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
