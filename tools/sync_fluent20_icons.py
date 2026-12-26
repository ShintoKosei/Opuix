#!/usr/bin/env python3
"""Sync OpuixIcons.kt from Fluent UI System Icons 20px (MIT) + 20x20 custom icons.

Makes a single batched HTTP request to Iconify's Fluent 20px endpoint, normalizes
compact SVG path syntax with a command-aware BNF tokenizer (including packed arc
boolean flags), and emits unified 20x20-viewport / 24dp ImageVectors.
"""

from __future__ import annotations

import json
import math
import os
import re
import urllib.request
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
ICONS_OUT = (
    REPO_ROOT
    / "opuix"
    / "src"
    / "commonMain"
    / "kotlin"
    / "com"
    / "nl8526"
    / "opuix"
    / "icons"
    / "OpuixIcons.kt"
)
DEFAULT_PROXY = "http://127.0.0.1:7897"

# Exact Fluent 20px icon mapping (property_name, catalog_key, fluent_slug)
FLUENT_MAP: list[tuple[str, str, str]] = [
    # 1. Navigation & Actions
    ("Add", "add", "add-20-regular"),
    ("Close", "close", "dismiss-20-regular"),
    ("Search", "search", "search-20-regular"),
    ("CaretRight", "caret_right", "chevron-right-20-regular"),
    ("CaretDown", "caret_down", "chevron-down-20-regular"),
    ("CaretLeft", "caret_left", "chevron-left-20-regular"),
    ("CaretUp", "caret_up", "chevron-up-20-regular"),
    ("CaretUpDown", "caret_up_down", "chevron-up-down-20-regular"),
    ("Check", "check", "checkmark-20-regular"),
    ("CheckBold", "check_bold", "checkmark-20-filled"),
    ("ArrowBack", "arrow_back", "arrow-left-20-regular"),
    ("ArrowUp", "arrow_up", "arrow-up-20-regular"),
    ("ArrowDown", "arrow_down", "arrow-down-20-regular"),
    ("ArrowsLeftRight", "arrows_left_right", "arrow-swap-20-regular"),
    ("ArrowsOutSimple", "arrows_out_simple", "arrow-maximize-20-regular"),
    ("ArrowClockwise", "arrow_clockwise", "arrow-clockwise-20-regular"),
    ("Refresh", "refresh", "arrow-clockwise-20-regular"),
    ("RefreshCw", "refresh_cw", "arrow-sync-20-regular"),
    ("ExternalLink", "external_link", "open-20-regular"),
    ("Scroll", "scroll", "document-text-20-regular"),
    ("Menu", "menu", "navigation-20-regular"),
    ("FilterLines", "filter_lines", "filter-20-regular"),
    ("MoreVertical", "more_vertical", "more-vertical-20-regular"),
    ("MoreHorizontal", "more_horizontal", "more-horizontal-20-regular"),
    ("Sort", "sort", "arrow-sort-20-regular"),
    ("History", "history", "history-20-regular"),
    # 2. Chat, Composer & Creation
    ("Chat", "chat", "chat-20-regular"),
    ("ChatFilled", "chat_filled", "chat-20-filled"),
    ("Chats", "chats", "chat-multiple-20-regular"),
    ("ChatsFilled", "chats_filled", "chat-multiple-20-filled"),
    ("Create", "create", "edit-20-regular"),
    ("ComposeEdit", "compose_edit", "compose-20-regular"),
    ("ComposeEditFilled", "compose_edit_filled", "compose-20-filled"),
    ("Voice", "voice", "mic-20-regular"),
    ("Hand", "hand", "hand-left-20-regular"),
    ("Image", "image", "image-20-regular"),
    ("ImageFilled", "image_filled", "image-20-filled"),
    ("File", "file", "document-20-regular"),
    ("FileFilled", "file_filled", "document-20-filled"),
    ("Paperclip", "paperclip", "attach-20-regular"),
    ("Code", "code", "code-block-20-regular"),
    ("CodeFilled", "code_filled", "code-block-20-filled"),
    ("CodeBlock", "code_block", "code-block-20-regular"),
    ("CodeBlockFilled", "code_block_filled", "code-block-20-filled"),
    ("CodeBrackets", "code_brackets", "code-20-regular"),
    ("Terminal", "terminal", "window-console-20-regular"),
    ("Globe", "globe", "globe-20-regular"),
    ("GlobeFilled", "globe_filled", "globe-20-filled"),
    ("Shapes", "shapes", "shapes-20-regular"),
    ("ShapesFilled", "shapes_filled", "shapes-20-filled"),
    ("Layers", "layers", "layer-20-regular"),
    ("LayersFilled", "layers_filled", "layer-20-filled"),
    ("Send", "send", "send-20-regular"),
    ("SendFilled", "send_filled", "send-20-filled"),
    ("Sparkles", "sparkles", "sparkle-20-regular"),
    ("SparklesFilled", "sparkles_filled", "sparkle-20-filled"),
    ("Brain", "brain", "brain-circuit-20-regular"),
    ("Lightbulb", "lightbulb", "lightbulb-20-regular"),
    ("Translate", "translate", "translate-20-regular"),
    ("Copy", "copy", "copy-20-regular"),
    ("Share", "share", "share-20-regular"),
    ("Download", "download", "arrow-download-20-regular"),
    ("Trash", "trash", "delete-20-regular"),
    ("TrashFilled", "trash_filled", "delete-20-filled"),
    ("ThumbsUp", "thumbs_up", "thumb-like-20-regular"),
    ("ThumbsUpFilled", "thumbs_up_filled", "thumb-like-20-filled"),
    ("ThumbsDown", "thumbs_down", "thumb-dislike-20-regular"),
    ("ThumbsDownFilled", "thumbs_down_filled", "thumb-dislike-20-filled"),
    # 3. Devices, Media & Audio
    ("Camera", "camera", "camera-20-regular"),
    ("CameraFilled", "camera_filled", "camera-20-filled"),
    ("Microphone", "microphone", "mic-20-regular"),
    ("MicrophoneFilled", "microphone_filled", "mic-20-filled"),
    ("MicrophoneSlash", "microphone_slash", "mic-off-20-regular"),
    ("Laptop", "laptop", "laptop-20-regular"),
    ("LaptopSlash", "laptop_slash", "laptop-dismiss-20-regular"),
    ("Cloud", "cloud", "cloud-20-regular"),
    ("CloudFilled", "cloud_filled", "cloud-20-filled"),
    ("CloudSlash", "cloud_slash", "cloud-off-20-regular"),
    ("Sun", "sun", "weather-sunny-20-regular"),
    ("Moon", "moon", "weather-moon-20-regular"),
    ("Monitor", "monitor", "desktop-20-regular"),
    ("Play", "play", "play-20-regular"),
    ("PlayFilled", "play_filled", "play-20-filled"),
    ("Pause", "pause", "pause-20-regular"),
    ("PauseFilled", "pause_filled", "pause-20-filled"),
    ("StopFilled", "stop_filled", "stop-20-filled"),
    ("StopCircle", "stop_circle", "record-stop-20-regular"),
    ("StopCircleFilled", "stop_circle_filled", "record-stop-20-filled"),
    ("VolumeHigh", "volume_high", "speaker-2-20-regular"),
    ("VolumeSlash", "volume_slash", "speaker-mute-20-regular"),
    # 4. Workspace, Status & Settings 11-Entry Suite
    ("Organization", "organization", "building-20-regular"),
    ("Archive", "archive", "archive-20-regular"),
    ("ArchiveFilled", "archive_filled", "archive-20-filled"),
    ("Folder", "folder", "folder-20-regular"),
    ("FolderFilled", "folder_filled", "folder-20-filled"),
    ("Tasks", "tasks", "task-list-square-ltr-20-regular"),
    ("UsageGauge", "usage_gauge", "data-usage-20-regular"),
    ("Warning", "warning", "warning-20-regular"),
    ("InfoCircle", "info_circle", "info-20-regular"),
    ("Spinner", "spinner", "spinner-ios-20-regular"),
    ("Pin", "pin", "pin-20-regular"),
    ("PinFilled", "pin_filled", "pin-20-filled"),
    ("Bookmark", "bookmark", "bookmark-20-regular"),
    ("BookmarkFilled", "bookmark_filled", "bookmark-20-filled"),
    ("Star", "star", "star-20-regular"),
    ("StarFilled", "star_filled", "star-20-filled"),
    ("SettingsGear", "settings_gear", "settings-20-regular"),
    ("SettingsGearFilled", "settings_gear_filled", "settings-20-filled"),
    ("Sliders", "sliders", "options-20-regular"),
    ("Faders", "faders", "filter-20-regular"),
    ("Palette", "palette", "color-20-regular"),
    ("PaletteFilled", "palette_filled", "color-20-filled"),
    ("Snowflake", "snowflake", "weather-snowflake-20-regular"),
    ("SnowflakeFilled", "snowflake_filled", "weather-snowflake-20-filled"),
    ("TextAa", "text_aa", "text-font-20-regular"),
    ("Bell", "bell", "alert-20-regular"),
    ("BellFilled", "bell_filled", "alert-20-filled"),
    ("Shield", "shield", "shield-keyhole-20-regular"),
    ("ShieldKeyhole", "shield_keyhole", "shield-keyhole-20-regular"),
    ("ShieldKeyholeFilled", "shield_keyhole_filled", "shield-keyhole-20-filled"),
    ("Lock", "lock", "lock-closed-20-regular"),
    ("Eye", "eye", "eye-20-regular"),
    ("EyeSlash", "eye_slash", "eye-off-20-regular"),
    ("SignOut", "sign_out", "arrow-exit-20-regular"),
    ("SidebarSimple", "sidebar_simple", "panel-left-20-regular"),
    ("Person", "person", "person-20-regular"),
    ("Payment", "payment", "payment-20-regular"),
    ("ServiceBell", "service_bell", "service-bell-20-regular"),
    ("ServiceBellFilled", "service_bell_filled", "service-bell-20-filled"),
    ("Briefcase", "briefcase", "briefcase-20-regular"),
    ("BriefcaseFilled", "briefcase_filled", "briefcase-20-filled"),
    ("Heart", "heart", "heart-20-regular"),
    ("HeartFilled", "heart_filled", "heart-20-filled"),
    ("Apps", "apps", "apps-20-regular"),
    ("AppsFilled", "apps_filled", "apps-20-filled"),
    ("Phone", "phone", "phone-20-regular"),
]

