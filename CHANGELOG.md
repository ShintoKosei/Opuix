# Changelog

All notable changes to **Opuix** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [v0.1.0] - 2026-12-26

### Added

- **Pure Compose Foundation Architecture (`:opuix`)**: Zero `androidx.compose.material` or `material3` transitive dependencies across Android, Desktop JVM, and WebAssembly (`wasmJs`).
- **Four-Tier Warm Neutral Surface System**: Calibrated warm-parchment light (`#F5F4EF` / `#EFEFEF` / `#FFFFFF`) and obsidian dark (`#111111` / `#181817` / `#212120`) palettes with `0.75dp` hairline seams, high-contrast schemes, and full OKLCH Monet dynamic palette generation (`9` `PaletteStyle` profiles × `Spec2021` / `Spec2025`).
- **Bundled Dual-Axis Variable Typography**: Optical-size-bound `Inter v4`, `Newsreader`, `JetBrains Mono`, and `Noto Serif SC` (`wght=465` static display micro-subset) under a strict `1,100 KB` single-platform budget.
- **40+ Interactive Components**: `RaisedSheetScaffold`, `ChromeTopBar`, elastic `NavigationBar` (`Minimal`, `FloatingPill`, `Docked`), `OpuixNavigationRail`, `DepthNavigationDrawer`, `ComposerBar` (1/2-row morph, dashed incognito perimeter, voice dictation waveform), `OpuixSlider`, `OpuixRangeSlider`, `OpuixQuotaProgressBar`, `OpuixFanCardCarousel`, `OpuixMarkdown`, 9-language `CodeBlock`, `SuperBottomSheet`, `SuperDialog`, `SuperInputDialog`, upward-stacking `SnackbarHost`, `CircularRevealTheme`, and AOSP predictive back transitions.
- **147 Paired Vector Icons**: Monochrome `20×20` outline/filled `OpuixIcons` catalog with dedicated searchable `IconCatalogPage`.
- **Interactive Showcase Gallery (`:gallery`)**: Bilingual (`System` / `简体中文` / `English`) exhibition covering 8 component suites, live settings preview, `1280×800` responsive desktop shell, Android APK, and WebAssembly browser demo (`/demo/`).
- **CI/CD & Documentation**: Automated GitHub Actions workflows for CI verification, VitePress v2 docs + Wasm demo deployment to Cloudflare Pages (`opuix.nl8526.com`), and multi-platform GitHub Releases with SHA-256 checksums, Maven staging, and SLSA build provenance attestations.
