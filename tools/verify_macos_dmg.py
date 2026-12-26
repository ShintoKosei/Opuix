#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Project-agnostic native macOS arm64 .app bundle and UDIF .dmg artifact verifier.

Verifies an assembled native Apple Silicon macOS `.app` bundle and `.dmg` image:
1. Reads `CFBundleExecutable` dynamically from `Contents/Info.plist` (and asserts
   `CFBundleIconFile` is `AppIcon` or `AppIcon.icns` whenever `AppIcon.icns` is expected).
2. Validates `Contents/MacOS/<CFBundleExecutable>` is a 64-bit little-endian ARM64 Mach-O
   `MH_EXECUTE` binary with `LC_BUILD_VERSION` (`platform == 1` macOS) and a valid in-bounds
   `LC_CODE_SIGNATURE` (`0x1D`, `datasize > 0`).
3. Asserts the bundle contains NO `Contents/runtime` directory and ZERO `*.jar` files.
4. Checks every `--expect-resource` relative path exists under `Contents/Resources/`
   (or relative to the `.app` root).
5. Enforces strict DMG size bounds (`min_dmg_mib <= size_mib < max_dmg_mib`) and verifies
   the 512-byte UDIF `koly` v4 trailer (`header_size == 512`).
"""
from __future__ import annotations

import argparse
import os
import plistlib
import struct
from pathlib import Path

MH_MAGIC_64 = 0xFEEDFACF
CPU_TYPE_ARM64 = 0x0100000C
MH_EXECUTE = 2
LC_CODE_SIGNATURE = 0x1D
LC_BUILD_VERSION = 0x32
PLATFORM_MACOS = 1


def format_macho_version(packed: int) -> str:
    major = (packed >> 16) & 0xFFFF
    minor = (packed >> 8) & 0xFF
    patch = packed & 0xFF
    return f"{major}.{minor}.{patch}" if patch else f"{major}.{minor}"


def validate_safe_rel_path(raw: str, flag_name: str = "--expect-resource") -> Path:
    norm = raw.strip().replace("\\", "/")
    if not norm or norm.startswith("/"):
        raise ValueError(f"Invalid {flag_name} {raw!r}: must be a non-empty relative path")
    p = Path(norm)
    if p.is_absolute() or any(part == ".." for part in p.parts):
        raise ValueError(f"Unsafe {flag_name} {raw!r}: parent traversal is not allowed")
    return p


def assert_macho_arm64_macos(
    path: Path,
    *,
    expected_filetype: int = MH_EXECUTE,
    require_macos_platform: bool = True,
    require_signature: bool = True,
) -> dict[str, object]:
    """Validate a 64-bit little-endian ARM64 Mach-O binary and return parsed metadata."""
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


def verify_all(
    app_bundle: Path,
    dmg_path: Path,
    *,
    min_dmg_mib: float = 6.0,
    max_dmg_mib: float = 15.0,
    expect_resources: list[str] | None = None,
) -> None:
    print(f"=== Verifying native macOS arm64 artifacts: app={app_bundle}, dmg={dmg_path} ===", flush=True)

    if not app_bundle.is_dir():
        raise AssertionError(f"Missing .app bundle directory: {app_bundle}")

    # 1. Read CFBundleExecutable dynamically from Contents/Info.plist (+ optional CFBundleIconFile check)
    info_plist_path = app_bundle / "Contents" / "Info.plist"
    if not info_plist_path.is_file():
        raise AssertionError(f"Missing Contents/Info.plist: {info_plist_path}")
    with info_plist_path.open("rb") as fh:
        plist_data = plistlib.load(fh)
    exec_name = plist_data.get("CFBundleExecutable")
    if not isinstance(exec_name, str) or not exec_name.strip():
        raise AssertionError(f"Contents/Info.plist missing non-empty string CFBundleExecutable: {info_plist_path}")
    exec_name = exec_name.strip()

    normalized_expected = [validate_safe_rel_path(r, "--expect-resource") for r in (expect_resources or [])]
    if any(p.as_posix() == "AppIcon.icns" for p in normalized_expected):
        icon_file = plist_data.get("CFBundleIconFile")
        if icon_file not in ("AppIcon", "AppIcon.icns"):
            raise AssertionError(
                f"Contents/Info.plist CFBundleIconFile must be 'AppIcon' or 'AppIcon.icns' "
                f"when AppIcon.icns is expected, got {icon_file!r}"
            )
        print(f"  [PASS] Info.plist CFBundleIconFile verified: {icon_file!r}", flush=True)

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
    for rel in normalized_expected:
        cand_res = app_bundle / "Contents" / "Resources" / rel
        cand_app = app_bundle / rel
        if cand_res.exists():
            print(f"  [PASS] Expected resource present: Contents/Resources/{rel.as_posix()}", flush=True)
        elif cand_app.exists():
            print(f"  [PASS] Expected resource present: {rel.as_posix()}", flush=True)
        else:
            raise AssertionError(
                f"Missing expected resource {rel.as_posix()!r}: checked {cand_res} and {cand_app}"
            )

    # 5. Check DMG size bounds [min_dmg_mib, max_dmg_mib) and UDIF koly v4 trailer
    if min_dmg_mib < 0 or max_dmg_mib <= 0 or min_dmg_mib >= max_dmg_mib:
        raise ValueError(f"Invalid DMG size bounds: [{min_dmg_mib}, {max_dmg_mib}) MiB")
    if not dmg_path.is_file():
        raise AssertionError(f"Missing DMG file: {dmg_path}")
    dmg_size = dmg_path.stat().st_size
    dmg_mib = dmg_size / (1024 * 1024)
    if dmg_size < 512:
        raise AssertionError(f"DMG truncated (< 512 B): {dmg_path} ({dmg_size} B)")
    if dmg_mib < min_dmg_mib or dmg_mib >= max_dmg_mib:
        raise AssertionError(
            f"DMG size out of bounds ({dmg_mib:.2f} MiB not in [{min_dmg_mib:.2f}, {max_dmg_mib:.2f}) MiB): {dmg_path}"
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
        f"({dmg_size:,} B / {dmg_mib:.2f} MiB in [{min_dmg_mib:.2f}, {max_dmg_mib:.2f}) MiB, "
        f"koly v{version}, hdr={header_size} B)",
        flush=True,
    )
    print("ALL NATIVE MACOS ARM64 ARTIFACT ASSERTIONS PASSED.", flush=True)


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Project-agnostic native macOS arm64 .app bundle and UDIF .dmg artifact verifier."
    )
    parser.add_argument("--app", required=True, help="Path to assembled .app bundle directory")
    parser.add_argument("--dmg", required=True, help="Path to assembled UDIF .dmg file")
    parser.add_argument(
        "--min-dmg-mib",
        type=float,
        default=6.0,
        help="Minimum expected DMG size in MiB, inclusive (default: 6.0)",
    )
    parser.add_argument(
        "--max-dmg-mib",
        type=float,
        default=15.0,
        help="Maximum expected DMG size in MiB, strictly exclusive (default: 15.0)",
    )
    parser.add_argument(
        "--expect-resource",
        action="append",
        default=[],
        metavar="REL_PATH",
        help="Repeatable relative path expected inside .app/Contents/Resources/ (or relative to .app)",
    )
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    verify_all(
        Path(args.app).expanduser().resolve(),
        Path(args.dmg).expanduser().resolve(),
        min_dmg_mib=args.min_dmg_mib,
        max_dmg_mib=args.max_dmg_mib,
        expect_resources=args.expect_resource,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