NUM_RE = re.compile(r"[+-]?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?")
FLAG_RE = re.compile(r"[01]")
SEP_RE = re.compile(r"[\s,]+")

# Argument signatures per SVG path command: 'n' = number, 'f' = arc flag (0 or 1)
CMD_SIGS: dict[str, str] = {
    "M": "nn", "m": "nn",
    "L": "nn", "l": "nn",
    "H": "n", "h": "n",
    "V": "n", "v": "n",
    "C": "nnnnnn", "c": "nnnnnn",
    "S": "nnnn", "s": "nnnn",
    "Q": "nnnn", "q": "nnnn",
    "T": "nn", "t": "nn",
    "A": "nnnffnn", "a": "nnnffnn",
    "Z": "", "z": "",
}


def format_num(tok: str) -> str:
    if tok.startswith("."):
        tok = "0" + tok
    elif tok.startswith("+."):
        tok = "0" + tok[1:]
    elif tok.startswith("-."):
        tok = "-0" + tok[1:]
    elif tok.startswith("+"):
        tok = tok[1:]
    return tok


def normalize_svg_path(d: str) -> str:
    """Command-aware SVG BNF tokenizer that safely splits compact numbers & arc flags."""
    out: list[str] = []
    i = 0
    n = len(d)
    cmd = ""
    while i < n:
        m = SEP_RE.match(d, i)
        if m:
            i = m.end()
            if i >= n:
                break
        ch = d[i]
        if ch in CMD_SIGS:
            cmd = ch
            i += 1
            out.append(cmd)
            if cmd in ("Z", "z"):
                continue
        else:
            if not cmd:
                raise ValueError(f"Unexpected token at {i} in path: {d!r}")
            # Implicit repeated command (M->L, m->l)
            if cmd == "M":
                cmd = "L"
            elif cmd == "m":
                cmd = "l"
            out.append(cmd)

        sig = CMD_SIGS[cmd]
        for kind in sig:
            m = SEP_RE.match(d, i)
            if m:
                i = m.end()
            if kind == "f":
                fm = FLAG_RE.match(d, i)
                if not fm:
                    raise ValueError(f"Expected arc flag at {i} in path: {d!r}")
                out.append(fm.group(0))
                i = fm.end()
            else:
                nm = NUM_RE.match(d, i)
                if not nm:
                    raise ValueError(f"Expected number for {cmd} at {i} in path: {d!r}")
                out.append(format_num(nm.group(0)))
                i = nm.end()
    return " ".join(out)


