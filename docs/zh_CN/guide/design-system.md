# 设计体系与令牌架构

Opuix 以克制的编辑感美学替代厚重阴影与刻板的默认配色：通过四层暖中性表面层级、`0.75dp` 细线描边、光学字号可变字体与物理阻尼动效建立清晰的视觉秩序。

## 四层暖中性表面层级

| 令牌 | 浅色模式 | 深色模式 | 职责 |
| :--- | :--- | :--- | :--- |
| `bg` | `#EFEFEF` / `#F3F3F0` | `#0B0B0B` / `#111111` | 外框画布底色 |
| `surfaceSheet` | `#FFFFFF` | `#181817` | 抬升的 `28dp` 圆角主内容画布 |
| `surfaceAlt` | `#F0EFEC` | `#0D0D0D` | 卡片内衬与次级标签表面 |
| `surfaceComposer` | `#FFFFFF` | `#212120` | 悬浮消息输入胶囊 |

## 双轴可变排版体系

全套字体严格控制在单平台 `1,100 KB` 以内（可通过 `python tools/build_fonts.py --verify-only` 校验）：

- **Inter v4**（`opsz 14..32`, `wght 100..900`）：界面控件、导航、标签与统一 `550` 强调字重。
- **Newsreader**（`opsz 6..72`, `wght 200..800`）：编辑级标题、问候语、徽标字标与衬线正文（`420` 正文 / `430` 标题）。
- **JetBrains Mono**（`wght 100..800`）：多语言代码块与等宽表格数字（`tnum`）。
- **Noto Serif SC**（`wght=465` 静态子集）：串联于 Newsreader 之后的中文衬线回退。

## 纯 Kotlin OKLCH 莫奈引擎

`opuixMonetColors(...)` 在感知均匀的 OKLCH 色彩空间内完成色阶派生与 sRGB 色域裁剪：

- **9 种调色板风格**：`TonalSpot`、`Neutral`、`Vibrant`、`Expressive`、`Rainbow`、`FruitSalad`、`Monochrome`、`Fidelity`、`Content`。
- **双规范**：`Spec2021` 与 `Spec2025`。
- **全平台一致**：零外部依赖，在 Android、Desktop JVM 与 WebAssembly 上输出完全一致的色值。
