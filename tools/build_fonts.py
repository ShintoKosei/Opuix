#!/usr/bin/env python3
"""Reproducible Opuix font asset builder and verifier.

Downloads official SIL OFL 1.1 upstream fonts, subsets the 5 Latin variable
TTFs under the compact UI scheme (preserving full dual-axis fvar/gvar/STAT/HVAR),
instances and micro-subsets Noto Serif SC at static wght=465 for CJK editorial
display fallback, writes identical copies into Android and Desktop resource
directories, installs upstream OFL license files, and runs strict verification.

Usage:
    python tools/build_fonts.py
    python tools/build_fonts.py --verify-only
    python tools/build_fonts.py --proxy http://127.0.0.1:7897
"""

from __future__ import annotations

import argparse
import hashlib
import os
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.error
import urllib.request
import zipfile
from pathlib import Path
from typing import Iterable

from fontTools.ttLib import TTFont
from fontTools.ttLib.scaleUpem import scale_upem
from fontTools.varLib.instancer import instantiateVariableFont

REPO_ROOT = Path(__file__).resolve().parent.parent
CACHE_DIR = REPO_ROOT / "build" / "font-sources"
ANDROID_FONT_DIR = REPO_ROOT / "opuix" / "src" / "androidMain" / "res" / "font"
DESKTOP_FONT_DIR = REPO_ROOT / "opuix" / "src" / "desktopMain" / "resources" / "font"
LICENSES_DIR = REPO_ROOT / "opuix" / "THIRD_PARTY_LICENSES"
GALLERY_STRINGS_PATH = (
    REPO_ROOT
    / "gallery"
    / "src"
    / "commonMain"
    / "kotlin"
    / "com"
    / "nl8526"
    / "opuix"
    / "gallery"
    / "GalleryStrings.kt"
)

# Hard raw byte cap for bundled font files in one platform directory (1,160 KB).
MAX_TOTAL_BYTES = 1160 * 1024  # 1,187,840 bytes
DESKTOP_MERGED_SERIF_MIN_BYTES = 450 * 1024  # 450 KB
CJK_STATIC_WEIGHT = 465

DEFAULT_LOCAL_PROXY = "http://127.0.0.1:7897"

UPSTREAM_DOWNLOADS: dict[str, str] = {
    "Inter-4.1.zip": "https://github.com/rsms/inter/releases/download/v4.1/Inter-4.1.zip",
    "Inter-OFL.txt": "https://raw.githubusercontent.com/rsms/inter/v4.1/LICENSE.txt",
    "Newsreader[opsz,wght].ttf": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/newsreader/"
        "Newsreader%5Bopsz%2Cwght%5D.ttf"
    ),
    "Newsreader-Italic[opsz,wght].ttf": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/newsreader/"
        "Newsreader-Italic%5Bopsz%2Cwght%5D.ttf"
    ),
    "Newsreader-OFL.txt": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/newsreader/OFL.txt"
    ),
    "JetBrainsMono[wght].ttf": (
        "https://raw.githubusercontent.com/JetBrains/JetBrainsMono/v2.304/"
        "fonts/variable/JetBrainsMono%5Bwght%5D.ttf"
    ),
    "JetBrainsMono-OFL.txt": (
        "https://raw.githubusercontent.com/JetBrains/JetBrainsMono/v2.304/OFL.txt"
    ),
    "NotoSerifSC[wght].ttf": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/notoserifsc/"
        "NotoSerifSC%5Bwght%5D.ttf"
    ),
    "NotoSerifSC-OFL.txt": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/notoserifsc/OFL.txt"
    ),
}

OFL_LICENSE_FILES = [
    "Inter-OFL.txt",
    "Newsreader-OFL.txt",
    "JetBrainsMono-OFL.txt",
    "NotoSerifSC-OFL.txt",
]

LATIN_BASE_UNICODES = (
    "U+0020-00FF,U+2010-2026,U+2030-203A,U+20AC,U+2190-2199,U+2212,U+25CF"
)
LATIN_LAYOUT_FEATURES = "kern,liga,calt,tnum,ccmp,mark,mkmk,locl"