def fetch_fluent_icons(slugs: list[str]) -> dict[str, dict]:
    unique_slugs = sorted(set(slugs))
    url = "https://api.iconify.design/fluent.json?icons=" + ",".join(unique_slugs)
    req = urllib.request.Request(url, headers={"User-Agent": "curl/8.5.0"})
    proxy = os.environ.get("HTTPS_PROXY") or os.environ.get("https_proxy") or DEFAULT_PROXY
    raw = None
    for use_proxy in (True, False):
        try:
            if use_proxy and proxy:
                opener = urllib.request.build_opener(
                    urllib.request.ProxyHandler({"http": proxy, "https": proxy})
                )
            else:
                opener = urllib.request.build_opener()
            with opener.open(req, timeout=25) as resp:
                raw = resp.read().decode("utf-8")
                break
        except Exception:
            if not use_proxy:
                raise
    assert raw is not None
    payload = json.loads(raw)
    icons = payload.get("icons", {})
    aliases = payload.get("aliases", {})
    missing = [s for s in unique_slugs if s not in icons and s not in aliases]
    if missing:
        raise RuntimeError(f"Missing Fluent 20px icons from Iconify: {missing}")
    resolved: dict[str, dict] = {}
    for s in unique_slugs:
        if s in icons:
            resolved[s] = icons[s]
        else:
            parent = aliases[s]["parent"]
            resolved[s] = icons[parent]
    return resolved


PATH_TAG_RE = re.compile(r"<path\b([^>]*)/?>")
ATTR_D_RE = re.compile(r'\bd="([^"]+)"')
ATTR_FILL_RULE_RE = re.compile(r'\bfill-rule="([^"]+)"')


def extract_svg_paths(body: str) -> list[tuple[str, str]]:
    """Returns list of (normalized_d, fill_type) tuples."""
    result: list[tuple[str, str]] = []
    for m in PATH_TAG_RE.finditer(body):
        attrs = m.group(1)
        dm = ATTR_D_RE.search(attrs)
        if not dm:
            continue
        norm_d = normalize_svg_path(dm.group(1))
        frm = ATTR_FILL_RULE_RE.search(attrs)
        fill_type = "EvenOdd" if (frm and frm.group(1).lower() == "evenodd") else "NonZero"
        result.append((norm_d, fill_type))
    if not result:
        raise ValueError(f"No <path> elements found in SVG body: {body!r}")
    return result


