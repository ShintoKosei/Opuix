# Changelog

All notable changes to **Opuix** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [v0.1.5] - 2026-12-27

### Added / 新增

- **iOS (`iosArm64`) Support & Sideload IPA / 正式支持 iOS（`iosArm64`）与免签侧载包**：Added `iosArm64()` to `:opuix` (`com.nl8526.opuix:opuix-iosarm64:0.1.5`) and `OpuixGallery.framework` (`OpuixIosBridge` Objective-C bridge) + pure Objective-C `iosApp/main.m` host (`AppIcon.png`, `PrivacyInfo.xcprivacy`, `CADisableMinimumFrameDurationOnPhone`) to `:gallery`. Includes `CoreMotion` 60 Hz tilt fallback, `NSBundle` dual-axis variable font loading (including merged Noto Serif SC serif titles), `hasSoftwareIme() = true`, and ad-hoc signed `opuix-v0.1.5-ios-arm64-nosign.ipa` for AltStore, SideStore, Sideloadly, Feather, and TrollStore.
  - 为 `:opuix` 与 `:gallery` 正式接入 `iosArm64()` 平台支持，新增 `OpuixIosBridge` Objective-C 桥接与纯 Objective-C `iosApp/main.m` 宿主及全部 6 项 `opuix` / 2 项 `gallery` `iosMain` 平台实现（含 `CoreMotion` 60 Hz 陀螺仪低通滤波与无头安全回退、`NSBundle` 5 款双轴可变字体加载、`hasSoftwareIme() = true`），并发布免签侧载包 `opuix-v0.1.5-ios-arm64-nosign.ipa`。
- **Zero-Secret Linux iOS IPA & Headless iOS 27.2.1 Boot Gate / 零新增密钥纯 Linux 直出 IPA 与无头启动验收**：Built and verified `opuix-v0.1.5-ios-arm64-nosign.ipa` entirely on `ubuntu-24.04` via `ShintoKosei/macos-cross-action@v1` (`enable-ios: "true"`, `package-ipa@v1`, `verify@v1`) with zero macOS runners and zero Xcode secrets, then boot-verified on `ubuntu-24.04-arm` headless iOS `27.2.1` via `ShintoKosei/xcode-linux-arm-action/actions/boot-and-test@v1` (zero crashes, 2× `1170x2532` screenshots, `OPUIX_IOS_VERIFY: OK|fonts=5`).
  - 全程在 `ubuntu-24.04` 经 `ShintoKosei/macos-cross-action@v1`（`enable-ios: "true"`、`package-ipa@v1`、`verify@v1`）零 Mac、零新增密钥直出 `.ipa`，并由 `ShintoKosei/xcode-linux-arm-action/actions/boot-and-test@v1` 在 `ubuntu-24.04-arm` 无头 iOS `27.2.1` 实跑截屏校验后才放行发布。

### Changed / 变更

- **Android Split Version Codes / Android 分包版本号递增**：Bumped `:androidApp` base `versionCode` to `6` (`60`–`64` across `universal`, `armeabi-v7a`, `x86`, `x86_64`, and `arm64-v8a`) and raised release assets to 12 files (`opuix-v0.1.5-ios-arm64-nosign.ipa` included in `SHA256SUMS.txt` and SLSA provenance attestations).
  - `:androidApp` 基础 `versionCode` 升至 `6`（五包 ABI 拆分 `60`–`64`），Release 资产扩展为 12 件并完整纳入 `SHA256SUMS.txt` 与 SLSA 构建来源证明。

## [v0.1.4] - 2026-12-27

### Fixed & Improved / 修复与优化

- **Merged Desktop & macOS Variable Serif + CJK Font / 桌面与 macOS 合并可变衬线中文字体**：Embedded the static `wght=465` Noto Serif SC display glyph subset directly into `opuix/src/desktopMain/resources/font/opuix_serif_var.ttf` (scaled to UPM 2000 with intact `fvar`/`gvar`/`STAT`/`HVAR` tables, keeping Newsreader Latin punctuation and removing the standalone Desktop fallback file), so Chinese editorial titles on Desktop JVM and macOS Native render with bundled serif glyphs instead of falling back to system PingFang/YaHei.
  - 将静态 `wght=465` Noto Serif SC 衬线子集直接合并进桌面端/macOS `opuix_serif_var.ttf`（UPM 对齐至 2000 且完整保留 `fvar`/`gvar`/`STAT`/`HVAR` 变体表，保留 Newsreader 拉丁标点），解决 Skiko `FontMgrWithFallback` 优先回落系统黑体导致中文衬线标题无法生效的问题。
- **Desktop JVM Dual-Axis Variable Font Settings / Desktop 端双轴可变字体生效**：Applied explicit `FontVariation.Settings` (`wght` + `opsz` for Sans/Serif, `wght` for Mono) in `OpuixTypography.desktop.kt`, bringing Desktop JVM typography parity with Android and macOS Native.
  - 为 `OpuixTypography.desktop.kt` 完整启用 `wght`/`opsz` 双轴可变参数，使 Windows/Linux/macOS JVM 渲染字重与视觉字号与 Android/macOS 原生端保持一致。
