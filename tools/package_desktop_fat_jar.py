#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Physical-limit runnable Desktop Fat JAR packager and verifier for Opuix Gallery.

Merges ProGuard-shrunk JVM JARs with a single target-platform Skiko native runtime
(`windows-x64` or `linux-x64`), strips redundant metadata/foreign native libraries,
merges `META-INF/services/*`, normalizes timestamps, and compresses with 7-Zip ultra deflate.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

REQUIRED_FONTS = (
    "font/opuix_sans_var.ttf",
    "font/opuix_sans_italic_var.ttf",
    "font/opuix_serif_var.ttf",
    "font/opuix_serif_italic_var.ttf",
    "font/opuix_mono_var.ttf",
    "font/opuix_cjk_serif_display.ttf",
)

NATIVE_EXTS = (".so", ".dll", ".dylib", ".a", ".jnilib")

TARGET_SPECS = {
    "windows-x64": {
        "skiko_key": "windowsSkikoJar",
        "skiko_bin": "skiko-windows-x64.dll",
        "skiko_sha": "skiko-windows-x64.dll.sha256",
        "include_icu": True,
        "native_ext": ".dll",
        "jna_dir": "win32-x86-64",
    },
    "linux-x64": {
        "skiko_key": "linuxSkikoJar",
        "skiko_bin": "libskiko-linux-x64.so",
        "skiko_sha": "libskiko-linux-x64.so.sha256",
        "include_icu": False,
        "native_ext": ".so",
        "jna_dir": "linux-x86-64",
    },
}

MIN_JAR_BYTES = 8 * 1024 * 1024   # 8 MiB
MAX_JAR_BYTES = 18 * 1024 * 1024  # 18 MiB
NORMALIZED_MTIME = 1735689600     # 2025-01-01T00:00:00Z


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def resolve_7z() -> str:
    env_bin = os.environ.get("SEVEN_ZIP")
    if env_bin and Path(env_bin).is_file():
        return env_bin
    for name in ("7z", "7za", "7zz"):
        found = shutil.which(name)
        if found:
            return found
    if os.name == "nt":
        candidates: list[Path] = []
        for env_key in ("ProgramFiles", "ProgramFiles(x86)", "ProgramW6432"):
            base = os.environ.get(env_key)
            if base:
                candidates.append(Path(base) / "7-Zip" / "7z.exe")
        for drive in ("D", "C", "E"):
            candidates.append(Path(f"{drive}:/Program Files/7-Zip/7z.exe"))
        for cand in candidates:
            if cand.is_file():
                return str(cand)
    raise RuntimeError("7z executable not found in PATH (set SEVEN_ZIP or install p7zip-full / 7-Zip)")


def should_skip_entry(name: str, target_spec: dict[str, object]) -> bool:
    if name.endswith("/"):
        return True
    upper = name.upper()
    if name == "META-INF/MANIFEST.MF":
        return True
    if upper.startswith("META-INF/") and (
        upper.endswith(".SF") or upper.endswith(".DSA") or upper.endswith(".RSA") or upper.endswith(".EC")
    ):
        return True
    if (
        name.startswith("META-INF/maven/")
        or name.startswith("META-INF/proguard/")
        or name.startswith("META-INF/com.android.tools/")
    ):
        return True
    if name.startswith("META-INF/") and name.endswith(".kotlin_module"):
        return True
    if name.endswith(".kotlin_builtins"):
        return True
    if name == "DebugProbesKt.bin" or name == "module-info.class":
        return True
    if name.startswith("META-INF/versions/") and name.endswith("/module-info.class"):
        return True
    base_upper = Path(name).name.upper()
    if upper.startswith("META-INF/") and (
        base_upper.startswith("LICENSE")
        or base_upper.startswith("NOTICE")
        or base_upper.startswith("DEPENDENCIES")
        or base_upper in {"AL2.0", "LGPL2.1"}
        or name.endswith(".version")
    ):
        return True
    if name == "icudtl.dat":
        return True
    if any(name.endswith(ext) for ext in NATIVE_EXTS):
        if name.startswith("com/sun/jna/"):
            jna_dir = str(target_spec["jna_dir"])
            if jna_dir in name and name.endswith(str(target_spec["native_ext"])):
                return False
        return True
    if name.endswith(".sha256") and ("skiko-" in name or "libskiko-" in name):
        return True
    return False


def normalize_tree_mtimes(root: Path) -> None:
    for item in root.rglob("*"):
        os.utime(item, (NORMALIZED_MTIME, NORMALIZED_MTIME))