def fmt(v: float) -> str:
    s = f"{v:.3f}".rstrip("0").rstrip(".")
    return "0" if s == "-0" else s


def rounded_polygon_svg(pts: list[tuple[float, float]], radius: float) -> str:
    """Build exact rounded closed polygon using tangent L + Q segments."""
    n = len(pts)
    parts: list[str] = []
    for i in range(n):
        prev_x, prev_y = pts[(i - 1) % n]
        curr_x, curr_y = pts[i]
        next_x, next_y = pts[(i + 1) % n]
        v1x, v1y = prev_x - curr_x, prev_y - curr_y
        v2x, v2y = next_x - curr_x, next_y - curr_y
        l1 = math.hypot(v1x, v1y)
        l2 = math.hypot(v2x, v2y)
        r = min(radius, l1 * 0.45, l2 * 0.45)
        p1x, p1y = curr_x + v1x / l1 * r, curr_y + v1y / l1 * r
        p2x, p2y = curr_x + v2x / l2 * r, curr_y + v2y / l2 * r
        if i == 0:
            parts.append(f"M {fmt(p1x)} {fmt(p1y)}")
        else:
            parts.append(f"L {fmt(p1x)} {fmt(p1y)}")
        parts.append(f"Q {fmt(curr_x)} {fmt(curr_y)} {fmt(p2x)} {fmt(p2y)}")
    parts.append("Z")
    return " ".join(parts)


def sample_rounded_rect(
    cx: float, cy: float, w: float, h: float, r: float, deg: float, samples_per_corner: int = 10
) -> list[tuple[float, float]]:
    """Sample perimeter points of a rotated rounded rectangle."""
    rad = math.radians(deg)
    ca, sa = math.cos(rad), math.sin(rad)
    hw, hh = w / 2.0, h / 2.0
    corners = [
        (hw - r, -hh + r, -math.pi / 2, 0.0),
        (hw - r, hh - r, 0.0, math.pi / 2),
        (-hw + r, hh - r, math.pi / 2, math.pi),
        (-hw + r, -hh + r, math.pi, 3 * math.pi / 2),
    ]
    pts: list[tuple[float, float]] = []
    for k, (ccx, ccy, a0, a1) in enumerate(corners):
        for s in range(samples_per_corner + 1):
            t = a0 + (a1 - a0) * (s / samples_per_corner)
            lx = ccx + r * math.cos(t)
            ly = ccy + r * math.sin(t)
            gx = cx + lx * ca - ly * sa
            gy = cy + lx * sa + ly * ca
            pts.append((gx, gy))
        # Subdivide straight edge to next corner for smooth clipping
        nx, ny, na0, _ = corners[(k + 1) % 4]
        end_lx = ccx + r * math.cos(a1)
        end_ly = ccy + r * math.sin(a1)
        next_lx = nx + r * math.cos(na0)
        next_ly = ny + r * math.sin(na0)
        for s in range(1, 14):
            u = s / 14.0
            lx = end_lx + (next_lx - end_lx) * u
            ly = end_ly + (next_ly - end_ly) * u
            gx = cx + lx * ca - ly * sa
            gy = cy + lx * sa + ly * ca
            pts.append((gx, gy))
    return pts


def rounded_rect_sdf(
    px: float, py: float, cx: float, cy: float, w: float, h: float, r: float, deg: float
) -> float:
    """Signed distance to a rotated rounded rectangle (< 0 inside, > 0 outside)."""
    rad = math.radians(-deg)
    ca, sa = math.cos(rad), math.sin(rad)
    dx, dy = px - cx, py - cy
    lx = dx * ca - dy * sa
    ly = dx * sa + dy * ca
    qx = abs(lx) - (w / 2.0 - r)
    qy = abs(ly) - (h / 2.0 - r)
    outside = math.hypot(max(qx, 0.0), max(qy, 0.0))
    inside = min(max(qx, qy), 0.0)
    return outside + inside - r