- **macOS Native Menu Bar & Lifecycle Delegates / macOS 原生菜单栏与窗口关闭退出**：Added strong top-level `NSApplicationDelegate` and `NSWindowDelegate` references plus a localized (Chinese/English) macOS `mainMenu` (`App`, `Edit`, `Window` with `windowsMenu`) supporting standard `⌘Q`, `⌘W`, `⌘H`, `⌥⌘H`, `⌘Z`, `⇧⌘Z`, `⌘X`, `⌘C`, `⌘V`, `⌘A`, `⌘M`, and `⌃⌘F` shortcuts, clean app activation on launch, and reliable process termination on window close.
  - 在 `Main.macos.kt` 中以顶层强引用持有 `NSApplicationDelegate` 与 `NSWindowDelegate`，并构建中英文自适应原生菜单栏，完整支持 `⌘Q`/`⌘W`/`⌘C`/`⌘V`/`⌘A` 等快捷键及关闭窗口后进程干净退出。

## [v0.1.3] - 2026-12-27

### Changed / 变更

- **Migrated Linux-to-macOS Cross-Linking to `ShintoKosei/macos-cross-action@v1` / 迁移至 `ShintoKosei/macos-cross-action@v1`**：Replaced the vendored `tools/kotlin_linux_macos_arm64/` Konan overlay, `tools/package_macos_dmg_linux.py`, and `ios-linux/darwinkit` workflow actions with the standalone 3-stage `ShintoKosei/macos-cross-action@v1` (`setup`, `setup-kotlin-native`, `package`) on `ubuntu-24.04`, backed by the dedicated `tools/verify_macos_dmg.py` verifier (`< 15.0 MiB` cap, Mach-O ARM64 + `LC_CODE_SIGNATURE` + `AppIcon.icns` + 6-font checks) with zero `macos-*` runners.
  - 移除仓库内嵌的 `tools/kotlin_linux_macos_arm64/` 补丁层、`tools/package_macos_dmg_linux.py` 及 `ios-linux/darwinkit` 依赖，全面接入独立的 `ShintoKosei/macos-cross-action@v1`（`setup` / `setup-kotlin-native` / `package`）三段式跨平台交叉构建流程，并改由轻量专用的 `tools/verify_macos_dmg.py` 执行严格校验。

### Added / 新增

- **Android 5-APK Full ABI R8 Splits / Android 全架构五包 ABI 拆分**：Expanded `:androidApp` release splits to publish all 5 signed, R8-shrunk APKs — `arm64-v8a` (`versionCode` `44`), `x86_64` (`43`), `x86` (`42`), `armeabi-v7a` (`41`), and `universal` (`40`) — with monotonic per-ABI `versionCode` offsets and `apksigner` certificate verification across all 5 artifacts.
  - `:androidApp` 正式支持全部 5 份 R8 压缩签名 APK（`arm64-v8a`、`armeabi-v7a`、`x86_64`、`x86`、`universal`），并按单调递增规则分配各架构独立 `versionCode`（`40`–`44`），发布流水线逐包校验签名证书。

## [v0.1.2] - 2026-12-27

### Added

- **Native Apple Silicon macOS Target (`macosArm64()`)**: Added native Kotlin/Native `macosArm64` support to `:opuix` and `:gallery` with offline dual-axis variable font loading via `NSBundle`, LIFO AppKit Escape-key back handling, native locale/calendar integration, and native `Window` entrypoint (`NSApplication`).
- **Linux-Hosted Kotlin/Native `macosArm64` Cross-Linking & Generic Packager**: Added decoupled, project-agnostic Linux-to-macOS `macosArm64` cross-linking overlay tooling (`tools/kotlin_linux_macos_arm64/`) and native `.app`/`.dmg` packager (`tools/package_macos_dmg_linux.py`) powered by `darwinkit@v1.2.6`, eliminating bundled JVM runtimes from macOS releases with zero `macos-*` CI runners.
- **Physical-Limit Windows & Linux Runnable Fat JARs**: Added `stageDesktopFatJarInputs` and `tools/package_desktop_fat_jar.py` producing single-file, ProGuard-shrunk, 7-Zip ultra-deflated `java -jar` distributions (`opuix-v0.1.2-windows-x64.jar` and `opuix-v0.1.2-linux-x64.jar`) containing strictly target-platform Skiko native binaries and verified SHA-256 digests.

### Changed

- **Desktop Release Distribution Format**: Replaced `~50 MiB` bundled-JRE Windows `.msi`/`.zip` and Linux `.deb`/`.tar.gz` release assets with compact `~12–16 MiB` runnable Fat JARs (`java -jar`), and replaced JVM-bundled macOS `.dmg` (`46.48 MiB`) with a native Apple Silicon `macosArm64` `.dmg` (`~14–20 MiB`). Local `./gradlew :gallery:run`, `packageMsi`, `packageDeb`, and `packageDmg` remain fully intact.
- **Security & Documentation**: Added `SECURITY.md`, removed legacy Kotlin 2.1 `kotlin-js-store/yarn.lock` (resolving all 23 Dependabot alerts), tightened `release.yml` least-privilege `GITHUB_TOKEN` permissions and tag validation, and refreshed real-device preview and v0.1.2 documentation.