def build_fat_jar(inputs_path: Path, target: str, out_jar: Path) -> None:
    if target not in TARGET_SPECS:
        raise ValueError(f"Unsupported target {target!r}; expected one of {sorted(TARGET_SPECS)}")
    spec = TARGET_SPECS[target]

    inputs = json.loads(inputs_path.read_text(encoding="utf-8"))
    pg_dir = Path(inputs["proguardDir"])
    main_class = str(inputs["mainClass"])
    skiko_jar = Path(inputs[str(spec["skiko_key"])])
    license_file = Path(inputs["licenseFile"])

    if not pg_dir.is_dir():
        raise RuntimeError(f"ProGuard JAR directory not found: {pg_dir}")
    if not skiko_jar.is_file():
        raise RuntimeError(f"Target Skiko runtime JAR not found: {skiko_jar}")

    source_jars = sorted(
        p for p in pg_dir.glob("*.jar")
        if not p.name.startswith("skiko-awt-runtime-")
    )
    if not source_jars:
        raise RuntimeError(f"No ProGuard JARs found in {pg_dir}")

    seven_z = resolve_7z()
    services: dict[str, list[str]] = {}

    with tempfile.TemporaryDirectory(prefix="opuix_fatjar_") as tmp_str:
        stage = Path(tmp_str) / "jar_root"
        stage.mkdir(parents=True, exist_ok=True)

        extracted_count = 0
        seen_lower: dict[str, str] = {}
        for jar_path in source_jars:
            with zipfile.ZipFile(jar_path) as zf:
                for info in zf.infolist():
                    name = info.filename
                    if name.startswith("META-INF/services/") and not name.endswith("/"):
                        text = zf.read(info).decode("utf-8", errors="ignore")
                        bucket = services.setdefault(name, [])
                        for raw_line in text.splitlines():
                            line = raw_line.strip()
                            if line and not line.startswith("#") and line not in bucket:
                                bucket.append(line)
                        continue
                    if should_skip_entry(name, spec):
                        continue
                    lower_key = name.lower()
                    prev = seen_lower.get(lower_key)
                    if prev is not None:
                        if prev != name:
                            raise RuntimeError(
                                f"Case-insensitive entry collision: {prev!r} vs {name!r} (in {jar_path.name}); "
                                "ensure -dontusemixedcaseclassnames is enabled in ProGuard rules"
                            )
                        continue
                    seen_lower[lower_key] = name
                    dest = stage / name
                    dest.parent.mkdir(parents=True, exist_ok=True)
                    dest.write_bytes(zf.read(info))
                    extracted_count += 1

        # Write merged META-INF/services/*
        for svc_path, lines in sorted(services.items()):
            dest = stage / svc_path
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")

        # Write minimal MANIFEST.MF and single LICENSE
        meta_inf = stage / "META-INF"
        meta_inf.mkdir(parents=True, exist_ok=True)
        (meta_inf / "MANIFEST.MF").write_text(
            f"Manifest-Version: 1.0\nMain-Class: {main_class}\n",
            encoding="utf-8",
            newline="\n",
        )
        if license_file.is_file():
            shutil.copyfile(license_file, meta_inf / "LICENSE")

        # Inject target platform Skiko native payload
        skiko_bin_name = str(spec["skiko_bin"])
        skiko_sha_name = str(spec["skiko_sha"])
        with zipfile.ZipFile(skiko_jar) as szf:
            if skiko_bin_name not in szf.namelist():
                raise RuntimeError(f"{skiko_jar.name} missing {skiko_bin_name}")
            bin_dest = stage / skiko_bin_name
            bin_dest.write_bytes(szf.read(skiko_bin_name))

            if target == "linux-x64" and sys.platform.startswith("linux"):
                strip_bin = shutil.which("strip")
                if strip_bin:
                    before = bin_dest.stat().st_size
                    subprocess.run([strip_bin, "--strip-unneeded", str(bin_dest)], check=True)
                    after = bin_dest.stat().st_size
                    print(f"[strip] {skiko_bin_name}: {before:,} B -> {after:,} B", flush=True)

            # Always write exact lowercase 64-hex SHA-256 matching the injected binary bytes
            bin_sha = sha256_bytes(bin_dest.read_bytes())
            (stage / skiko_sha_name).write_text(bin_sha, encoding="ascii", newline="\n")

            if bool(spec["include_icu"]):
                if "icudtl.dat" not in szf.namelist():
                    raise RuntimeError(f"{skiko_jar.name} missing icudtl.dat")
                (stage / "icudtl.dat").write_bytes(szf.read("icudtl.dat"))

        normalize_tree_mtimes(stage)

        out_jar.parent.mkdir(parents=True, exist_ok=True)
        if out_jar.exists():
            out_jar.unlink()

        cmd = [
            seven_z,
            "a",
            "-tzip",
            "-mx=9",
            "-mfb=258",
            "-mpass=15",
            "-mtc=off",
            str(out_jar.resolve()),
            ".",
        ]
        proc = subprocess.run(cmd, cwd=str(stage), capture_output=True, text=True)
        if proc.returncode != 0:
            raise RuntimeError(f"7z failed (rc={proc.returncode}): {proc.stdout}\n{proc.stderr}")

    size = out_jar.stat().st_size
    print(
        f"[built] {out_jar} ({target}): {size:,} B ({size / 1024 / 1024:.2f} MiB), "
        f"{extracted_count} merged entries from {len(source_jars)} JARs",
        flush=True,
    )


