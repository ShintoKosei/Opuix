#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Install the patched class families into fresh copies of release JARs with javap ABI verification."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import os
import re
import sys
import subprocess

PREFIX = "org/jetbrains/kotlin/konan/target/"
FAMILIES = {"HostManager", "AppleConfigurablesImpl", "ClangArgs"}
CHECK_NAMES = sorted(FAMILIES | {"HostManager$Companion"})
FQ_TO_NAME = {(PREFIX + name).replace("/", "."): name for name in CHECK_NAMES}
CLASS_HDR_RE = re.compile(r"\b(?:class|interface|enum)\s+([^\s<{]+)")


def is_patched_family(name: str) -> bool:
    return name.startswith(PREFIX) and name.endswith(".class") and name[len(PREFIX) : -6].split("$")[0] in FAMILIES


def api_all(path: Path) -> dict[str, set[tuple[str, str]]]:
    fq_names = [(PREFIX + name).replace("/", ".") for name in CHECK_NAMES]
    output = subprocess.check_output(
        ["javap", "-classpath", str(path), "-protected", "-s", *fq_names],
        text=True,
    )
    per_class: dict[str, set[tuple[str, str]]] = {name: set() for name in CHECK_NAMES}
    seen: set[str] = set()
    cur: str | None = None
    lines = output.splitlines()
    for i, line in enumerate(lines):
        s = line.strip()
        if s.endswith("{"):
            m = CLASS_HDR_RE.search(s)
            if m and m.group(1) in FQ_TO_NAME:
                cur = FQ_TO_NAME[m.group(1)]
                seen.add(cur)
        elif cur is not None and s.startswith("descriptor:") and i > 0:
            per_class[cur].add((lines[i - 1].strip(), s))
    missing_classes = set(CHECK_NAMES) - seen
    if missing_classes:
        raise ValueError(f"javap output for {path.name} missing classes: {sorted(missing_classes)}")
    return per_class


def load_patched_classes(patched: Path) -> dict[str, bytes]:
    with ZipFile(patched) as source:
        classes = {n: source.read(n) for n in source.namelist() if is_patched_family(n)}
    expected_provider = PREFIX + "AppleConfigurablesImpl$XcodePartsProvider$Xtool.class"
    if expected_provider not in classes:
        raise ValueError(f"Missing expected patched class {expected_provider} in {patched}")
    return classes


def overlay_jar(
    path: Path,
    classes: dict[str, bytes],
    patched_api: dict[str, set[tuple[str, str]]],
) -> bool:
    temp = path.with_suffix(f".xtool.{os.getpid()}.tmp")
    with ZipFile(path) as original:
        names = original.namelist()
        if PREFIX + "HostManager.class" not in names:
            return False
        if PREFIX + "AppleConfigurablesImpl.class" not in names:
            raise ValueError(f"Missing AppleConfigurablesImpl.class in {path.name}")
        if any(n.startswith("META-INF/") and n.endswith((".RSA", ".SF", ".DSA")) for n in names):
            raise ValueError(f"Signed input requires a source build: {path.name}")
        orig_api = api_all(path)
        for name in CHECK_NAMES:
            missing = orig_api[name] - patched_api[name]
            if missing:
                raise ValueError(f"Upstream JVM ABI mismatch in {path.name} {name}: {missing}")
        try:
            with ZipFile(temp, "w", compression=ZIP_DEFLATED, compresslevel=1) as result:
                for info in original.infolist():
                    if not is_patched_family(info.filename):
                        result.writestr(info, original.read(info))
                for name, data in classes.items():
                    result.writestr(name, data)
        except Exception:
            if temp.exists():
                temp.unlink()
            raise
    os.replace(temp, path)
    return True


def main(argv: list[str] | None = None) -> None:
    args = sys.argv[1:] if argv is None else argv
    if len(args) < 2:
        sys.exit("Usage: overlay.py <patched-utils.jar> <kn-distribution-dir> [maven-jars...]")
    patched, distribution, *maven_jars = map(Path, args)
    classes = load_patched_classes(patched)
    patched_api = api_all(patched)

    for jar in maven_jars:
        if not overlay_jar(jar, classes, patched_api):
            raise ValueError(f"Unexpected Maven artifact: {jar.name}")
    changed = [p.name for p in distribution.glob("konan/lib/*.jar") if overlay_jar(p, classes, patched_api)]
    if not changed:
        raise ValueError("Native compiler distribution has no matching class families")
    print("Patched compiler artifacts", *changed, flush=True)


if __name__ == "__main__":
    main()