def build_artifacts_paths() -> tuple[str, str, str]:
    """Compute exact 20x20 front card + non-overlapping back card outline & filled paths."""
    f_cx, f_cy, f_w, f_h, f_r, f_deg = 7.9, 10.7, 7.6, 10.4, 1.95, -6.0
    b_cx, b_cy, b_w, b_h, b_r, b_deg = 12.2, 9.5, 7.6, 10.4, 1.95, 8.0

    # Front card closed path
    rad_f = math.radians(f_deg)
    cf, sf = math.cos(rad_f), math.sin(rad_f)
    hw, hh = f_w / 2.0, f_h / 2.0
    front_corners = [
        (f_cx + (-hw) * cf - (-hh) * sf, f_cy + (-hw) * sf + (-hh) * cf),
        (f_cx + (hw) * cf - (-hh) * sf, f_cy + (hw) * sf + (-hh) * cf),
        (f_cx + (hw) * cf - (hh) * sf, f_cy + (hw) * sf + (hh) * cf),
        (f_cx + (-hw) * cf - (hh) * sf, f_cy + (-hw) * sf + (hh) * cf),
    ]
    front_svg = rounded_polygon_svg(front_corners, f_r)

    # Back card outline: keep ONLY contiguous arc segments outside front card (+0.78 margin)
    back_pts = sample_rounded_rect(b_cx, b_cy, b_w, b_h, b_r, b_deg, samples_per_corner=10)
    n = len(back_pts)
    outside_outline = [
        rounded_rect_sdf(px, py, f_cx, f_cy, f_w, f_h, f_r, f_deg) >= 0.78
        for px, py in back_pts
    ]
    # Rotate starting index to an inside point so visible contour is contiguous
    start_idx = next((i for i, ok in enumerate(outside_outline) if not ok), 0)
    outline_runs: list[list[tuple[float, float]]] = []
    cur: list[tuple[float, float]] = []
    for k in range(n):
        idx = (start_idx + k) % n
        if outside_outline[idx]:
            cur.append(back_pts[idx])
        elif cur:
            outline_runs.append(cur)
            cur = []
    if cur:
        outline_runs.append(cur)

    back_outline_parts: list[str] = []
    for run in outline_runs:
        if len(run) < 2:
            continue
        back_outline_parts.append(f"M {fmt(run[0][0])} {fmt(run[0][1])}")
        for px, py in run[1:]:
            back_outline_parts.append(f"L {fmt(px)} {fmt(py)}")
    back_outline_svg = " ".join(back_outline_parts)

    # Back card filled: keep points outside front card expanded by 1.25f, then trace gap boundary
    # back along the front card expanded contour for a crisp 1.25f solid cutout!
    gap = 1.25
    outside_fill = [
        rounded_rect_sdf(px, py, f_cx, f_cy, f_w, f_h, f_r, f_deg) >= gap
        for px, py in back_pts
    ]
    start_f = next((i for i, ok in enumerate(outside_fill) if not ok), 0)
    fill_arc: list[tuple[float, float]] = []
    for k in range(n):
        idx = (start_f + k) % n
        if outside_fill[idx]:
            fill_arc.append(back_pts[idx])
    # Add return edge along front card expanded boundary (reverse angular sweep inside back card)
    exp_pts = sample_rounded_rect(
        f_cx, f_cy, f_w + gap * 2.0, f_h + gap * 2.0, f_r + gap, f_deg, samples_per_corner=10
    )
    in_back = [
        rounded_rect_sdf(px, py, b_cx, b_cy, b_w, b_h, b_r, b_deg) <= 0.05
        for px, py in exp_pts
    ]
    start_e = next((i for i, ok in enumerate(in_back) if not ok), 0)
    exp_arc: list[tuple[float, float]] = []
    for k in range(len(exp_pts)):
        idx = (start_e + k) % len(exp_pts)
        if in_back[idx]:
            exp_arc.append(exp_pts[idx])
    # Orient exp_arc from fill_arc[-1] back to fill_arc[0]
    if exp_arc and fill_arc:
        d_fwd = math.hypot(exp_arc[0][0] - fill_arc[-1][0], exp_arc[0][1] - fill_arc[-1][1])
        d_rev = math.hypot(exp_arc[-1][0] - fill_arc[-1][0], exp_arc[-1][1] - fill_arc[-1][1])
        if d_rev < d_fwd:
            exp_arc.reverse()
    filled_poly = fill_arc + exp_arc
    back_filled_parts = [f"M {fmt(filled_poly[0][0])} {fmt(filled_poly[0][1])}"]
    for px, py in filled_poly[1:]:
        back_filled_parts.append(f"L {fmt(px)} {fmt(py)}")
    back_filled_parts.append("Z")
    back_filled_svg = " ".join(back_filled_parts)
    return front_svg, back_outline_svg, back_filled_svg


def build_projects_paths() -> tuple[str, str]:
    """Exact 20x20 inverted-trapezoid archive box + inner slot cutout."""
    box_pts = [(3.6, 8.0), (16.4, 8.0), (15.2, 16.6), (4.8, 16.6)]
    box_svg = rounded_polygon_svg(box_pts, 1.95)
    # Rounded capsule slot cutout at y = 10.6 (x = 7.6..12.4, h = 1.1)
    slot_svg = (
        "M 8.15 10.05 L 11.85 10.05 "
        "A 0.55 0.55 0 0 1 11.85 11.15 "
        "L 8.15 11.15 "
        "A 0.55 0.55 0 0 1 8.15 10.05 Z"
    )
    return box_svg, slot_svg