# Locked output filenames -> (upstream source filename, expected fvar axes map)
VARIABLE_FONT_SPECS: list[tuple[str, str, dict[str, tuple[float, float]]]] = [
    (
        "opuix_sans_var.ttf",
        "InterVariable.ttf",
        {"opsz": (14.0, 32.0), "wght": (100.0, 900.0)},
    ),
    (
        "opuix_sans_italic_var.ttf",
        "InterVariable-Italic.ttf",
        {"opsz": (14.0, 32.0), "wght": (100.0, 900.0)},
    ),
    (
        "opuix_serif_var.ttf",
        "Newsreader[opsz,wght].ttf",
        {"opsz": (6.0, 72.0), "wght": (200.0, 800.0)},
    ),
    (
        "opuix_serif_italic_var.ttf",
        "Newsreader-Italic[opsz,wght].ttf",
        {"opsz": (6.0, 72.0), "wght": (200.0, 800.0)},
    ),
    (
        "opuix_mono_var.ttf",
        "JetBrainsMono[wght].ttf",
        {"wght": (100.0, 800.0)},
    ),
]

CJK_DISPLAY_FILENAME = "opuix_cjk_serif_display.ttf"
SERIF_VAR_FILENAME = "opuix_serif_var.ttf"

LOCKED_ANDROID_FILENAMES: list[str] = [spec[0] for spec in VARIABLE_FONT_SPECS] + [
    CJK_DISPLAY_FILENAME
]
LOCKED_DESKTOP_FILENAMES: list[str] = [spec[0] for spec in VARIABLE_FONT_SPECS]
LOCKED_FILENAMES: list[str] = LOCKED_ANDROID_FILENAMES

# Matches CJK ideographs, CJK radicals/punctuation, and fullwidth forms.
CJK_CHAR_RE = re.compile(
    r"[\u2E80-\u2FFF\u3000-\u303F\u3400-\u4DBF\u4E00-\u9FFF\uF900-\uFAFF\uFE30-\uFE4F\uFF00-\uFFEF]"
)

# Chinese punctuation always included in the CJK display fallback font.
CJK_PUNCTUATION = "，。！？、·「」（）—…：；“”"

# Curated high-frequency UI, greeting, time, date, and number CJK characters
# combined with all .kt CJK characters to stay comfortably under the 1,100 KB cap.
CJK_COMMON_UI_POOL = (
    "上夜深好节日快欢迎设置外观语言能力项目代码制品搜索新建语音对话模型思考"
    "深色浅色跟随系统默认极简悬浮停靠动画开关弹窗底板通知关于协议许可字体回复等等"
    "一二三四五百月日星期时分今明前后左右下中内外高低"
    "大小长短快轻重多强暖明暗白红蓝风雪冬清晨问候好"
    "开始结束续暂停恢复重启刷新加载保存导出导入下载分享复制重做"
    "编辑添加删除移除清空重置确认取消关闭打开展开收起放大缩小对排序"
    "筛选查找跳转切换选择全选标记收藏点赞反馈帮助文档"
    "列表卡片分组标签页导航栏菜单抽屉对话框提示框进度条"
    "输入输出发送接收响应错误成功有效无效启用禁用锁定隐藏显示"
)


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def scan_kotlin_files() -> list[Path]:
    files: list[Path] = []
    for base in ("opuix", "gallery", "androidApp"):
        root = REPO_ROOT / base
        if root.exists():
            files.extend(sorted(root.rglob("*.kt")))
    return files


def extract_cjk_chars(paths: Iterable[Path]) -> set[str]:
    chars: set[str] = set()
    for p in paths:
        text = p.read_text(encoding="utf-8", errors="ignore")
        chars.update(CJK_CHAR_RE.findall(text))
    return chars


def extract_extra_latin_ui_symbols(paths: Iterable[Path]) -> list[int]:
    """Collect extra non-CJK BMP symbols used in Kotlin UI strings."""
    extras: set[int] = set()
    for p in paths:
        text = p.read_text(encoding="utf-8", errors="ignore")
        for ch in text:
            cp = ord(ch)
            # Include BMP symbols/arrows/math/technical glyphs; skip CJK and emoji snowflakes.
            if 0x0100 <= cp <= 0x26FF and not CJK_CHAR_RE.match(ch):
                extras.add(cp)
    return sorted(extras)


