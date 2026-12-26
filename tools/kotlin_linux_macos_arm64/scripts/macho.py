#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Verify a thin Mach-O image's CPU and its LC_BUILD_VERSION directly.

Usage: macho.py PATH PLATFORM [FILETYPE] [--arch arm64|x86_64] [--min-os X.Y[.Z]] [--macos-min X.Y[.Z]] [--ios-min X.Y[.Z]]

For macOS (PLATFORM == 1), honors --min-os / --macos-min first, then MACOS_MIN (default: 13.0).
For iOS platforms (2 / 7), honors --min-os / --ios-min first, then IOS_MIN (default: 17.0).
"""
from __future__ import annotations

import os
import struct
import sys
from pathlib import Path

CPUS = {"arm64": 0x0100000C, "x86_64": 0x01000007}
PLATFORM_NAMES = {
    1: "macOS",
    2: "iOS",
    3: "tvOS",
    4: "watchOS",
    7: "iOS Simulator",
    8: "tvOS Simulator",
    9: "watchOS Simulator",
}


def parse_os_min(raw: str, *, label: str = "OS_MIN") -> tuple[int, str]:
    text = raw.strip()
    if not text:
        raise ValueError(f"{label} must not be empty")
    parts = text.split(".")
    if not (1 <= len(parts) <= 3):
        raise ValueError(f"Invalid {label} version {raw!r}: expected X, X.Y, or X.Y.Z")
    nums: list[int] = []
    for part in parts:
        if not part or not part.isascii() or not part.isdigit():
            raise ValueError(f"Invalid {label} version {raw!r}: non-numeric component {part!r}")
        nums.append(int(part))
    major = nums[0]
    minor = nums[1] if len(nums) > 1 else 0
    patch = nums[2] if len(nums) > 2 else 0
    if not (1 <= major <= 0xFFFF and 0 <= minor <= 0xFF and 0 <= patch <= 0xFF):
        raise ValueError(f"Invalid {label} version {raw!r}: component out of Mach-O range")
    packed = (major << 16) | (minor << 8) | patch
    return packed, text


def normalize_os_min(raw_env: str | None, *, default: str, label: str = "OS_MIN") -> str:
    """Normalize an optional deployment-target env value and validate it."""
    val = raw_env.strip() if raw_env and raw_env.strip() else default
    _, normalized = parse_os_min(val, label=label)
    return normalized


def parse_ios_min(raw: str) -> tuple[int, str]:
    return parse_os_min(raw, label="IOS_MIN")


def normalize_ios_min(raw_env: str | None, default: str = "17.0") -> str:
    """Normalize an optional IOS_MIN env value (unset/blank defaults to 17.0) and validate it."""
    return normalize_os_min(raw_env, default=default, label="IOS_MIN")


def parse_macos_min(raw: str) -> tuple[int, str]:
    return parse_os_min(raw, label="MACOS_MIN")


def normalize_macos_min(raw_env: str | None, default: str = "13.0") -> str:
    """Normalize an optional MACOS_MIN env value (unset/blank defaults to 13.0) and validate it."""
    return normalize_os_min(raw_env, default=default, label="MACOS_MIN")


def format_macho_version(packed: int) -> str:
    major = (packed >> 16) & 0xFFFF
    minor = (packed >> 8) & 0xFF
    patch = packed & 0xFF
    return f"{major}.{minor}.{patch}" if patch else f"{major}.{minor}"


def verify_macho(
    path: Path,
    expected_platform: int,
    expected_filetype: int | None = None,
    arch: str = "arm64",
    ios_min: str | None = None,
    macos_min: str | None = None,
    min_os: str | None = None,
) -> None:
    def require(condition: bool, message: str) -> None:
        if not condition:
            sys.exit(f"{path} {message}")

    if arch not in CPUS:
        sys.exit(f"Unsupported --arch {arch!r}; supported: {', '.join(CPUS)}")

    is_macos = expected_platform == 1
    plat_label = PLATFORM_NAMES.get(expected_platform, f"platform {expected_platform}")

    try:
        if min_os is not None:
            expected_minos, display_min = parse_os_min(min_os, label="MIN_OS")
        elif is_macos:
            if macos_min is not None:
                expected_minos, display_min = parse_macos_min(macos_min)
            else:
                normalized = normalize_macos_min(os.environ.get("MACOS_MIN"))
                expected_minos, display_min = parse_macos_min(normalized)
        else:
            if ios_min is not None:
                expected_minos, display_min = parse_ios_min(ios_min)
            else:
                normalized = normalize_ios_min(os.environ.get("IOS_MIN"))
                expected_minos, display_min = parse_ios_min(normalized)
    except ValueError as exc:
        sys.exit(str(exc))

    data = path.read_bytes()
    require(len(data) >= 32, "has a truncated Mach-O header")
    magic, cpu, _, kind, count, command_bytes, _, _ = struct.unpack_from("<8I", data)
    require((magic, cpu) == (0xFEEDFACF, CPUS[arch]), f"is not thin {arch} Mach-O")
    if expected_filetype is not None:
        require(kind == expected_filetype, f"has unexpected Mach-O file type {kind}")
    offset = 32
    end = offset + command_bytes
    require(end <= len(data), "has truncated Mach-O load commands")
    versions: list[tuple[int, int]] = []
    for _ in range(count):
        require(offset + 8 <= end, "has a truncated Mach-O load command header")
        cmd, size = struct.unpack_from("<II", data, offset)
        require(size >= 8 and offset + size <= end, "has an invalid Mach-O load command size")
        if cmd == 0x32:
            require(size >= 24, "has a truncated LC_BUILD_VERSION")
            versions.append(struct.unpack_from("<II", data, offset + 8))
        offset += size
    require(offset == end, "has an inconsistent Mach-O load command table size")
    formatted = [(p, format_macho_version(v)) for p, v in versions]
    require(
        len(versions) == 1 and versions[0][1] == expected_minos,
        f"must have one LC_BUILD_VERSION with minimum {plat_label} {display_min}, found {formatted}",
    )
    actual_platform = versions[0][0]
    if actual_platform != expected_platform:
        sys.exit(f"Mach-O platform mismatch (expected {expected_platform}, found {actual_platform})")


def main(argv: list[str] | None = None) -> None:
    args = list(sys.argv[1:] if argv is None else argv)
    arch = "arm64"
    ios_min: str | None = None
    macos_min: str | None = None
    min_os: str | None = None
    positional: list[str] = []
    i = 0
    while i < len(args):
        arg = args[i]
        if arg == "--arch":
            if i + 1 >= len(args):
                sys.exit("--arch needs a value: " + ", ".join(CPUS))
            arch = args[i + 1]
            i += 2
        elif arg.startswith("--arch="):
            arch = arg.split("=", 1)[1]
            i += 1
        elif arg == "--ios-min":
            if i + 1 >= len(args):
                sys.exit("--ios-min needs a version value (e.g. 16.0 or 17.0)")
            ios_min = args[i + 1]
            i += 2
        elif arg.startswith("--ios-min="):
            ios_min = arg.split("=", 1)[1]
            i += 1
        elif arg == "--macos-min":
            if i + 1 >= len(args):
                sys.exit("--macos-min needs a version value (e.g. 13.0 or 14.0)")
            macos_min = args[i + 1]
            i += 2
        elif arg.startswith("--macos-min="):
            macos_min = arg.split("=", 1)[1]
            i += 1
        elif arg == "--min-os":
            if i + 1 >= len(args):
                sys.exit("--min-os needs a version value (e.g. 13.0 or 17.0)")
            min_os = args[i + 1]
            i += 2
        elif arg.startswith("--min-os="):
            min_os = arg.split("=", 1)[1]
            i += 1
        elif arg.startswith("-"):
            sys.exit(f"Unknown option: {arg}")
        else:
            positional.append(arg)
            i += 1

    if len(positional) < 2 or len(positional) > 3:
        sys.exit(
            "Usage: macho.py PATH PLATFORM [FILETYPE] [--arch arm64|x86_64] "
            "[--min-os X.Y[.Z]] [--macos-min X.Y[.Z]] [--ios-min X.Y[.Z]]"
        )

    path = Path(positional[0])
    expected_platform = int(positional[1])
    expected_filetype = int(positional[2]) if len(positional) > 2 else None
    verify_macho(
        path=path,
        expected_platform=expected_platform,
        expected_filetype=expected_filetype,
        arch=arch,
        ios_min=ios_min,
        macos_min=macos_min,
        min_os=min_os,
    )


if __name__ == "__main__":
    main()