def build_ghost_paths() -> tuple[str, str]:
    """Exact 20x20 floating 3-wave rounded ghost body + 2 oval eyes."""
    # Semicircular dome center (10.0, 8.6), r = 5.2 -> left x=4.8, right x=15.2, top y=3.4
    # Sides down to y=15.1, 3 smooth wave scallops along bottom (crests y=14.3, troughs y=16.0)
    body_svg = (
        "M 4.8 15.1 "
        "L 4.8 8.6 "
        "A 5.2 5.2 0 0 1 15.2 8.6 "
        "L 15.2 15.1 "
        "C 15.2 16.25 13.75 16.25 13.1 15.15 "
        "C 12.65 14.35 12.05 14.35 11.6 15.15 "
        "C 10.95 16.25 9.05 16.25 8.4 15.15 "
        "C 7.95 14.35 7.35 14.35 6.9 15.15 "
        "C 6.25 16.25 4.8 16.25 4.8 15.1 Z"
    )
    # Two vertical oval eyes at (8.1, 9.0) and (11.9, 9.0), rx=0.8, ry=1.1
    eyes_svg = (
        "M 8.1 7.9 A 0.8 1.1 0 1 1 8.099 7.9 Z "
        "M 11.9 7.9 A 0.8 1.1 0 1 1 11.899 7.9 Z"
    )
    return body_svg, eyes_svg