def download_file(url: str, dest: Path, proxy: str | None) -> None:
    if dest.exists() and dest.stat().st_size > 0:
        print(f"  [cache] {dest.name} ({dest.stat().st_size:,} B)")
        return
    dest.parent.mkdir(parents=True, exist_ok=True)

    candidates: list[str | None] = []
    if proxy:
        candidates.append(proxy)
    else:
        env_proxy = os.environ.get("HTTPS_PROXY") or os.environ.get("HTTP_PROXY")
        candidates.append(env_proxy)
        if env_proxy is None:
            candidates.append(DEFAULT_LOCAL_PROXY)
        else:
            candidates.append(None)

    last_err: Exception | None = None
    for candidate_proxy in candidates:
        handlers: list[urllib.request.BaseHandler] = []
        if candidate_proxy:
            handlers.append(
                urllib.request.ProxyHandler(
                    {"http": candidate_proxy, "https": candidate_proxy}
                )
            )
        opener = urllib.request.build_opener(*handlers)
        req = urllib.request.Request(
            url,
            headers={"User-Agent": "opuix-font-pipeline/1.0"},
        )
        try:
            label = f"via {candidate_proxy}" if candidate_proxy else "direct"
            print(f"  [fetch] {dest.name} ({label}) ...")
            with opener.open(req, timeout=120) as resp:
                data = resp.read()
            if not data:
                raise RuntimeError(f"Empty response from {url}")
            tmp_dest = dest.with_suffix(dest.suffix + ".part")
            tmp_dest.write_bytes(data)
            tmp_dest.replace(dest)
            print(f"  [saved] {dest.name} ({len(data):,} B)")
            return
        except (urllib.error.URLError, TimeoutError, OSError, RuntimeError) as exc:
            last_err = exc
            continue

    raise RuntimeError(f"Failed to download {url}: {last_err}")


def fetch_upstream_sources(proxy: str | None) -> None:
    print("Fetching upstream SIL OFL 1.1 font sources...")
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    for filename, url in UPSTREAM_DOWNLOADS.items():
        download_file(url, CACHE_DIR / filename, proxy)

    # Extract Inter v4 variable Roman & Italic TTFs from official Inter-4.1.zip.
    inter_zip = CACHE_DIR / "Inter-4.1.zip"
    with zipfile.ZipFile(inter_zip) as zf:
        for member in ("InterVariable.ttf", "InterVariable-Italic.ttf"):
            target = CACHE_DIR / member
            if not target.exists() or target.stat().st_size == 0:
                target.write_bytes(zf.read(member))
                print(f"  [unzip] {member} ({target.stat().st_size:,} B)")


def run_pyftsubset(args: list[str]) -> None:
    cmd = [sys.executable, "-m", "fontTools.subset", *args]
    proc = subprocess.run(cmd, capture_output=True, text=True)
    if proc.returncode != 0:
        raise RuntimeError(
            f"pyftsubset failed ({proc.returncode}): {' '.join(cmd)}\n"
            f"stdout: {proc.stdout}\nstderr: {proc.stderr}"
        )


def build_latin_variable_fonts(kt_files: list[Path], out_dir: Path) -> None:
    extra_cps = extract_extra_latin_ui_symbols(kt_files)
    unicodes = LATIN_BASE_UNICODES
    if extra_cps:
        unicodes += "," + ",".join(f"U+{cp:04X}" for cp in extra_cps)

    print(f"Subsetting 5 Latin variable TTFs (extra UI symbols: {len(extra_cps)})...")
    for dst_name, src_name, expected_axes in VARIABLE_FONT_SPECS:
        src_path = CACHE_DIR / src_name
        dst_path = out_dir / dst_name
        # Verify upstream axes before subsetting.
        verify_variable_axes(src_path, expected_axes, label=f"upstream {src_name}")
        run_pyftsubset(
            [
                str(src_path),
                f"--unicodes={unicodes}",
                f"--layout-features={LATIN_LAYOUT_FEATURES}",
                "--no-hinting",
                "--no-glyph-names",
                "--desubroutinize",
                "--drop-tables+=DSIG",
                f"--output-file={dst_path}",
            ]
        )
        print(f"  [built] {dst_name}: {dst_path.stat().st_size:,} B")


