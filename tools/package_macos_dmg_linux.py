#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Deterministic Linux -> macOS arm64 .app / .dmg cross-packager and verifier for Opuix Gallery.

Assembles a self-contained macOS arm64 application bundle strictly on Linux:
1. Validates staged JARs from `:gallery:stageMacosArm64AppJars` (`metadata.json` +
   intact `skiko-awt-runtime-macos-arm64-*.jar` with zero foreign-OS Skiko JARs).
2. Downloads and SHA-256-verifies the pinned Temurin 21 macOS aarch64 JDK archive.
3. Cross-links a minimal compressed macOS arm64 JRE via host JDK 21 `jlink --compress=zip-9`.
4. Cross-compiles `tools/macos_jvm_launcher.c` into an arm64 Mach-O launcher via clang + lld.
5. Writes bundle metadata (`Info.plist`, `PkgInfo`, icon) and signs nested runtime Mach-O
   binaries bottom-up with `rcodesign`.
6. Optionally builds a standalone DMG (`--build-dmg`) and verifies Mach-O/JAR/DMG integrity
   (`--verify-all`).
"""

from __future__ import annotations

import argparse
import base64
import hashlib
import json
import os
import plistlib
import shutil
import stat
import struct
import subprocess
import sys
import tarfile
import tempfile
import urllib.request
import zipfile
from pathlib import Path

MACOS_JDK_FILENAME = "OpenJDK21U-jdk_aarch64_mac_hotspot_21.0.13.1_2.tar.gz"
MACOS_JDK_URL = (
    "https://github.com/adoptium/temurin21-binaries/releases/download/"
    "jdk-21.0.13.1%2B2/OpenJDK21U-jdk_aarch64_mac_hotspot_21.0.13.1_2.tar.gz"
)
MACOS_JDK_SHA256 = "48067f2b7c958ed104a9d8a5749be7d25220b0a356b4d2d1bcfaab3e16ad0b14"
MACOS_JDK_VERSION = "21.0.13.1"

JLINK_MODULES = (
    "java.base,java.datatransfer,java.xml,java.prefs,"
    "java.desktop,java.logging,jdk.crypto.ec,jdk.unsupported"
)

MIN_MACOS_VERSION = "13.0"
MIN_DMG_BYTES = 20 * 1024 * 1024  # 20 MiB

MH_MAGIC_64 = 0xFEEDFACF
CPU_TYPE_ARM64 = 0x0100000C
MH_EXECUTE = 2
LC_CODE_SIGNATURE = 0x1D

MACHO_MAGICS = {
    b"\xcf\xfa\xed\xfe",  # MH_MAGIC_64 (LE)
    b"\xfe\xed\xfa\xcf",  # MH_MAGIC_64 (BE)
    b"\xce\xfa\xed\xfe",  # MH_MAGIC (LE)
    b"\xfe\xed\xfa\xce",  # MH_MAGIC (BE)
    b"\xca\xfe\xba\xbe",  # FAT_MAGIC
    b"\xbe\xba\xfe\xca",  # FAT_CIGAM
}

FORBIDDEN_SKIKO_PREFIXES = (
    "skiko-awt-runtime-all",
    "skiko-awt-runtime-linux-",
    "skiko-awt-runtime-windows-",
    "skiko-awt-runtime-macos-x64",
)


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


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


def is_macho_file(path: Path) -> bool:
    if path.is_symlink() or not path.is_file():
        return False
    try:
        with path.open("rb") as fh:
            magic = fh.read(4)
        return magic in MACHO_MAGICS
    except OSError:
        return False


def assert_macho_arm64(
    path: Path,
    *,
    expected_filetype: int | None = None,
    require_signature: bool = False,
) -> tuple[int, int, int]:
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
    if expected_filetype is not None and filetype != expected_filetype:
        raise AssertionError(f"{path}: expected Mach-O filetype {expected_filetype}, got {filetype}")

    if require_signature:
        has_sig = False
        off = 32
        end = min(len(data), 32 + sizeofcmds)
        for _ in range(ncmds):
            if off + 8 > end:
                raise AssertionError(f"{path}: truncated Mach-O load command at offset {off}")
            cmd, cmdsize = struct.unpack_from("<II", data, off)
            if cmdsize < 8 or off + cmdsize > end:
                raise AssertionError(f"{path}: invalid Mach-O load command size {cmdsize} at offset {off}")
            if cmd == LC_CODE_SIGNATURE:
                if cmdsize < 16 or off + 16 > len(data):
                    raise AssertionError(f"{path}: truncated LC_CODE_SIGNATURE at offset {off}")
                dataoff, datasize = struct.unpack_from("<II", data, off + 8)
                if datasize > 0 and dataoff + datasize <= len(data):
                    has_sig = True
            off += cmdsize
        if not has_sig:
            raise AssertionError(f"{path}: missing valid LC_CODE_SIGNATURE (0x1D) with datasize > 0")

    return magic, cputype, filetype


def validate_skiko_jars(app_jars_dir: Path) -> Path:
    if not app_jars_dir.is_dir():
        raise AssertionError(f"Missing app JAR directory: {app_jars_dir}")
    jars = sorted(app_jars_dir.glob("*.jar"))
    if not jars:
        raise AssertionError(f"No JARs found in {app_jars_dir}")

    forbidden = [
        j.name for j in jars
        if any(j.name.startswith(prefix) for prefix in FORBIDDEN_SKIKO_PREFIXES)
    ]
    if forbidden:
        raise AssertionError(f"Forbidden non-macos-arm64 Skiko JARs present in {app_jars_dir}: {forbidden}")

    macos_skiko_jars = [j for j in jars if j.name.startswith("skiko-awt-runtime-macos-arm64-")]
    if len(macos_skiko_jars) != 1:
        raise AssertionError(
            f"Expected exactly 1 skiko-awt-runtime-macos-arm64-*.jar in {app_jars_dir}, "
            f"found {[j.name for j in macos_skiko_jars]}"
        )

    skiko_jar = macos_skiko_jars[0]
    with zipfile.ZipFile(skiko_jar) as zf:
        dylib_entries = [name for name in zf.namelist() if name.endswith("libskiko-macos-arm64.dylib")]
        if not dylib_entries:
            raise AssertionError(f"{skiko_jar.name} does not contain libskiko-macos-arm64.dylib")
        dylib_hdr = zf.read(dylib_entries[0])[:16]
        magic, cputype, _, _ = struct.unpack("<IIII", dylib_hdr)
        if magic != MH_MAGIC_64 or cputype != CPU_TYPE_ARM64:
            raise AssertionError(
                f"{skiko_jar.name}:{dylib_entries[0]} is not Mach-O ARM64 "
                f"(magic=0x{magic:08X}, cputype=0x{cputype:08X})"
            )
    return skiko_jar


def ensure_macos_jdk_archive(cache_dir: Path) -> Path:
    cache_dir.mkdir(parents=True, exist_ok=True)
    archive = cache_dir / MACOS_JDK_FILENAME
    if archive.is_file():
        digest = sha256_file(archive)
        if digest == MACOS_JDK_SHA256:
            print(f"[cache] Verified {archive.name} (SHA-256 OK)", flush=True)
            return archive
        print(f"[cache] Checksum mismatch on cached {archive.name} ({digest}); re-downloading...", flush=True)
        archive.unlink()

    print(f"[fetch] Downloading {MACOS_JDK_URL} ...", flush=True)
    req = urllib.request.Request(MACOS_JDK_URL, headers={"User-Agent": "opuix-macos-packager/1.0"})
    tmp_path = archive.with_suffix(archive.suffix + ".part")
    with urllib.request.urlopen(req, timeout=300) as resp, tmp_path.open("wb") as out:
        shutil.copyfileobj(resp, out, length=1024 * 1024)
    digest = sha256_file(tmp_path)
    if digest != MACOS_JDK_SHA256:
        tmp_path.unlink(missing_ok=True)
        raise RuntimeError(
            f"SHA-256 verification failed for {MACOS_JDK_FILENAME}: "
            f"got {digest}, expected {MACOS_JDK_SHA256}"
        )
    tmp_path.replace(archive)
    print(f"[fetch] Saved and verified {archive} ({archive.stat().st_size:,} B)", flush=True)
    return archive


def resolve_tool(candidates: list[str], env_var: str | None = None) -> str:
    if env_var:
        from_env = os.environ.get(env_var)
        if from_env and Path(from_env).exists():
            return from_env
    for name in candidates:
        found = shutil.which(name)
        if found:
            return found
    raise RuntimeError(f"Required tool not found in PATH: {candidates}")


def resolve_jlink() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / "jlink"
        if candidate.is_file():
            return str(candidate)
    return resolve_tool(["jlink"])


def build_jlink_runtime(jdk_archive: Path, runtime_dir: Path, bundle_id: str) -> None:
    runtime_contents = runtime_dir / "Contents"
    runtime_home = runtime_contents / "Home"
    if runtime_dir.exists():
        shutil.rmtree(runtime_dir)
    runtime_contents.mkdir(parents=True, exist_ok=True)

    with tempfile.TemporaryDirectory(prefix="opuix_macos_jdk_") as tmp_str:
        tmp_dir = Path(tmp_str)
        print(f"[extract] Extracting jmods from {jdk_archive.name} ...", flush=True)
        with tarfile.open(jdk_archive, "r:gz") as tf:
            jmod_members = [m for m in tf.getmembers() if "/Contents/Home/jmods" in m.name or m.name.endswith("/jmods")]
            if not jmod_members:
                raise RuntimeError(f"No Contents/Home/jmods found in {jdk_archive.name}")
            tf.extractall(path=tmp_dir, members=jmod_members, filter="data")

        jmods_candidates = list(tmp_dir.glob("*/Contents/Home/jmods"))
        if not jmods_candidates:
            raise RuntimeError(f"Could not locate extracted Contents/Home/jmods in {tmp_dir}")
        jmods_dir = jmods_candidates[0]

        jlink_bin = resolve_jlink()
        run_cmd(
            [
                jlink_bin,
                "--module-path",
                str(jmods_dir),
                "--add-modules",
                JLINK_MODULES,
                "--strip-debug",
                "--no-man-pages",
                "--no-header-files",
                "--compress=zip-9",
                "--output",
                str(runtime_home),
            ],
            desc="cross-jlink macOS arm64 runtime",
        )

    # Prune auxiliary CLI binaries (e.g. keytool) while preserving bin/java for the native launcher.
    bin_dir = runtime_home / "bin"
    if bin_dir.is_dir():
        for item in sorted(bin_dir.iterdir()):
            if item.is_file() and item.name != "java":
                item.unlink()
    assert_macho_arm64(bin_dir / "java", expected_filetype=MH_EXECUTE)

    # Standard macOS JDK runtime bundle layout expects Contents/MacOS/libjli.dylib matching CFBundleExecutable.
    libjli_src = runtime_home / "lib" / "libjli.dylib"
    if libjli_src.is_file():
        runtime_macos = runtime_contents / "MacOS"
        runtime_macos.mkdir(parents=True, exist_ok=True)
        shutil.copy2(libjli_src, runtime_macos / "libjli.dylib")

    runtime_plist = {
        "CFBundleDevelopmentRegion": "English",
        "CFBundleExecutable": "libjli.dylib",
        "CFBundleIdentifier": f"{bundle_id}.runtime",
        "CFBundleInfoDictionaryVersion": "6.0",
        "CFBundleName": "OpuixGallery Runtime",
        "CFBundlePackageType": "BNDL",
        "CFBundleShortVersionString": MACOS_JDK_VERSION,
        "CFBundleSignature": "????",
        "CFBundleVersion": MACOS_JDK_VERSION,
    }
    with (runtime_contents / "Info.plist").open("wb") as fh:
        plistlib.dump(runtime_plist, fh, fmt=plistlib.FMT_XML, sort_keys=True)


def compile_launcher(launcher_src: Path, output_bin: Path) -> None:
    sdkroot = os.environ.get("MACOSX_SDKROOT") or os.environ.get("SDKROOT")
    if not sdkroot or not Path(sdkroot).is_dir():
        raise RuntimeError(
            "MACOSX_SDKROOT (or SDKROOT) must point to a valid macOS SDK directory "
            f"(got {sdkroot!r})"
        )
    clang = resolve_tool(["clang-18", "clang"])
    output_bin.parent.mkdir(parents=True, exist_ok=True)
    run_cmd(
        [
            clang,
            f"--target=arm64-apple-macos{MIN_MACOS_VERSION}",
            "-isysroot",
            sdkroot,
            f"-mmacosx-version-min={MIN_MACOS_VERSION}",
            "-fuse-ld=lld",
            "-Os",
            "-std=c11",
            "-Wall",
            "-Wextra",
            "-Wl,-dead_strip",
            "-o",
            str(output_bin),
            str(launcher_src),
        ],
        desc="cross-compile arm64 launcher",
    )
    strip_bin = shutil.which("llvm-strip-18") or shutil.which("llvm-strip")
    if strip_bin:
        run_cmd([strip_bin, str(output_bin)], desc="strip arm64 launcher")
    output_bin.chmod(output_bin.stat().st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)


def sign_nested_runtime(runtime_dir: Path, entitlements: Path) -> None:
    rcodesign = resolve_tool(["rcodesign"], env_var="RCODESIGN_BIN")
    # Strip RCODESIGN_BIN from subprocess environment to avoid conflicts inside rcodesign.
    sign_env = {k: v for k, v in os.environ.items() if k != "RCODESIGN_BIN"}

    p12_b64 = os.environ.get("MACOS_CERT_P12_BASE64", "").strip()
    p12_pwd = os.environ.get("MACOS_CERT_P12_PASSWORD", "")

    p12_tmp: Path | None = None
    p12_pwd_tmp: Path | None = None
    try:
        base_args = [rcodesign, "sign"]
        if p12_b64:
            fd, p12_name = tempfile.mkstemp(prefix="opuix_cert_", suffix=".p12")
            os.close(fd)
            p12_tmp = Path(p12_name)
            p12_tmp.chmod(0o600)
            p12_tmp.write_bytes(base64.b64decode(p12_b64))
            base_args.extend(["--p12-file", str(p12_tmp), "--code-signature-flags", "runtime"])
            if p12_pwd:
                pwd_fd, pwd_name = tempfile.mkstemp(prefix="opuix_cert_pwd_", suffix=".txt")
                os.close(pwd_fd)
                p12_pwd_tmp = Path(pwd_name)
                p12_pwd_tmp.chmod(0o600)
                p12_pwd_tmp.write_bytes(p12_pwd.encode("utf-8"))
                base_args.extend(["--p12-password-file", str(p12_pwd_tmp)])

        runtime_home = runtime_dir / "Contents" / "Home"
        if not runtime_home.is_dir():
            raise RuntimeError(f"Missing runtime home directory: {runtime_home}")

        # 1. Sign all nested Mach-O shared libraries (*.dylib, *.jnilib) under Contents/runtime
        libs = sorted(
            p for p in runtime_dir.rglob("*")
            if p.suffix in {".dylib", ".jnilib"} and is_macho_file(p)
        )
        print(f"[sign] Signing {len(libs)} runtime Mach-O libraries bottom-up ...", flush=True)
        for lib in libs:
            run_cmd([*base_args, str(lib)], env=sign_env, desc=f"sign {lib.name}")

        # 2. Sign lib/jspawnhelper and bin/* Mach-O executables with JVM entitlements
        exec_targets: list[Path] = []
        jspawn = runtime_home / "lib" / "jspawnhelper"
        if is_macho_file(jspawn):
            exec_targets.append(jspawn)
        bin_dir = runtime_home / "bin"
        if bin_dir.is_dir():
            for item in sorted(bin_dir.iterdir()):
                if is_macho_file(item):
                    exec_targets.append(item)

        print(f"[sign] Signing {len(exec_targets)} runtime Mach-O executables with entitlements ...", flush=True)
        for exe in exec_targets:
            run_cmd(
                [*base_args, "--entitlements-xml-file", str(entitlements), str(exe)],
                env=sign_env,
                desc=f"sign {exe.name}",
            )

        # 3. Sign the nested runtime bundle itself
        run_cmd(
            [*base_args, str(runtime_dir)],
            env=sign_env,
            desc="sign Contents/runtime bundle",
        )
    finally:
        if p12_tmp is not None:
            p12_tmp.unlink(missing_ok=True)
        if p12_pwd_tmp is not None:
            p12_pwd_tmp.unlink(missing_ok=True)


def write_app_info_plist(
    *,
    app_name: str,
    display_name: str,
    bundle_id: str,
    package_version: str,
    destinations: list[Path],
) -> None:
    plist_data = {
        "CFBundleDevelopmentRegion": "en",
        "CFBundleDisplayName": display_name,
        "CFBundleExecutable": app_name,
        "CFBundleIconFile": f"{app_name}.icns",
        "CFBundleIdentifier": bundle_id,
        "CFBundleInfoDictionaryVersion": "6.0",
        "CFBundleName": app_name,
        "CFBundlePackageType": "APPL",
        "CFBundleShortVersionString": package_version,
        "CFBundleSignature": "????",
        "CFBundleVersion": package_version,
        "LSMinimumSystemVersion": MIN_MACOS_VERSION,
        "NSHighResolutionCapable": True,
        "NSMicrophoneUsageDescription": (
            "Opuix Gallery uses the microphone to demonstrate live voice dictation and waveform controls."
        ),
        "NSSupportsAutomaticGraphicsSwitching": True,
    }
    for dest in destinations:
        dest.parent.mkdir(parents=True, exist_ok=True)
        with dest.open("wb") as fh:
            plistlib.dump(plist_data, fh, fmt=plistlib.FMT_XML, sort_keys=True)


def build_standalone_dmg(app_bundle: Path, dmg_out: Path, volume_name: str) -> None:
    """Optional standalone Linux UDIF DMG builder using genisoimage/mkfs.hfsplus + dmg tool."""
    dmg_tool = shutil.which("dmg")
    if not dmg_tool:
        raise RuntimeError("Standalone --build-dmg requires 'dmg' tool (provided by darwinkit setup-toolchain)")
    dmg_out.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="opuix_dmg_") as tmp_str:
        tmp_dir = Path(tmp_str)
        staging = tmp_dir / "stage"
        staging.mkdir()
        shutil.copytree(app_bundle, staging / app_bundle.name, symlinks=True)
        os.symlink("/Applications", staging / "Applications")

        raw_img = tmp_dir / "raw.img"
        geniso = shutil.which("genisoimage") or shutil.which("mkisofs")
        if geniso:
            run_cmd(
                [geniso, "-V", volume_name, "-D", "-R", "-apple", "-no-pad", "-o", str(raw_img), str(staging)],
                desc="build HFS+/ISO staging image",
            )
        else:
            raise RuntimeError("Standalone --build-dmg requires genisoimage or mkisofs in PATH")
        run_cmd([dmg_tool, "build", str(raw_img), str(dmg_out)], desc="compress UDIF DMG")


def verify_all(app_bundle: Path, dmg_path: Path) -> None:
    print(f"=== Verifying macOS arm64 artifacts: app={app_bundle}, dmg={dmg_path} ===", flush=True)

    # 1. Native launcher is 64-bit Mach-O ARM64 executable with valid LC_CODE_SIGNATURE
    launcher = app_bundle / "Contents" / "MacOS" / "OpuixGallery"
    m1, c1, f1 = assert_macho_arm64(launcher, expected_filetype=MH_EXECUTE, require_signature=True)
    print(f"  [PASS] Launcher Mach-O ARM64 + LC_CODE_SIGNATURE: {launcher} (magic=0x{m1:08X}, cpu=0x{c1:08X}, type={f1})")

    # 2. Embedded jlink java binary is 64-bit Mach-O ARM64 executable with valid LC_CODE_SIGNATURE
    java_bin = app_bundle / "Contents" / "runtime" / "Contents" / "Home" / "bin" / "java"
    m2, c2, f2 = assert_macho_arm64(java_bin, expected_filetype=MH_EXECUTE, require_signature=True)
    print(f"  [PASS] Runtime java Mach-O ARM64 + LC_CODE_SIGNATURE: {java_bin} (magic=0x{m2:08X}, cpu=0x{c2:08X}, type={f2})")

    # 3. Contents/app/ contains skiko-awt-runtime-macos-arm64-*.jar (with libskiko-macos-arm64.dylib)
    #    and zero linux-*/windows-*/runtime-all-* Skiko JARs
    skiko_jar = validate_skiko_jars(app_bundle / "Contents" / "app")
    print(f"  [PASS] Skiko runtime JAR verified: {skiko_jar.name} ({skiko_jar.stat().st_size:,} B)")

    # 4. DMG has valid 512-byte UDIF koly trailer (version 4) and size >= 20 MiB
    if not dmg_path.is_file():
        raise AssertionError(f"Missing DMG file: {dmg_path}")
    dmg_size = dmg_path.stat().st_size
    if dmg_size < MIN_DMG_BYTES:
        raise AssertionError(
            f"DMG too small ({dmg_size:,} B = {dmg_size / 1024 / 1024:.2f} MiB < 20.00 MiB): {dmg_path}"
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
        f"({dmg_size:,} B / {dmg_size / 1024 / 1024:.2f} MiB, koly v{version}, hdr={header_size} B)"
    )
    print("ALL 4 PHASE-2 MACOS ARTIFACT ASSERTIONS PASSED.", flush=True)


def assemble_app_bundle(args: argparse.Namespace) -> Path:
    stage_dir = Path(args.stage_dir).resolve()
    out_dir = Path(args.out_dir).resolve()
    icon_path = Path(args.icon).resolve()
    launcher_src = Path(args.launcher_src).resolve()
    entitlements = Path(args.entitlements).resolve()
    jdk_cache_dir = Path(args.jdk_cache_dir).expanduser().resolve()

    metadata_path = stage_dir / "metadata.json"
    if not metadata_path.is_file():
        raise RuntimeError(f"Missing staged metadata.json: {metadata_path}")
    metadata = json.loads(metadata_path.read_text(encoding="utf-8"))

    app_name = metadata["appName"]
    display_name = metadata.get("displayName", "Opuix Gallery")
    bundle_id = metadata["bundleId"]
    package_version = metadata["packageVersion"]

    stage_app_dir = stage_dir / "app"
    skiko_jar = validate_skiko_jars(stage_app_dir)
    print(f"[stage] Validated staged app JARs ({skiko_jar.name} intact)", flush=True)

    if not icon_path.is_file():
        raise RuntimeError(f"Missing macOS icon file: {icon_path}")
    if not launcher_src.is_file():
        raise RuntimeError(f"Missing launcher C source: {launcher_src}")
    if not entitlements.is_file():
        raise RuntimeError(f"Missing entitlements plist: {entitlements}")

    jdk_archive = ensure_macos_jdk_archive(jdk_cache_dir)

    out_dir.mkdir(parents=True, exist_ok=True)
    app_bundle = out_dir / f"{app_name}.app"
    if app_bundle.exists():
        shutil.rmtree(app_bundle)

    contents_dir = app_bundle / "Contents"
    macos_dir = contents_dir / "MacOS"
    resources_dir = contents_dir / "Resources"
    app_dir = contents_dir / "app"
    runtime_dir = contents_dir / "runtime"

    for d in (macos_dir, resources_dir, app_dir):
        d.mkdir(parents=True, exist_ok=True)

    # 1. Cross-link macOS arm64 JRE runtime
    build_jlink_runtime(jdk_archive, runtime_dir, bundle_id)

    # 2. Cross-compile native arm64 Mach-O launcher
    compile_launcher(launcher_src, macos_dir / app_name)

    # 3. Copy staged JARs intact into Contents/app/
    jar_count = 0
    for jar in sorted(stage_app_dir.glob("*.jar")):
        shutil.copy2(jar, app_dir / jar.name)
        jar_count += 1
    print(f"[copy] Copied {jar_count} JARs into {app_dir}", flush=True)

    # 4. Copy icon & write PkgInfo + Info.plist (plus sibling copy for package-macos input)
    shutil.copy2(icon_path, resources_dir / f"{app_name}.icns")
    (contents_dir / "PkgInfo").write_bytes(b"APPL????")
    write_app_info_plist(
        app_name=app_name,
        display_name=display_name,
        bundle_id=bundle_id,
        package_version=package_version,
        destinations=[contents_dir / "Info.plist", out_dir / "Info.plist"],
    )

    # 5. Sign nested runtime Mach-O binaries bottom-up
    sign_nested_runtime(runtime_dir, entitlements)

    if args.build_dmg:
        build_standalone_dmg(app_bundle, Path(args.build_dmg).resolve(), display_name)

    print(f"[done] Assembled {app_bundle}", flush=True)
    return app_bundle


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Linux -> macOS arm64 .app/.dmg packager and verifier for Opuix Gallery."
    )
    parser.add_argument("--stage-dir", default="gallery/build/macos-linux-stage")
    parser.add_argument("--out-dir", default="gallery/build/macos-linux-out")
    parser.add_argument("--icon", default="gallery/icons/OpuixGallery.icns")
    parser.add_argument("--launcher-src", default="tools/macos_jvm_launcher.c")
    parser.add_argument("--entitlements", default="tools/macos_entitlements.plist")
    parser.add_argument("--jdk-cache-dir", default="~/.cache/opuix-macos-jdk")
    parser.add_argument("--build-dmg", default=None, help="Optional standalone output DMG path")
    parser.add_argument("--verify-all", action="store_true", help="Verify assembled .app and .dmg")
    parser.add_argument("--app", default=None, help=".app bundle path for --verify-all")
    parser.add_argument("--dmg", default=None, help=".dmg path for --verify-all")
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    if args.verify_all:
        if not args.app or not args.dmg:
            raise SystemExit("--verify-all requires both --app and --dmg")
        verify_all(Path(args.app).resolve(), Path(args.dmg).resolve())
        return 0

    app_bundle = assemble_app_bundle(args)
    if args.build_dmg:
        verify_all(app_bundle, Path(args.build_dmg).resolve())
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