def emit_kotlin(fluent_data: dict[str, dict]) -> str:
    front_svg, back_outline_svg, back_filled_svg = build_artifacts_paths()
    proj_box_svg, proj_slot_svg = build_projects_paths()
    ghost_body_svg, ghost_eyes_svg = build_ghost_paths()

    lines: list[str] = []
    lines.append("package com.nl8526.opuix.icons")
    lines.append("")
    lines.append("import androidx.compose.ui.graphics.Color")
    lines.append("import androidx.compose.ui.graphics.PathFillType")
    lines.append("import androidx.compose.ui.graphics.SolidColor")
    lines.append("import androidx.compose.ui.graphics.StrokeCap")
    lines.append("import androidx.compose.ui.graphics.StrokeJoin")
    lines.append("import androidx.compose.ui.graphics.vector.ImageVector")
    lines.append("import androidx.compose.ui.graphics.vector.PathParser")
    lines.append("import androidx.compose.ui.graphics.vector.path")
    lines.append("import androidx.compose.ui.unit.dp")
    lines.append("import kotlin.math.PI")
    lines.append("import kotlin.math.cos")
    lines.append("import kotlin.math.sin")
    lines.append("")
    lines.append("/**")
    lines.append(" * Monochrome 24dp vector icon catalog powered by **Fluent UI System Icons 20px** (MIT License —")
    lines.append(" * see `THIRD_PARTY_LICENSES/Fluent-MIT.txt`), unified on a `20x20` optical viewport where")
    lines.append(" * regular strokes (`1.0-1.1px`) and paired custom icons (`1.1px` round-cap strokes) share")
    lines.append(" * identical visual density at `24.dp`.")
    lines.append(" *")
    lines.append(" * Precision 20x20 custom geometric icons:")
    lines.append(" * - [Projects] / [ProjectsFilled]: tapered archive tray with 2 stepped top lines")
    lines.append(" * - [Artifacts] / [ArtifactsFilled]: fanned dual blank rounded vertical cards")
    lines.append(" * - [Ghost] / [GhostFilled]: floating 3-wave rounded incognito emblem")
    lines.append(" * - [VoiceWaveform]: 5-element alternating dot-bar acoustic wave")
    lines.append(" * - [MenuAsymmetric]: signature 2-line asymmetric navigation drawer icon")
    lines.append(" * - [OpuixSpark]: warm 8-ray alternating rounded spark emblem")
    lines.append(" */")
    lines.append("object OpuixIcons {")
    lines.append("    private val DefaultInk = SolidColor(Color(0xFF141413))")
    lines.append("    private const val Viewport = 20f")
    lines.append("    private const val CustomStroke = 1.1f")
    lines.append("")
    lines.append("    private fun fluentIcon(")
    lines.append("        name: String,")
    lines.append("        vararg paths: Pair<String, PathFillType>,")
    lines.append("    ): ImageVector =")
    lines.append("        ImageVector.Builder(")
    lines.append("            name = name,")
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            for ((d, fillType) in paths) {")
    lines.append("                addPath(")
    lines.append("                    pathData = PathParser().parsePathString(d).toNodes().toList(),")
    lines.append("                    fill = DefaultInk,")
    lines.append("                    pathFillType = fillType,")
    lines.append("                )")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("")

    catalog_entries: list[tuple[str, str]] = []
    for prop, key, slug in FLUENT_MAP:
        svg_paths = extract_svg_paths(fluent_data[slug]["body"])
        args = ", ".join(
            f'"{d}" to PathFillType.{ft}' for d, ft in svg_paths
        )
        lines.append(f"    val {prop}: ImageVector by lazy {{")
        lines.append(f'        fluentIcon("{prop}", {args})')
        lines.append("    }")
        lines.append("")
        catalog_entries.append((key, prop))

    # Backward-compatible aliases
    lines.append("    val ChevronRight: ImageVector get() = CaretRight")
    lines.append("    val ChevronDown: ImageVector get() = CaretDown")
    lines.append("")

    # Custom 20x20 icons
    lines.append("    // Custom 20x20 Optical-Matched Geometric Icons (stroke = 1.1f, Round caps & joins)")
    lines.append("    val Projects: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "Projects",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{proj_box_svg}").toNodes().toList(),')
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = CustomStroke,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            )")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = CustomStroke,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                // Two stepped top lines")
    lines.append("                moveTo(7.2f, 3.6f); lineTo(12.8f, 3.6f)")
    lines.append("                moveTo(5.6f, 5.7f); lineTo(14.4f, 5.7f)")
    lines.append("                // Inner horizontal ledge/handle")
    lines.append("                moveTo(7.8f, 10.6f); lineTo(12.2f, 10.6f)")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val ProjectsFilled: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "ProjectsFilled",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{proj_box_svg} {proj_slot_svg}").toNodes().toList(),')
    lines.append("                fill = DefaultInk,")
    lines.append("                pathFillType = PathFillType.EvenOdd,")
    lines.append("            )")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = 1.3f,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                moveTo(7.2f, 3.6f); lineTo(12.8f, 3.6f)")
    lines.append("                moveTo(5.6f, 5.7f); lineTo(14.4f, 5.7f)")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val Artifacts: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "Artifacts",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{front_svg}").toNodes().toList(),')
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = CustomStroke,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            )")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{back_outline_svg}").toNodes().toList(),')
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = CustomStroke,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            )")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val ArtifactsFilled: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "ArtifactsFilled",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{front_svg}").toNodes().toList(),')
    lines.append("                fill = DefaultInk,")
    lines.append("                pathFillType = PathFillType.NonZero,")
    lines.append("            )")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{back_filled_svg}").toNodes().toList(),')
    lines.append("                fill = DefaultInk,")
    lines.append("                pathFillType = PathFillType.NonZero,")
    lines.append("            )")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val Ghost: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "Ghost",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{ghost_body_svg}").toNodes().toList(),')
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = CustomStroke,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            )")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{ghost_eyes_svg}").toNodes().toList(),')
    lines.append("                fill = DefaultInk,")
    lines.append("                pathFillType = PathFillType.NonZero,")
    lines.append("            )")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val GhostFilled: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "GhostFilled",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            addPath(")
    lines.append(f'                pathData = PathParser().parsePathString("{ghost_body_svg} {ghost_eyes_svg}").toNodes().toList(),')
    lines.append("                fill = DefaultInk,")
    lines.append("                pathFillType = PathFillType.EvenOdd,")
    lines.append("            )")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val VoiceWaveform: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "VoiceWaveform",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            // Outer solid dots at x = 4.2 and x = 15.8 (r = 0.72)")
    lines.append("            path(fill = DefaultInk, pathFillType = PathFillType.NonZero) {")
    lines.append("                moveTo(4.92f, 10.0f)")
    lines.append("                arcTo(0.72f, 0.72f, 0f, true, true, 3.48f, 10.0f)")
    lines.append("                arcTo(0.72f, 0.72f, 0f, true, true, 4.92f, 10.0f)")
    lines.append("                close()")
    lines.append("                moveTo(16.52f, 10.0f)")
    lines.append("                arcTo(0.72f, 0.72f, 0f, true, true, 15.08f, 10.0f)")
    lines.append("                arcTo(0.72f, 0.72f, 0f, true, true, 16.52f, 10.0f)")
    lines.append("                close()")
    lines.append("            }")
    lines.append("            // Mid and center round-cap acoustic bars (width = 1.25)")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = 1.25f,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                moveTo(7.1f, 7.1f); lineTo(7.1f, 12.9f)")
    lines.append("                moveTo(10.0f, 4.6f); lineTo(10.0f, 15.4f)")
    lines.append("                moveTo(12.9f, 7.1f); lineTo(12.9f, 12.9f)")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val MenuAsymmetric: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "MenuAsymmetric",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = 1.19f,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                moveTo(2.66f, 7.5f); lineTo(17.34f, 7.5f)")
    lines.append("                moveTo(2.66f, 12.5f); lineTo(11.88f, 12.5f)")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val OpuixSpark: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "OpuixSpark",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            val cx = 10f")
    lines.append("            val cy = 10f")
    lines.append("            val rays = 8")
    lines.append("            val step = (PI * 2.0 / rays).toFloat()")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = 1.875f,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                for (i in 0 until rays step 2) {")
    lines.append("                    val a = i * step - (PI / 2.0).toFloat()")
    lines.append("                    moveTo(cx, cy)")
    lines.append("                    lineTo(cx + cos(a) * 7.97f, cy + sin(a) * 7.97f)")
    lines.append("                }")
    lines.append("            }")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = 1.5625f,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                for (i in 1 until rays step 2) {")
    lines.append("                    val a = i * step - (PI / 2.0).toFloat()")
    lines.append("                    moveTo(cx, cy)")
    lines.append("                    lineTo(cx + cos(a) * 5.78f, cy + sin(a) * 5.78f)")
    lines.append("                }")
    lines.append("            }")
    lines.append("            path(fill = DefaultInk, stroke = null, pathFillType = PathFillType.NonZero) {")
    lines.append("                moveTo(cx + 1.875f, cy)")
    lines.append("                arcTo(1.875f, 1.875f, 0f, true, true, cx - 1.875f, cy)")
    lines.append("                arcTo(1.875f, 1.875f, 0f, true, true, cx + 1.875f, cy)")
    lines.append("                close()")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    lines.append("    val SnowflakeSlash: ImageVector by lazy {")
    lines.append("        ImageVector.Builder(")
    lines.append('            name = "SnowflakeSlash",')
    lines.append("            defaultWidth = 24.dp,")
    lines.append("            defaultHeight = 24.dp,")
    lines.append("            viewportWidth = Viewport,")
    lines.append("            viewportHeight = Viewport,")
    lines.append("        ).apply {")
    lines.append("            path(")
    lines.append("                fill = null,")
    lines.append("                stroke = DefaultInk,")
    lines.append("                strokeLineWidth = 1.05f,")
    lines.append("                strokeLineCap = StrokeCap.Round,")
    lines.append("                strokeLineJoin = StrokeJoin.Round,")
    lines.append("            ) {")
    lines.append("                // Vertical stem with clean diagonal knockout gap around y = x")
    lines.append("                moveTo(10.0f, 2.5f); lineTo(10.0f, 8.3f)")
    lines.append("                moveTo(10.0f, 11.7f); lineTo(10.0f, 17.5f)")
    lines.append("                // Horizontal stem with clean diagonal knockout gap around y = x")
    lines.append("                moveTo(2.5f, 10.0f); lineTo(8.3f, 10.0f)")
    lines.append("                moveTo(11.7f, 10.0f); lineTo(17.5f, 10.0f)")
    lines.append("                // Top & bottom chevrons (matching Fluent weather-snowflake-20-regular)")
    lines.append("                moveTo(7.75f, 4.75f); lineTo(10.0f, 7.0f); lineTo(12.25f, 4.75f)")
    lines.append("                moveTo(7.75f, 15.25f); lineTo(10.0f, 13.0f); lineTo(12.25f, 15.25f)")
    lines.append("                // Left & right chevrons")
    lines.append("                moveTo(4.75f, 7.75f); lineTo(7.0f, 10.0f); lineTo(4.75f, 12.25f)")
    lines.append("                moveTo(15.25f, 7.75f); lineTo(13.0f, 10.0f); lineTo(15.25f, 12.25f)")
    lines.append("                // Upper-right & lower-left cross rays (perpendicular to slash)")
    lines.append("                moveTo(11.3f, 8.7f); lineTo(15.2f, 4.8f)")
    lines.append("                moveTo(8.7f, 11.3f); lineTo(4.8f, 15.2f)")
    lines.append("                // Fluent 20px standard diagonal slash")
    lines.append("                moveTo(2.5f, 2.5f); lineTo(17.5f, 17.5f)")
    lines.append("            }")
    lines.append("        }.build()")
    lines.append("    }")
    lines.append("")

    custom_catalog = [
        ("projects", "Projects"),
        ("projects_filled", "ProjectsFilled"),
        ("artifacts", "Artifacts"),
        ("artifacts_filled", "ArtifactsFilled"),
        ("ghost", "Ghost"),
        ("ghost_filled", "GhostFilled"),
        ("voice_waveform", "VoiceWaveform"),
        ("menu_asymmetric", "MenuAsymmetric"),
        ("opuix_spark", "OpuixSpark"),
        ("snowflake_slash", "SnowflakeSlash"),
    ]
    all_catalog = catalog_entries + custom_catalog

    lines.append(f"    /** Complete catalog of all {len(all_catalog)} icons in [OpuixIcons]. */")
    lines.append("    val AllCatalog: List<Pair<String, ImageVector>> by lazy {")
    lines.append("        listOf(")
    for key, prop in all_catalog:
        lines.append(f'            "{key}" to {prop},')
    lines.append("        )")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    return "\n".join(lines)


def main() -> None:
    existing_props: set[str] = set()
    if ICONS_OUT.exists():
        existing_props = set(
            re.findall(r"^\s*val\s+([A-Z][A-Za-z0-9_]*)\s*:\s*ImageVector", ICONS_OUT.read_text(encoding="utf-8"), re.M)
        )
    slugs = [slug for _, _, slug in FLUENT_MAP]
    fluent_data = fetch_fluent_icons(slugs)
    kotlin_src = emit_kotlin(fluent_data)
    new_props = set(
        re.findall(r"^\s*val\s+([A-Z][A-Za-z0-9_]*)\s*:\s*ImageVector", kotlin_src, re.M)
    )
    missing_compat = sorted(existing_props - new_props)
    if missing_compat:
        raise RuntimeError(f"Backward-compatibility break — missing properties: {missing_compat}")
    ICONS_OUT.write_text(kotlin_src, encoding="utf-8", newline="\n")
    print(
        f"SYNC_FLUENT20_OK: fluent={len(FLUENT_MAP)}, custom=10, "
        f"total_props={len(new_props)}, compat_preserved={len(existing_props)}"
    )


if __name__ == "__main__":
    main()