## [v0.1.1] - 2026-12-26

### Changed

- **Coupled Toolchain Upgrade**: Upgraded to AGP `9.5.3`, Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, AndroidX Core `1.20.0`, and AndroidX Activity Compose `1.13.0` (`compileSdk = 37`, `targetSdk = 37`). Migrated `:opuix` and `:gallery` to `com.android.kotlin.multiplatform.library` and extracted the thin Android application shell into `:androidApp`. Grouped Gradle toolchain bumps in Dependabot.
- **WebAssembly WOFF2 Variable Fonts & Module Split**: Migrated `:opuix` WebAssembly fonts to `.woff2` with variable-axis `Inter` and `JetBrains Mono` (`FontVariation.Settings`), and moved the optional Tier-2 GB2312 Level-1 CJK fallback out of `:opuix` into `:gallery` to drastically shrink both `:opuix` Maven/klib artifacts and WebAssembly downloads.
- **Android APK Shrinking & ABI Split**: Enabled `en`/`zh` locale filtering, aggressive R8 packaging excludes, `-repackageclasses ''`, `Intrinsics`/`Log` side-effect stripping, and `arm64-v8a` + universal APK splits.
- **Desktop Distribution Shrinking**: Split oversized `@Composable` bodies to re-enable ProGuard `7.10.0` shrinking & obfuscation, added `jlink --compress=zip-9`, stripped Kotlin metadata and foreign native binaries from packaged JARs with max deflate compression, and switched releases to `packageRelease*` + 7-Zip/UDZO level-9 compression.
- **Web & Maven Bundle Shrinking**: Disabled production Webpack sourcemaps (`devtool = false`), enabled Binaryen `--strip-debug` / `--strip-producers` with `-Oz`, compacted static CJK font tables, and enabled 7-Zip level-9 deflate packaging.
- **Linux-to-macOS ARM64 Cross-Packaging**: Replaced all `macos-*` CI runners with a deterministic `ubuntu-24.04` cross-packaging pipeline (`stageMacosArm64AppJars`, native arm64 C launcher, cross-linked Temurin 21 macOS runtime, intact `skiko-awt-runtime-macos-arm64`, `rcodesign`, and UDIF `.dmg` verification) while keeping local macOS `packageDmg`/`packageReleaseDmg` intact.

## [v0.1.0] - 2026-12-26

### Added

- **Pure Compose Foundation Architecture (`:opuix`)**: Zero `androidx.compose.material` or `material3` transitive dependencies across Android, Desktop JVM, and WebAssembly (`wasmJs`).
- **Four-Tier Warm Neutral Surface System**: Calibrated warm-parchment light (`#F5F4EF` / `#EFEFEF` / `#FFFFFF`) and obsidian dark (`#111111` / `#181817` / `#212120`) palettes with `0.75dp` hairline seams, high-contrast schemes, and full OKLCH Monet dynamic palette generation (`9` `PaletteStyle` profiles × `Spec2021` / `Spec2025`).
- **Bundled Dual-Axis Variable Typography**: Optical-size-bound `Inter v4`, `Newsreader`, `JetBrains Mono`, and `Noto Serif SC` (`wght=465` static display micro-subset) under a strict `1,100 KB` single-platform budget.
- **40+ Interactive Components**: `RaisedSheetScaffold`, `ChromeTopBar`, elastic `NavigationBar` (`Minimal`, `FloatingPill`, `Docked`), `OpuixNavigationRail`, `DepthNavigationDrawer`, `ComposerBar` (1/2-row morph, dashed incognito perimeter, voice dictation waveform), `OpuixSlider`, `OpuixRangeSlider`, `OpuixQuotaProgressBar`, `OpuixFanCardCarousel`, `OpuixMarkdown`, 9-language `CodeBlock`, `SuperBottomSheet`, `SuperDialog`, `SuperInputDialog`, upward-stacking `SnackbarHost`, `CircularRevealTheme`, and AOSP predictive back transitions.
- **147 Paired Vector Icons**: Monochrome `20×20` outline/filled `OpuixIcons` catalog with dedicated searchable `IconCatalogPage`.
- **Interactive Showcase Gallery (`:gallery`)**: Bilingual (`System` / `简体中文` / `English`) exhibition covering 8 component suites, live settings preview, `1280×800` responsive desktop shell, Android APK, and WebAssembly browser demo (`/demo/`).
- **CI/CD & Documentation**: Automated GitHub Actions workflows for CI verification, VitePress v2 docs + Wasm demo deployment to Cloudflare Pages (`opuix.nl8526.com`), and multi-platform GitHub Releases with SHA-256 checksums, Maven staging, and SLSA build provenance attestations.
