# Opuix

<img src="docs/public/logo.svg" align="right" width="96" height="96" alt="Opuix Logo" />

**Tactile Warm-Paper UI Component Library for Compose Multiplatform**

**English** · [简体中文](README.zh-CN.md)

An architecturally restrained, zero-Material3 component library authored directly atop `androidx.compose.foundation` for **Android**, **iOS** (`iosArm64`), **Desktop JVM** (Windows, Linux, macOS), **macOS Native** (`macosArm64`), and **WebAssembly** (`wasmJs`). Built around four-tier warm neutral surfaces, calibrated dual-axis variable typography, a pure-Kotlin OKLCH Monet color engine, and critically damped 120Hz spring physics.

[![CI](https://github.com/ShintoKosei/Opuix/actions/workflows/ci.yml/badge.svg)](https://github.com/ShintoKosei/Opuix/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Docs](https://img.shields.io/badge/Docs-opuix.nl8526.com-D97757)](https://opuix.nl8526.com)
[![License](https://img.shields.io/badge/License-Apache--2.0-blue)](LICENSE)

<br clear="right" />

---

## Supported Platforms

![Android](https://img.shields.io/badge/Android-API%2026%2B%20APK-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-16%2B%20arm64%20IPA-000000?logo=apple&logoColor=white)
![Windows](https://img.shields.io/badge/Windows-Slim%20Fat%20JAR-0078D4?logo=windows&logoColor=white)
![macOS](https://img.shields.io/badge/macOS-Apple%20Silicon%20Native%20(.dmg)-000000?logo=apple&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-Slim%20Fat%20JAR-FCC624?logo=linux&logoColor=black)
![Web](https://img.shields.io/badge/Web-WebAssembly%20(Wasm)-654FF0?logo=webassembly&logoColor=white)

## Live Demo, Documentation & Releases

[![Web Demo](https://img.shields.io/badge/Live%20Demo-WebAssembly-D97757?logo=googlechrome&logoColor=white)](https://opuix.nl8526.com/demo/)
[![Documentation](https://img.shields.io/badge/Docs-VitePress-16A34A?logo=readthedocs&logoColor=white)](https://opuix.nl8526.com)
[![Releases](https://img.shields.io/badge/Downloads-All%20Platforms-2088FF?logo=githubactions&logoColor=white)](https://github.com/ShintoKosei/Opuix/releases)

---

## Visual Preview

![Opuix real-device preview: Home, Projects, Streaming Chat, and Settings](docs/public/preview-device.jpg)

---

## Architectural Pillars

- **Zero Material3 Foundation**: Engineered directly on `androidx.compose.foundation`, eliminating transitive theme interference, unintended elevation halos, and excess binary weight across every platform target.
- **Four-Tier Warm Neutral Surfaces**: Establishes serene visual hierarchy through calibrated tonal separation (`bg`, `surfaceSheet`, `surfaceAlt`, `surfaceComposer`) and crisp `0.75dp` hairline seams across Parchment Light and Obsidian Dark modes.
- **Bundled Dual-Axis Variable Typography**: Ships optical-size-bound **Inter v4**, **Newsreader**, **JetBrains Mono**, and a static `wght=465` **Noto Serif SC** micro-subset (merged directly into `opuix_serif_var.ttf` on Desktop & macOS) — under a strict `1,160 KB` single-platform budget — featuring weight `550` UI emphasis, `420`/`430` editorial serifs, and tabular numerals (`tnum`).
- **Pure-Kotlin OKLCH Monet Engine**: Runtime, sRGB gamut-clipped dynamic palette derivation supporting `9` `PaletteStyle` profiles × `Spec2021 / Spec2025` specifications with zero external color dependencies.
- **Calibrated 120Hz Spring Physics**: Critically damped motion curves powering origin-anchored circular theme reveals, elastic two-layer bottom-bar scrubbing with live page previews, predictive back retreat, morphing composer capsules, and tactile sliders.
- **147 Paired Vector Icons & Responsive Gallery**: Monochrome `20×20` outline/filled `OpuixIcons` catalog paired with a bilingual (`System` / `简体中文` / `English`) interactive gallery adapting seamlessly from compact phones to a `1280×800` desktop shell and browser WebAssembly viewport.

---

## Component Catalog (40+ Exported Components)

<details>
<summary><strong>Explore All 8 Exhibition Suites (Click to Expand)</strong></summary>

| Suite | Components |
| :--- | :--- |
| **Navigation & Chrome** | `RaisedSheetScaffold`, `ChromeTopBar`, `SearchTopBar`, `OpuixSearchCapsuleField`, `NavigationBar` (`Minimal`, `FloatingPill`, `Docked`), `OpuixNavigationRail`, `DepthNavigationDrawer` |
| **Buttons & Actions** | `Button` (`Primary`, `Accent`, `Secondary`, `Ghost`, `Destructive`), `CircularIconButton`, `IconButton`, `ConnectedIconButtonGroup`, `ExtendedFab` |
| **Inputs, Editors & Sliders** | `TextField`, `OpuixExpandingTextArea`, `ComposerBar`, `VoiceDockControls`, `OpuixSlider`, `OpuixRangeSlider`, `OpuixVerticalSlider` |
| **Cards & Preferences** | `Surface`, `Card`, `SegmentedCardGroup`, `BasicComponent`, `SuperArrow`, `SuperSwitch`, `SuperCheckbox`, `SuperRadio`, `ColorModeSelector`, `OpuixLargeMediaCard`, `OpuixSmallMediaCard`, `OpuixImageCarousel`, `OpuixFanCardCarousel` |
| **Chips, Tags & Progress** | `Chip`, `Tag`, `StatusDot`, `SegmentedControl`, `Banner`, `OpuixLinearProgress`, `OpuixQuotaProgressBar`, `OpuixCircularProgress`, `MeterBar`, `AnimatedCheckmark` |
| **Overlays & Feedback** | `SuperDialog`, `SuperInputDialog`, `SuperBottomSheet`, `DropdownMenu`, `SnackbarHost` |
| **Typography & Code** | `OpuixTheme`, `OpuixMarkdown`, 9-language `CodeBlock`, `InlineCode`, `OpuixBrandMark` |
| **Motion & Vector Assets** | `CircularRevealTheme`, `OpuixAospNavigation`, `OpuixSnowfallHost`, `OpuixIcons` (`147` paired glyphs) |

</details>

---

## Getting Started

### Option A: Gradle Composite Build

```kotlin
// settings.gradle.kts
includeBuild("../Opuix") {
    dependencySubstitution {
        substitute(module("com.nl8526.opuix:opuix")).using(project(":opuix"))
    }
}

// build.gradle.kts
dependencies {
    implementation("com.nl8526.opuix:opuix:0.1.5")
}
```

### Option B: GitHub Packages or Local Maven

```bash
# Publish to ~/.m2 for local consumption
./gradlew :opuix:publishToMavenLocal
```

```kotlin
@Composable
fun App() {
    var tab by remember { mutableIntStateOf(0) }
    var prompt by remember { mutableStateOf("") }

    OpuixTheme(darkTheme = false) {
        RaisedSheetScaffold(
            topBar = { ChromeTopBar(title = "Opuix", largeTitle = true) },
            bottomBar = {
                NavigationBar(
                    items = listOf(
                        NavigationBarItem("Chat", OpuixIcons.Chat, OpuixIcons.ChatFilled),
                        NavigationBarItem("Projects", OpuixIcons.Folder, OpuixIcons.FolderFilled),
                        NavigationBarItem("Code", OpuixIcons.Code, OpuixIcons.CodeFilled),
                        NavigationBarItem("Artifacts", OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
                    ),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                )
            },
            floatingOverlay = {
                ComposerBar(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            },
        ) { padding ->
            // Workspace content
        }
    }
}
```

---

## Running the Showcase Gallery (`:gallery` & `:androidApp`)

### Prebuilt Release Artifacts (`v0.1.5`)

| Platform / Target | Release Asset | Notes |
| :--- | :--- | :--- |
| **Android (`arm64-v8a`)** | `opuix-v0.1.5-android-arm64-v8a.apk` | Recommended for modern 64-bit ARM phones/tablets (`versionCode` `64`) |
| **Android (`armeabi-v7a`)** | `opuix-v0.1.5-android-armeabi-v7a.apk` | 32-bit ARM Android devices (`versionCode` `61`) |
| **Android (`x86_64`)** | `opuix-v0.1.5-android-x86_64.apk` | 64-bit x86 emulators, Chromebooks & tablets (`versionCode` `63`) |
| **Android (`x86`)** | `opuix-v0.1.5-android-x86.apk` | 32-bit x86 emulators & legacy devices (`versionCode` `62`) |
| **Android (`universal`)** | `opuix-v0.1.5-android-universal.apk` | All-in-one fallback APK across all ABIs (`versionCode` `60`) |
| **iOS (`arm64`)** | `opuix-v0.1.5-ios-arm64-nosign.ipa` | Ad-hoc signed sideload IPA (AltStore / SideStore / Sideloadly / Feather / TrollStore); built zero-secret on `ubuntu-24.04` via `apple-cross-action@v1` (`enable-ios`, `package-ipa`, `verify`) & boot-verified on `ubuntu-24.04-arm` headless iOS `27.2.1` |
| **Windows (`x64`)** | `opuix-v0.1.5-windows-x64.jar` | Slim runnable Fat JAR (`java -jar`, requires JDK 17+) |
| **Linux (`x64`)** | `opuix-v0.1.5-linux-x64.jar` | Slim runnable Fat JAR (`java -jar`, requires JDK 17+) |
| **macOS (`arm64`)** | `opuix-v0.1.5-macos-arm64.dmg` | Native Kotlin/Native Apple Silicon app (`< 15 MiB`, zero JVM required) |
| **Web (`wasmJs`)** | `opuix-v0.1.5-web-demo.zip` | Static WebAssembly browser demo bundle (also live at `/demo/`) |
| **Library (Maven)** | `opuix-v0.1.5-maven-repo.zip` | Offline Maven repository (`android`, `iosArm64`, `desktop`, `macosArm64`, `wasmJs`) |

```bash
# Windows x64 slim runnable Fat JAR (requires JDK 17+)
java -jar opuix-v0.1.5-windows-x64.jar

# Linux x64 slim runnable Fat JAR (requires JDK 17+)
java -jar opuix-v0.1.5-linux-x64.jar

# macOS Apple Silicon (arm64): mount opuix-v0.1.5-macos-arm64.dmg (native Kotlin/Native binary, no JDK required)
```

### Building from Source

```bash
# Desktop JVM (1280×800 responsive window)
./gradlew :gallery:run

# Android Debug APK
./gradlew :androidApp:assembleDebug

# macOS Apple Silicon (macosArm64) klib compilation
./gradlew :opuix:compileKotlinMacosArm64 :gallery:compileKotlinMacosArm64

# WebAssembly Browser Demo
./gradlew :gallery:wasmJsBrowserDistribution
```

### Verification & Tooling

```bash
# Verify bundled variable fonts, licenses, and 100% CJK glyph coverage
python tools/build_fonts.py --verify-only

# Unit & token invariant tests + Android, Desktop & macOS arm64 builds
./gradlew :opuix:desktopTest :opuix:compileKotlinMacosArm64 :gallery:compileKotlinDesktop :gallery:compileKotlinMacosArm64 :androidApp:assembleDebug

# Local VitePress v2 documentation preview
cd docs && bun install && bun run docs:dev
```

---

## Acknowledgments & License

- Typography bundled under **SIL Open Font License 1.1**: **Inter v4**, **Newsreader**, **JetBrains Mono**, and **Noto Serif SC**.
- Vector iconography geometry adapted from **Fluent UI System Icons** (**MIT License**).
- See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) and [`opuix/THIRD_PARTY_LICENSES/`](opuix/THIRD_PARTY_LICENSES/) for full attribution.

Copyright © 2026 [ShintoKosei](https://github.com/ShintoKosei) & Opuix contributors. Licensed under the [Apache License, Version 2.0](LICENSE).