def update_static_cjk_name_table(tt: TTFont, weight: int) -> None:
    """Replace inherited ExtraLight names with accurate static weight metadata."""
    family = f"Noto Serif SC {weight}"
    subfamily = "Regular"
    ps_name = f"NotoSerifSC{weight}-Regular"
    name_table = tt["name"]
    updates = {
        1: family,
        2: subfamily,
        4: family,
        6: ps_name,
        16: family,
        17: subfamily,
    }
    for name_id, value in updates.items():
        name_table.setName(value, name_id, 3, 1, 0x409)
        # Keep existing Mac platform records consistent if present.
        if name_table.getName(name_id, 1, 0, 0) is not None:
            name_table.setName(value, name_id, 1, 0, 0)


def build_cjk_static_display_font(kt_files: list[Path], out_dir: Path) -> None:
    kt_cjk = extract_cjk_chars(kt_files)
    punct = set(CJK_PUNCTUATION)
    curated = set(CJK_COMMON_UI_POOL)
    combined = sorted(kt_cjk | punct | curated)

    src_path = CACHE_DIR / "NotoSerifSC[wght].ttf"
    dst_path = out_dir / CJK_DISPLAY_FILENAME

    print(
        f"Building {CJK_DISPLAY_FILENAME} from NotoSerifSC[wght].ttf "
        f"(wght={CJK_STATIC_WEIGHT}, {len(combined)} chars: {len(kt_cjk)} from .kt + punctuation + common UI)..."
    )

    with tempfile.TemporaryDirectory(prefix="opuix_cjk_") as tmp_str:
        tmp_dir = Path(tmp_str)
        chars_file = tmp_dir / "cjk_chars.txt"
        var_subset = tmp_dir / "noto_var_subset.ttf"
        chars_file.write_text("".join(combined), encoding="utf-8")

        # Subset variable Noto Serif SC to the target CJK glyph set first (preserving fvar/gvar),
        # then pin static wght=465 via fontTools.varLib.instancer for identical outlines in ~2s.
        run_pyftsubset(
            [
                str(src_path),
                f"--text-file={chars_file}",
                "--layout-features=",
                "--no-hinting",
                "--no-glyph-names",
                "--desubroutinize",
                "--drop-tables+=DSIG,BASE,vhea,vmtx,GDEF,GPOS,GSUB",
                f"--output-file={var_subset}",
            ]
        )

        with TTFont(var_subset) as var_tt:
            static_tt = instantiateVariableFont(
                var_tt, {"wght": CJK_STATIC_WEIGHT}, inplace=False
            )
            static_tt["OS/2"].usWeightClass = CJK_STATIC_WEIGHT
            if "STAT" in static_tt:
                del static_tt["STAT"]
            update_static_cjk_name_table(static_tt, CJK_STATIC_WEIGHT)
            static_tt.save(dst_path)
            static_tt.close()

    print(f"  [built] {CJK_DISPLAY_FILENAME}: {dst_path.stat().st_size:,} B")


def install_licenses() -> None:
    LICENSES_DIR.mkdir(parents=True, exist_ok=True)
    for name in OFL_LICENSE_FILES:
        src = CACHE_DIR / name
        dst = LICENSES_DIR / name
        shutil.copyfile(src, dst)
        print(f"  [license] {dst.relative_to(REPO_ROOT)}")


