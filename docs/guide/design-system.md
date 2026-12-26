# Design System & Architecture

Opuix replaces heavy drop shadows and rigid Material palettes with editorial restraint: warm neutral surfaces, hairline separation, optical-size typography, and crisp critically damped motion.

## Four-Tier Warm Neutral Surfaces

| Token | Light | Dark | Role |
| :--- | :--- | :--- | :--- |
| `bg` | `#EFEFEF` / `#F3F3F0` | `#0B0B0B` / `#111111` | Outer chrome canvas behind raised sheets |
| `surfaceSheet` | `#FFFFFF` | `#181817` | Primary `28dp` rounded reading & workspace canvas |
| `surfaceAlt` | `#F0EFEC` | `#0D0D0D` | Tonal card wells & secondary pills |
| `surfaceComposer` | `#FFFFFF` | `#212120` | Elevated floating input capsule |

Every layer maintains a `0.75dp` hairline seam (`sheetTopHairline` / `borderSubtle`) rather than diffuse elevation shadows.

## Dual-Axis Variable Typography

Bundled under `1,100 KB` per platform (`tools/build_fonts.py --verify-only`):

- **Inter v4** (`opsz 14..32`, `wght 100..900`): UI controls, labels, navigation, and emphasized weight `550`.
- **Newsreader** (`opsz 6..72`, `wght 200..800`): Editorial headings, greeting titles, wordmark, and long-form serif responses (`420` body / `430` display).
- **JetBrains Mono** (`wght 100..800`): Syntax-highlighted code blocks and tabular numeric (`tnum`) metrics.
- **Noto Serif SC** (`wght=465` static display subset): Seamless CJK serif fallback chained behind Newsreader.

## Pure-Kotlin OKLCH Monet Engine

`opuixMonetColors(...)` computes perceptually uniform light/dark tonal ramps in OKLCH space with sRGB gamut clipping:

- **9 Palette Styles**: `TonalSpot`, `Neutral`, `Vibrant`, `Expressive`, `Rainbow`, `FruitSalad`, `Monochrome`, `Fidelity`, `Content`.
- **2 Color Specifications**: `Spec2021` & `Spec2025`.
- **Zero External Dependencies**: Runs identically on Android, Desktop JVM, and WebAssembly.

## Motion Philosophy

- Fast non-bouncy spatial springs (`dampingRatio = 0.92..1.0`, crisp stiffness) for press feedback, chip morphs, and sheets.
- Origin-anchored circular theme reveal transitioning between Light and Obsidian Dark without jarring flashes.
- Elastic two-layer bottom navigation scrubbing with live page preview and long-press quick actions.
- Predictive back retreat for nested routes and the depth-scaling navigation drawer.
