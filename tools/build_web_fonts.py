#!/usr/bin/env python3
"""Reproducible Opuix WebAssembly font asset builder (.woff2 + variable axes).

Generates compact WOFF2 WebAssembly fonts without touching Android or Desktop
bundled fonts:

In `opuix/src/wasmJsMain/resources/font/` (Tier-1 library bundle):
- Variable Latin UI Sans (`Inter`): `opuix_web_sans_var.woff2`, `opuix_web_sans_italic_var.woff2`
- Variable Latin Mono (`JetBrains Mono`): `opuix_web_mono_var.woff2`
- Merged static Editorial Serif (`Newsreader` + `Noto Serif SC` at UPM-aligned scale):
  `opuix_web_serif_430.woff2`, `opuix_web_serif_550.woff2`, Latin-only `opuix_web_serif_italic_430.woff2`
- Tier-1 Boot CJK UI Sans fallback (`Noto Sans SC` UI subset at wght=450):
  `opuix_web_cjk_sans_ui.woff2`

In `gallery/src/wasmJsMain/resources/font/` (Tier-2 gallery-only optional fallback):
- Tier-2 GB2312 Level-1 CJK Sans background fallback (`Noto Sans SC` at wght=450,
  3,755 standard modern Chinese chars + CJK punctuation + UI CJK):
  `opuix_web_cjk_sans_full.woff2`
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import tempfile
import urllib.error
import urllib.request
from pathlib import Path
from typing import Iterable

from fontTools.merge import Merger
from fontTools.subset import Options, Subsetter
from fontTools.ttLib import TTFont
from fontTools.ttLib.scaleUpem import scale_upem
from fontTools.varLib.instancer import instantiateVariableFont

REPO_ROOT = Path(__file__).resolve().parent.parent
CACHE_DIR = REPO_ROOT / "build" / "font-sources"
WASM_FONT_DIR = REPO_ROOT / "opuix" / "src" / "wasmJsMain" / "resources" / "font"
GALLERY_WASM_FONT_DIR = REPO_ROOT / "gallery" / "src" / "wasmJsMain" / "resources" / "font"
LICENSES_DIR = REPO_ROOT / "opuix" / "THIRD_PARTY_LICENSES"

DEFAULT_LOCAL_PROXY = "http://127.0.0.1:7897"

EXTRA_DOWNLOADS: dict[str, str] = {
    "NotoSansSC[wght].ttf": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/notosanssc/"
        "NotoSansSC%5Bwght%5D.ttf"
    ),
    "NotoSansSC-OFL.txt": (
        "https://raw.githubusercontent.com/google/fonts/main/ofl/notosanssc/OFL.txt"
    ),
}

CJK_CHAR_RE = re.compile(
    r"[\u2E80-\u2FFF\u3000-\u303F\u3400-\u4DBF\u4E00-\u9FFF\uF900-\uFAFF\uFE30-\uFE4F\uFF00-\uFFEF]"
)

CJK_PUNCTUATION = "，。！？、·「」（）—…：；“”"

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
        if env_proxy:
            candidates.append(env_proxy)
            candidates.append(None)
        else:
            candidates.append(None)
            candidates.append(DEFAULT_LOCAL_PROXY)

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
            headers={"User-Agent": "opuix-web-font-pipeline/2.0"},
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


def scan_kotlin_files() -> list[Path]:
    files: list[Path] = []
    for base in ("opuix", "gallery", "androidApp"):
        root = REPO_ROOT / base
        if root.exists():
            files.extend(sorted(root.rglob("*.kt")))
    return files


def collect_latin_codepoints(kt_files: Iterable[Path]) -> set[int]:
    cps: set[int] = set(range(0x0020, 0x0100))
    cps.update(range(0x2010, 0x2027))
    cps.update(range(0x2030, 0x203B))
    cps.add(0x20AC)
    cps.update(range(0x2190, 0x219A))
    cps.update({0x2212, 0x25CF})
    for path in kt_files:
        text = path.read_text(encoding="utf-8", errors="ignore")
        for ch in text:
            cp = ord(ch)
            if 0x0100 <= cp <= 0x27FF and not CJK_CHAR_RE.match(ch):
                cps.add(cp)
    return cps


def collect_ui_cjk_codepoints(kt_files: Iterable[Path]) -> set[int]:
    chars: set[str] = set(CJK_PUNCTUATION) | set(CJK_COMMON_UI_POOL)
    for path in kt_files:
        text = path.read_text(encoding="utf-8", errors="ignore")
        chars.update(CJK_CHAR_RE.findall(text))
    return {ord(ch) for ch in chars}


def collect_gb2312_level1_codepoints(ui_cjk_cps: set[int]) -> set[int]:
    """Collect GB2312 Level-1 (0xB0..0xD7, 3,755 standard modern Chinese chars) + CJK punctuation."""
    cps = set(ui_cjk_cps)
    for b1 in range(0xB0, 0xD8):
        for b2 in range(0xA1, 0xFF):
            try:
                ch = bytes([b1, b2]).decode("gb2312")
            except UnicodeDecodeError:
                continue
            if len(ch) == 1:
                cps.add(ord(ch))
    cps.update(range(0x3000, 0x3040))
    cps.update(range(0xFF01, 0xFF5F))
    cps.update(range(0x2010, 0x2028))
    return cps


def subset_ttfont(
    src_path: Path,
    unicodes: Iterable[int],
    layout_features: list[str],
    drop_tables: list[str] | None = None,
    hinting: bool = False,
    desubroutinize: bool = True,
) -> TTFont:
    font = TTFont(str(src_path))
    opts = Options()
    opts.layout_features = layout_features
    opts.hinting = hinting
    opts.glyph_names = False
    opts.desubroutinize = desubroutinize
    if drop_tables:
        opts.drop_tables = list(opts.drop_tables) + list(drop_tables)
    subsetter = Subsetter(opts)
    subsetter.populate(unicodes=sorted(set(unicodes)))
    subsetter.subset(font)
    return font


def save_woff2(font: TTFont, dest: Path) -> None:
    font.flavor = "woff2"
    font.save(str(dest))


def build_variable_latin_fonts(latin_cps: set[int], out_dir: Path) -> None:
    print("Building variable WOFF2 Web Latin Sans (Inter) & Mono (JetBrains Mono) fonts...")
    specs = [
        (
            "opuix_web_sans_var.woff2",
            "InterVariable.ttf",
            ["kern", "liga", "calt", "tnum", "ccmp", "mark", "mkmk"],
        ),
        (
            "opuix_web_sans_italic_var.woff2",
            "InterVariable-Italic.ttf",
            ["kern", "liga", "calt", "tnum", "ccmp", "mark", "mkmk"],
        ),
        (
            "opuix_web_mono_var.woff2",
            "JetBrainsMono[wght].ttf",
            ["calt", "tnum", "zero"],
        ),
    ]
    for out_name, src_name, features in specs:
        sub = subset_ttfont(
            CACHE_DIR / src_name,
            unicodes=latin_cps,
            layout_features=features,
            drop_tables=["DSIG"],
            hinting=False,
            desubroutinize=True,
        )
        assert "fvar" in sub and "gvar" in sub, f"{out_name} missing variable tables"
        dest = out_dir / out_name
        save_woff2(sub, dest)
        verify = TTFont(str(dest))
        assert verify.flavor == "woff2" and "fvar" in verify
        axes = ", ".join(f"{a.axisTag}={a.minValue:g}..{a.maxValue:g}" for a in verify["fvar"].axes)
        print(
            f"  [ok] {out_name}: {dest.stat().st_size:,} B "
            f"(glyphs={len(verify.getGlyphOrder())}, fvar: {axes})"
        )


def build_merged_editorial_serif_fonts(
    latin_cps: set[int],
    ui_cjk_cps: set[int],
    out_dir: Path,
    tmp_dir: Path,
) -> None:
    print("Building UPM-aligned merged WOFF2 Editorial Serif (Newsreader + Noto Serif SC)...")
    serif_specs = [
        ("opuix_web_serif_430.woff2", "Newsreader[opsz,wght].ttf", {"wght": 430, "opsz": 20}, 455),
        ("opuix_web_serif_550.woff2", "Newsreader[opsz,wght].ttf", {"wght": 550, "opsz": 28}, 565),
    ]

    probe_nr = subset_ttfont(
        CACHE_DIR / "Newsreader[opsz,wght].ttf",
        unicodes=latin_cps,
        layout_features=["kern", "liga", "calt", "tnum"],
        drop_tables=["BASE", "vhea", "vmtx", "DSIG", "GDEF"],
        hinting=False,
    )
    latin_cmap_union = set(probe_nr.getBestCmap().keys())
    cjk_non_overlapping = sorted(ui_cjk_cps - latin_cmap_union)

    cjk_var_subset_path = tmp_dir / "noto_serif_sc_ui_var.ttf"
    cjk_var_subset = subset_ttfont(
        CACHE_DIR / "NotoSerifSC[wght].ttf",
        unicodes=cjk_non_overlapping,
        layout_features=[],
        drop_tables=["BASE", "vhea", "vmtx", "DSIG", "GDEF", "GPOS", "GSUB"],
        hinting=False,
        desubroutinize=True,
    )
    cjk_var_subset.save(str(cjk_var_subset_path))

    for out_name, nr_src, nr_axes, cjk_wght in serif_specs:
        nr_sub = subset_ttfont(
            CACHE_DIR / nr_src,
            unicodes=latin_cps,
            layout_features=["kern", "liga", "calt", "tnum"],
            drop_tables=["BASE", "vhea", "vmtx", "DSIG", "GDEF"],
            hinting=False,
        )
        nr_inst = instantiateVariableFont(nr_sub, nr_axes, inplace=False)
        target_upm = nr_inst["head"].unitsPerEm

        nr_tmp = tmp_dir / f"nr_{out_name}.ttf"
        nr_inst.save(str(nr_tmp))

        cjk_tt = TTFont(str(cjk_var_subset_path))
        cjk_inst = instantiateVariableFont(cjk_tt, {"wght": cjk_wght}, inplace=False)
        scale_upem(cjk_inst, target_upm)
        cjk_tmp = tmp_dir / f"cjk_{out_name}.ttf"
        cjk_inst.save(str(cjk_tmp))

        merged = Merger().merge([str(nr_tmp), str(cjk_tmp)])
        dest = out_dir / out_name
        save_woff2(merged, dest)

        verify = TTFont(str(dest))
        cmap = verify.getBestCmap()
        assert verify.flavor == "woff2"
        assert 0x41 in cmap, f"{out_name} missing 'A'"
        assert 0x665A in cmap, f"{out_name} missing CJK '晚' (U+665A)"
        print(
            f"  [ok] {out_name}: {dest.stat().st_size:,} B "
            f"(UPM={verify['head'].unitsPerEm}, cmap={len(cmap)})"
        )

    nr_it_sub = subset_ttfont(
        CACHE_DIR / "Newsreader-Italic[opsz,wght].ttf",
        unicodes=latin_cps,
        layout_features=["kern", "liga", "calt", "tnum"],
        drop_tables=["BASE", "vhea", "vmtx", "DSIG", "GDEF"],
        hinting=False,
    )
    nr_it_inst = instantiateVariableFont(nr_it_sub, {"wght": 430, "opsz": 18}, inplace=False)
    it_dest = out_dir / "opuix_web_serif_italic_430.woff2"
    save_woff2(nr_it_inst, it_dest)
    it_verify = TTFont(str(it_dest))
    assert it_verify.flavor == "woff2"
    assert 0x41 in it_verify.getBestCmap(), "opuix_web_serif_italic_430.woff2 missing 'A'"
    print(
        f"  [ok] {it_dest.name}: {it_dest.stat().st_size:,} B "
        f"(UPM={it_verify['head'].unitsPerEm}, cmap={len(it_verify.getBestCmap())}, latin-only)"
    )


def build_cjk_sans_fallbacks(
    ui_cjk_cps: set[int],
    tier1_out_dir: Path,
    tier2_out_dir: Path,
) -> None:
    print("Building WOFF2 CJK UI Sans fallbacks (Tier-1 UI in :opuix + Tier-2 GB2312 L1 in :gallery)...")
    src = CACHE_DIR / "NotoSansSC[wght].ttf"

    # Tier 1: compact UI subset loaded before Frame 1 (shipped with :opuix)
    ui_sub = subset_ttfont(
        src,
        unicodes=ui_cjk_cps,
        layout_features=[],
        drop_tables=["BASE", "vhea", "vmtx", "DSIG", "GDEF", "GPOS", "GSUB"],
        hinting=False,
        desubroutinize=True,
    )
    ui_inst = instantiateVariableFont(ui_sub, {"wght": 450}, inplace=False)
    ui_dest = tier1_out_dir / "opuix_web_cjk_sans_ui.woff2"
    save_woff2(ui_inst, ui_dest)
    ui_cmap = TTFont(str(ui_dest)).getBestCmap()
    assert 0x665A in ui_cmap, "opuix_web_cjk_sans_ui.woff2 missing U+665A"
    print(f"  [ok] {ui_dest.relative_to(REPO_ROOT)}: {ui_dest.stat().st_size:,} B (cmap={len(ui_cmap)})")

    # Tier 2: GB2312 Level-1 (0xB0..0xD7, 3,755 standard modern Chinese chars + CJK punctuation)
    # Kept strictly in :gallery so :opuix Maven/klib artifacts stay lean.
    tier2_out_dir.mkdir(parents=True, exist_ok=True)
    for stale in list(tier2_out_dir.glob("*.ttf")) + list(tier2_out_dir.glob("*.woff2")):
        stale.unlink()

    full_cps = collect_gb2312_level1_codepoints(ui_cjk_cps)
    full_sub = subset_ttfont(
        src,
        unicodes=full_cps,
        layout_features=[],
        drop_tables=["BASE", "vhea", "vmtx", "DSIG", "GDEF", "GPOS", "GSUB"],
        hinting=False,
        desubroutinize=True,
    )
    full_inst = instantiateVariableFont(full_sub, {"wght": 450}, inplace=False)
    full_dest = tier2_out_dir / "opuix_web_cjk_sans_full.woff2"
    save_woff2(full_inst, full_dest)
    full_cmap = TTFont(str(full_dest)).getBestCmap()
    assert len(full_cmap) >= 3800, f"Expected >=3800 GB2312 L1+UI CJK glyphs, got {len(full_cmap)}"
    print(f"  [ok] {full_dest.relative_to(REPO_ROOT)}: {full_dest.stat().st_size:,} B (cmap={len(full_cmap)})")


def main() -> None:
    parser = argparse.ArgumentParser(description="Build Opuix WebAssembly WOFF2 font bundle.")
    parser.add_argument("--proxy", default=None, help="Optional HTTP/HTTPS proxy URL")
    args = parser.parse_args()

    print("Ensuring upstream font sources...")
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    for filename, url in EXTRA_DOWNLOADS.items():
        download_file(url, CACHE_DIR / filename, args.proxy)

    LICENSES_DIR.mkdir(parents=True, exist_ok=True)
    shutil.copy2(CACHE_DIR / "NotoSansSC-OFL.txt", LICENSES_DIR / "NotoSansSC-OFL.txt")
    print(f"  [license] Installed {LICENSES_DIR / 'NotoSansSC-OFL.txt'}")

    kt_files = scan_kotlin_files()
    latin_cps = collect_latin_codepoints(kt_files)
    ui_cjk_cps = collect_ui_cjk_codepoints(kt_files)
    print(f"Scanned {len(kt_files)} Kotlin files: {len(latin_cps)} Latin/symbol cps, {len(ui_cjk_cps)} UI CJK cps")

    WASM_FONT_DIR.mkdir(parents=True, exist_ok=True)
    for stale in list(WASM_FONT_DIR.glob("*.ttf")) + list(WASM_FONT_DIR.glob("*.woff2")):
        stale.unlink()

    with tempfile.TemporaryDirectory() as td:
        tmp_dir = Path(td)
        build_variable_latin_fonts(latin_cps, WASM_FONT_DIR)
        build_merged_editorial_serif_fonts(latin_cps, ui_cjk_cps, WASM_FONT_DIR, tmp_dir)
        build_cjk_sans_fallbacks(ui_cjk_cps, WASM_FONT_DIR, GALLERY_WASM_FONT_DIR)

    tier1_files = sorted(WASM_FONT_DIR.glob("*.woff2"))
    total_tier1 = sum(p.stat().st_size for p in tier1_files)
    full_size = (GALLERY_WASM_FONT_DIR / "opuix_web_cjk_sans_full.woff2").stat().st_size
    print(
        f"\nWeb WOFF2 font bundle ready:\n"
        f"  Tier-1 (:opuix, {len(tier1_files)} files): {total_tier1 / 1024:.1f} KB raw ({total_tier1:,} B)\n"
        f"  Tier-2 (:gallery GB2312 L1, 1 file): {full_size / 1024:.1f} KB raw ({full_size:,} B)"
    )


if __name__ == "__main__":
    main()