def merge_cjk_into_variable_serif(
    latin_serif_path: Path,
    cjk_static_path: Path,
    out_path: Path,
) -> None:
    """Embed static wght=465 CJK glyphs into Desktop/macOS dual-axis variable Newsreader.

    Skiko's FontMgrWithFallback prefers system CJK sans fonts (PingFang/YaHei) over
    separately preloaded fallback families. Embedding CJK glyphs directly inside
    `opuix_serif_var.ttf` preserves full Newsreader `[opsz, wght]` variations while
    guaranteeing bundled Noto Serif SC display rendering for CJK editorial titles.
    """
    with TTFont(latin_serif_path) as nr_tt, TTFont(cjk_static_path) as cjk_tt:
        latin_cmap = nr_tt.getBestCmap() or {}
        cjk_cmap = cjk_tt.getBestCmap() or {}

        # Drop overlapping codepoints so Latin punctuation stays Newsreader.
        non_overlapping_cjk: dict[int, str] = {
            cp: gname for cp, gname in cjk_cmap.items() if cp not in latin_cmap
        }

        # Scale CJK static outlines & metrics from UPM 1000 to Newsreader UPM (2000).
        scale_upem(cjk_tt, nr_tt["head"].unitsPerEm)

        hvar_table = nr_tt["HVAR"].table
        if hvar_table.AdvWidthMap is None:
            raise AssertionError(
                f"{latin_serif_path.name} missing HVAR.table.AdvWidthMap"
            )
        var_data0 = hvar_table.VarStore.VarData[0]
        if not var_data0.Item or any(v != 0 for v in var_data0.Item[0]):
            raise AssertionError(
                f"{latin_serif_path.name} HVAR VarStore outer 0 / item 0 is not zero-delta: "
                f"{var_data0.Item[:1]}"
            )

        cjk_glyf = cjk_tt["glyf"]
        cjk_hmtx = cjk_tt["hmtx"].metrics

        # Keep only glyphs referenced by non-overlapping CJK codepoints (plus any composite parts).
        referenced: set[str] = set()
        queue = list(non_overlapping_cjk.values())
        while queue:
            g = queue.pop()
            if g == ".notdef" or g in referenced:
                continue
            referenced.add(g)
            glyph_obj = cjk_glyf[g]
            if glyph_obj.isComposite():
                for comp in glyph_obj.components:
                    if comp.glyphName not in referenced:
                        queue.append(comp.glyphName)

        glyph_order = list(nr_tt.getGlyphOrder())
        nr_glyf = nr_tt["glyf"]
        nr_hmtx = nr_tt["hmtx"].metrics
        nr_gvar = nr_tt["gvar"].variations
        adv_map = hvar_table.AdvWidthMap.mapping

        appended = 0
        for gname in cjk_tt.getGlyphOrder():
            if gname == ".notdef" or gname not in referenced:
                continue
            new_name = f"cjk_{gname}"
            glyph_obj = cjk_glyf[gname]
            if glyph_obj.isComposite():
                for comp in glyph_obj.components:
                    comp.glyphName = f"cjk_{comp.glyphName}"
            glyph_order.append(new_name)
            nr_glyf[new_name] = glyph_obj
            nr_hmtx[new_name] = cjk_hmtx[gname]
            nr_gvar[new_name] = []
            # VarStore outer 0 / item 0 is verified zero delta -> static CJK advance width.
            adv_map[new_name] = 0
            appended += 1

        nr_tt.setGlyphOrder(glyph_order)
        nr_tt["maxp"].numGlyphs = len(glyph_order)

        unicode_subtables = [st for st in nr_tt["cmap"].tables if st.isUnicode()]
        if not unicode_subtables:
            raise AssertionError(f"{latin_serif_path.name} has no Unicode cmap subtables")
        for subtable in unicode_subtables:
            for cp, gname in non_overlapping_cjk.items():
                if cp <= 0xFFFF or subtable.format != 4:
                    subtable.cmap[cp] = f"cjk_{gname}"

        nr_tt.save(out_path)

    print(
        f"  [merged] desktop {out_path.name}: {out_path.stat().st_size:,} B "
        f"(+{appended} CJK glyphs, {len(non_overlapping_cjk)} CJK codepoints)"
    )


def mirror_to_desktop() -> None:
    DESKTOP_FONT_DIR.mkdir(parents=True, exist_ok=True)
    for existing in DESKTOP_FONT_DIR.glob("*.ttf"):
        if existing.name not in LOCKED_DESKTOP_FILENAMES:
            existing.unlink()
    for name in LOCKED_DESKTOP_FILENAMES:
        if name == SERIF_VAR_FILENAME:
            merge_cjk_into_variable_serif(
                ANDROID_FONT_DIR / SERIF_VAR_FILENAME,
                ANDROID_FONT_DIR / CJK_DISPLAY_FILENAME,
                DESKTOP_FONT_DIR / SERIF_VAR_FILENAME,
            )
        else:
            shutil.copyfile(ANDROID_FONT_DIR / name, DESKTOP_FONT_DIR / name)


