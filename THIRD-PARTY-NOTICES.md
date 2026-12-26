# Third-Party Notices

Opuix incorporates the following open-source typography, icon, and brand emblem geometry assets under their respective licenses. Full license texts are bundled under [`opuix/THIRD_PARTY_LICENSES/`](opuix/THIRD_PARTY_LICENSES/).

## Bundled Typography (SIL Open Font License 1.1)

| Asset | Family | License File |
| :--- | :--- | :--- |
| `opuix_sans_var.ttf` / `opuix_sans_italic_var.ttf` | **Inter v4** (`opsz`, `wght`) | [`Inter-OFL.txt`](opuix/THIRD_PARTY_LICENSES/Inter-OFL.txt) |
| `opuix_serif_var.ttf` / `opuix_serif_italic_var.ttf` | **Newsreader** (`opsz`, `wght`) | [`Newsreader-OFL.txt`](opuix/THIRD_PARTY_LICENSES/Newsreader-OFL.txt) |
| `opuix_mono_var.ttf` | **JetBrains Mono** (`wght`) | [`JetBrainsMono-OFL.txt`](opuix/THIRD_PARTY_LICENSES/JetBrainsMono-OFL.txt) |
| `opuix_cjk_serif_display.ttf` | **Noto Serif SC** (`wght=465` subset) | [`NotoSerifSC-OFL.txt`](opuix/THIRD_PARTY_LICENSES/NotoSerifSC-OFL.txt) |
| `opuix_web_cjk_sans_*.woff2` | **Noto Sans SC** (WebAssembly CJK UI & GB2312 Level-1 fallback) | [`NotoSansSC-OFL.txt`](opuix/THIRD_PARTY_LICENSES/NotoSansSC-OFL.txt) |

## Vector Iconography (MIT License)

| Asset | Source | License File |
| :--- | :--- | :--- |
| `OpuixIcons` (`20×20` outline / filled geometry) | **Fluent UI System Icons** | [`Fluent-MIT.txt`](opuix/THIRD_PARTY_LICENSES/Fluent-MIT.txt) |

## Brand Emblem & Icon Geometry (Apache License 2.0)

- **Assets**: `docs/public/logo.svg`, `OpuixBrandMark.kt`, Android adaptive launcher icon layers (`ic_launcher_*`), and Desktop/Web brand icon assets (`icon.png`, `logo.svg`).
- **Upstream Source & Copyright (Apache-2.0 §4(c))**: [`compose-miuix-ui/miuix`](https://github.com/compose-miuix-ui/miuix) — Copyright 2025–2026, compose-miuix-ui contributors, licensed under the [Apache License, Version 2.0](LICENSE).
- **Modification Notice (Apache-2.0 §4(b))**: Modified from upstream `compose-miuix-ui/miuix` hexagonal icon vector geometry (`viewBox="68.74 68.74 102.52 102.52"` / `240×240` monochrome path geometry) and raster foreground assets — recolored to Opuix's warm terracotta and parchment palette while preserving the original geometric paths.

## Linux-to-macOS Cross-Linking Tooling (Apache License 2.0)

- **Assets**: `tools/kotlin_linux_macos_arm64/` (Kotlin/Native Linux-hosted Apple cross-linking patch compiler, linker wrapper, and overlay setup scripts).
- **Upstream Source & Copyright (Apache-2.0 §4(c))**: [`ios-linux/darwinkit`](https://github.com/ios-linux/darwinkit) (`v1.2.6`), licensed under the [Apache License, Version 2.0](LICENSE).
- **Modification Notice (Apache-2.0 §4(b))**: Adapted and extended from upstream `ios-linux/darwinkit` Kotlin/Native cross-compilation overlay tooling to support standalone Linux-hosted `macos_arm64` compilation and linking.

## Project License

Original code, design tokens, showcase gallery, and documentation in this repository are licensed under the [Apache License, Version 2.0](LICENSE).