def verify_fat_jar(jar_path: Path, target: str) -> None:
    if target not in TARGET_SPECS:
        raise AssertionError(f"Unsupported target: {target}")
    spec = TARGET_SPECS[target]

    if not jar_path.is_file():
        raise AssertionError(f"Missing Fat JAR: {jar_path}")
    size = jar_path.stat().st_size
    if not (MIN_JAR_BYTES <= size <= MAX_JAR_BYTES):
        raise AssertionError(
            f"{jar_path.name} size {size:,} B ({size / 1024 / 1024:.2f} MiB) outside expected [8, 18] MiB range"
        )

    skiko_bin_name = str(spec["skiko_bin"])
    skiko_sha_name = str(spec["skiko_sha"])
    native_ext = str(spec["native_ext"])
    jna_dir = str(spec["jna_dir"])

    with zipfile.ZipFile(jar_path) as zf:
        names = set(zf.namelist())

        manifest = zf.read("META-INF/MANIFEST.MF").decode("utf-8")
        if "Main-Class: com.nl8526.opuix.gallery.MainKt" not in manifest:
            raise AssertionError(f"Invalid Main-Class in MANIFEST.MF:\n{manifest}")

        if "com/nl8526/opuix/gallery/MainKt.class" not in names:
            raise AssertionError("Missing com/nl8526/opuix/gallery/MainKt.class")

        missing_fonts = [f for f in REQUIRED_FONTS if f not in names]
        if missing_fonts:
            raise AssertionError(f"Missing bundled fonts: {missing_fonts}")

        if skiko_bin_name not in names or skiko_sha_name not in names:
            raise AssertionError(f"Missing target Skiko payload ({skiko_bin_name} / {skiko_sha_name})")

        actual_sha = sha256_bytes(zf.read(skiko_bin_name))
        recorded_sha = zf.read(skiko_sha_name).decode("ascii").strip()
        if len(recorded_sha) != 64 or recorded_sha != actual_sha:
            raise AssertionError(f"SHA-256 mismatch for {skiko_bin_name}: recorded={recorded_sha!r}, actual={actual_sha!r}")

        has_icu = "icudtl.dat" in names
        if bool(spec["include_icu"]) and not has_icu:
            raise AssertionError("windows-x64 Fat JAR missing icudtl.dat")
        if not bool(spec["include_icu"]) and has_icu:
            raise AssertionError("linux-x64 Fat JAR must NOT include icudtl.dat")

        foreign_natives: list[str] = []
        for name in names:
            if any(name.endswith(ext) for ext in NATIVE_EXTS):
                if name == skiko_bin_name:
                    continue
                if name.startswith("com/sun/jna/") and jna_dir in name and name.endswith(native_ext):
                    continue
                foreign_natives.append(name)
        if foreign_natives:
            raise AssertionError(f"Foreign native libraries found in {jar_path.name}: {foreign_natives}")

    print(
        f"[PASS] Verified {jar_path.name} ({target}): {size:,} B ({size / 1024 / 1024:.2f} MiB), "
        f"MainKt OK, 6/6 fonts OK, {skiko_bin_name} SHA-256 OK, 0 foreign natives",
        flush=True,
    )


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Package and verify slim Desktop Fat JARs.")
    parser.add_argument("--inputs", default="gallery/build/desktop-fatjar-stage/inputs.json")
    parser.add_argument("--target", required=True, choices=sorted(TARGET_SPECS))
    parser.add_argument("--out", required=True, help="Output Fat JAR path")
    parser.add_argument("--verify", action="store_true", help="Verify Fat JAR after building")
    args = parser.parse_args(argv)

    out_jar = Path(args.out)
    build_fat_jar(Path(args.inputs), args.target, out_jar)
    if args.verify:
        verify_fat_jar(out_jar, args.target)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