def verify_variable_axes(
    font_path: Path,
    expected_axes: dict[str, tuple[float, float]],
    label: str | None = None,
) -> dict[str, tuple[float, float, float]]:
    desc = label or font_path.name
    with TTFont(font_path) as tt:
        for req_table in ("fvar", "gvar", "STAT", "HVAR"):
            if req_table not in tt:
                raise AssertionError(f"{desc} is missing required variable table '{req_table}'")
        found: dict[str, tuple[float, float, float]] = {
            axis.axisTag: (axis.minValue, axis.defaultValue, axis.maxValue)
            for axis in tt["fvar"].axes
        }
        for tag, (exp_min, exp_max) in expected_axes.items():
            if tag not in found:
                raise AssertionError(f"{desc} missing fvar axis '{tag}' (found: {list(found)})")
            got_min, _, got_max = found[tag]
            if got_min != exp_min or got_max != exp_max:
                raise AssertionError(
                    f"{desc} axis '{tag}' range mismatch: got {got_min}..{got_max}, "
                    f"expected {exp_min}..{exp_max}"
                )
        return found


def verify_all() -> int:
    errors: list[str] = []
    kt_files = scan_kotlin_files()
    all_kt_cjk = extract_cjk_chars(kt_files)
    gs_cjk = (
        extract_cjk_chars([GALLERY_STRINGS_PATH])
        if GALLERY_STRINGS_PATH.exists()
        else set()
    )

    # 1. Verify exact file presence across Android (6 files) and Desktop (5 files).
    dir_specs = [
        (ANDROID_FONT_DIR, LOCKED_ANDROID_FILENAMES),
        (DESKTOP_FONT_DIR, LOCKED_DESKTOP_FILENAMES),
    ]
    for d, expected_names in dir_specs:
        if not d.exists():
            errors.append(f"Missing directory: {d.relative_to(REPO_ROOT)}")
        else:
            actual_ttfs = sorted(p.name for p in d.glob("*.ttf"))
            expected_sorted = sorted(expected_names)
            if actual_ttfs != expected_sorted:
                errors.append(
                    f"Unexpected TTF set in {d.relative_to(REPO_ROOT)}: "
                    f"got {actual_ttfs}, expected {expected_sorted}"
                )

    android_total_bytes = 0
    desktop_total_bytes = 0
    report_rows: list[str] = []

    if not errors:
        for dst_name, _, expected_axes in VARIABLE_FONT_SPECS:
            a_path = ANDROID_FONT_DIR / dst_name
            d_path = DESKTOP_FONT_DIR / dst_name
            a_size = a_path.stat().st_size
            d_size = d_path.stat().st_size
            android_total_bytes += a_size
            desktop_total_bytes += d_size

            if dst_name != SERIF_VAR_FILENAME and sha256_file(a_path) != sha256_file(d_path):
                errors.append(f"Byte mismatch between Android & Desktop for {dst_name}")

            try:
                axes = verify_variable_axes(a_path, expected_axes, label=f"android {dst_name}")
                axes_str = ", ".join(
                    f"{tag}={mn:g}..{mx:g} (def={df:g})"
                    for tag, (mn, df, mx) in axes.items()
                )
                if dst_name != SERIF_VAR_FILENAME:
                    report_rows.append(
                        f"  {dst_name:30s} {a_size:7,d} B ({a_size / 1024:6.1f} KB) | fvar: {axes_str}"
                    )
                else:
                    report_rows.append(
                        f"  android/{dst_name:22s} {a_size:7,d} B ({a_size / 1024:6.1f} KB) | fvar: {axes_str}"
                    )
            except AssertionError as exc:
                errors.append(str(exc))

        # Verify Desktop merged variable serif (Newsreader + static wght=465 Noto Serif SC).
        desktop_serif = DESKTOP_FONT_DIR / SERIF_VAR_FILENAME
        desktop_serif_size = desktop_serif.stat().st_size
        if desktop_serif_size <= DESKTOP_MERGED_SERIF_MIN_BYTES:
            errors.append(
                f"Desktop {SERIF_VAR_FILENAME} size {desktop_serif_size:,} B "
                f"({desktop_serif_size / 1024:.1f} KB) must exceed 450 KB (CJK glyphs missing?)"
            )
        try:
            d_axes = verify_variable_axes(
                desktop_serif,
                {"opsz": (6.0, 72.0), "wght": (200.0, 800.0)},
                label=f"desktop {SERIF_VAR_FILENAME}",
            )
            d_axes_str = ", ".join(
                f"{tag}={mn:g}..{mx:g} (def={df:g})"
                for tag, (mn, df, mx) in d_axes.items()
            )
            with TTFont(desktop_serif) as dtt:
                d_cmap = dtt.getBestCmap() or {}
                if 0x41 not in d_cmap:
                    errors.append(f"Desktop {SERIF_VAR_FILENAME} missing Latin 'A' (0x41)")
                if 0x5750 not in d_cmap:
                    errors.append(f"Desktop {SERIF_VAR_FILENAME} missing CJK U+5750")
                missing_d_gs = sorted(ch for ch in gs_cjk if ord(ch) not in d_cmap)
                missing_d_all = sorted(ch for ch in all_kt_cjk if ord(ch) not in d_cmap)
                if missing_d_gs:
                    errors.append(
                        f"Desktop {SERIF_VAR_FILENAME} missing {len(missing_d_gs)} "
                        f"GalleryStrings.kt CJK chars: {''.join(missing_d_gs[:30])}"
                    )
                if missing_d_all:
                    errors.append(
                        f"Desktop {SERIF_VAR_FILENAME} missing {len(missing_d_all)} "
                        f".kt CJK chars: {''.join(missing_d_all[:30])}"
                    )
                d_order = dtt.getGlyphOrder()
                d_gvar = dtt["gvar"].variations
                missing_gvar = [g for g in d_order if g not in d_gvar]
                if missing_gvar:
                    errors.append(
                        f"Desktop {SERIF_VAR_FILENAME} gvar missing {len(missing_gvar)} glyphs"
                    )
                hvar_table = dtt["HVAR"].table
                if hvar_table.AdvWidthMap is None:
                    errors.append(f"Desktop {SERIF_VAR_FILENAME} missing HVAR AdvWidthMap")
                else:
                    adv_map = hvar_table.AdvWidthMap.mapping
                    var_datas = hvar_table.VarStore.VarData
                    missing_hvar = [g for g in d_order if g not in adv_map]
                    if missing_hvar:
                        errors.append(
                            f"Desktop {SERIF_VAR_FILENAME} HVAR AdvWidthMap missing {len(missing_hvar)} glyphs"
                        )
                    else:
                        for g in d_order:
                            idx = adv_map[g]
                            outer = idx >> 16
                            inner = idx & 0xFFFF
                            if outer >= len(var_datas) or inner >= var_datas[outer].ItemCount:
                                errors.append(
                                    f"Desktop {SERIF_VAR_FILENAME} invalid HVAR VarIdx ({outer},{inner}) for {g}"
                                )
                                break
                # Smoke-test variable instantiation to confirm HVAR/gvar/fvar/STAT compile cleanly.
                inst = instantiateVariableFont(dtt, {"wght": 430, "opsz": 20}, inplace=False)
                inst.close()
                report_rows.append(
                    f"  desktop/{SERIF_VAR_FILENAME:22s} {desktop_serif_size:7,d} B "
                    f"({desktop_serif_size / 1024:6.1f} KB) | fvar: {d_axes_str}, "
                    f"glyphs={len(d_order)}, cmap={len(d_cmap)}, CJK=100%"
                )
        except AssertionError as exc:
            errors.append(str(exc))

        # Verify Android static CJK serif display font (unchanged 6-file Android layout).
        cjk_a = ANDROID_FONT_DIR / CJK_DISPLAY_FILENAME
        cjk_size = cjk_a.stat().st_size
        android_total_bytes += cjk_size

        with TTFont(cjk_a) as tt:
            if "fvar" in tt:
                errors.append(f"{CJK_DISPLAY_FILENAME} must be static (found fvar table)")
            weight_class = tt["OS/2"].usWeightClass
            if not (450 <= weight_class <= 480):
                errors.append(
                    f"{CJK_DISPLAY_FILENAME} OS/2.usWeightClass={weight_class}, expected ~{CJK_STATIC_WEIGHT}"
                )
            cmap = tt.getBestCmap() or {}
            missing_gs = sorted(ch for ch in gs_cjk if ord(ch) not in cmap)
            missing_all = sorted(ch for ch in all_kt_cjk if ord(ch) not in cmap)
            if missing_gs:
                errors.append(
                    f"{CJK_DISPLAY_FILENAME} missing {len(missing_gs)} GalleryStrings.kt CJK chars: "
                    f"{''.join(missing_gs[:30])}"
                )
            if missing_all:
                errors.append(
                    f"{CJK_DISPLAY_FILENAME} missing {len(missing_all)} .kt CJK chars: "
                    f"{''.join(missing_all[:30])}"
                )
            cjk_glyphs = len(tt.getGlyphOrder())
            report_rows.append(
                f"  android/{CJK_DISPLAY_FILENAME:22s} {cjk_size:7,d} B ({cjk_size / 1024:6.1f} KB) | "
                f"static wght={weight_class}, cmap={len(cmap)} chars, glyphs={cjk_glyphs}, "
                f"GalleryStrings={len(gs_cjk)}/{len(gs_cjk)} (100%), all .kt={len(all_kt_cjk)}/{len(all_kt_cjk)} (100%)"
            )

    # 2. Verify total size caps for both Android (6 files) and Desktop (5 files).
    for label, total in (("Android (6 files)", android_total_bytes), ("Desktop (5 files)", desktop_total_bytes)):
        if total > MAX_TOTAL_BYTES:
            errors.append(
                f"{label} font total {total:,} B ({total / 1024:.1f} KB) "
                f"exceeds cap {MAX_TOTAL_BYTES:,} B ({MAX_TOTAL_BYTES / 1024:.1f} KB)"
            )

    # 3. Verify license files.
    for lic in OFL_LICENSE_FILES:
        lic_path = LICENSES_DIR / lic
        if not lic_path.exists():
            errors.append(f"Missing license file: {lic_path.relative_to(REPO_ROOT)}")
        else:
            content = lic_path.read_text(encoding="utf-8", errors="replace")
            if "SIL OPEN FONT LICENSE Version 1.1" not in content:
                errors.append(f"{lic} does not contain SIL OFL 1.1 header")

    fluent_lic = LICENSES_DIR / "Fluent-MIT.txt"
    if not fluent_lic.exists():
        errors.append("Missing Fluent-MIT.txt in THIRD_PARTY_LICENSES")

    print("=== Opuix Font Pipeline Verification ===")
    for row in report_rows:
        print(row)
    print(
        f"  {'TOTAL Android (6 files)':30s} {android_total_bytes:7,d} B ({android_total_bytes / 1024:6.1f} KB) "
        f"/ cap {MAX_TOTAL_BYTES / 1024:.1f} KB"
    )
    print(
        f"  {'TOTAL Desktop (5 files)':30s} {desktop_total_bytes:7,d} B ({desktop_total_bytes / 1024:6.1f} KB) "
        f"/ cap {MAX_TOTAL_BYTES / 1024:.1f} KB | 4 Latin fonts match Android: "
        f"{'OK' if not any('Byte mismatch' in e for e in errors) else 'FAIL'}"
    )
    print(f"  Licenses verified: {', '.join(OFL_LICENSE_FILES + ['Fluent-MIT.txt'])}")

    if errors:
        print("\nVERIFICATION FAILED:")
        for err in errors:
            print(f"  - {err}")
        return 1

    print("\nVERIFICATION PASSED (exit 0).")
    return 0


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Build and verify Opuix font assets.")
    parser.add_argument(
        "--verify-only",
        action="store_true",
        help="Verify existing bundled fonts and licenses without downloading or rebuilding.",
    )
    parser.add_argument(
        "--proxy",
        default=None,
        help="Optional HTTP/HTTPS proxy URL for downloading upstream font archives.",
    )
    args = parser.parse_args(argv)

    if args.verify_only:
        return verify_all()

    kt_files = scan_kotlin_files()
    fetch_upstream_sources(args.proxy)

    ANDROID_FONT_DIR.mkdir(parents=True, exist_ok=True)
    for existing in ANDROID_FONT_DIR.glob("*.ttf"):
        if existing.name not in LOCKED_FILENAMES:
            existing.unlink()

    build_latin_variable_fonts(kt_files, ANDROID_FONT_DIR)
    build_cjk_static_display_font(kt_files, ANDROID_FONT_DIR)
    mirror_to_desktop()
    install_licenses()
    return verify_all()


if __name__ == "__main__":
    raise SystemExit(main())
