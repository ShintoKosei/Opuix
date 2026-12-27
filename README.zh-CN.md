# Opuix

<img src="docs/public/logo.svg" align="right" width="96" height="96" alt="Opuix Logo" />

**面向 Compose Multiplatform 的温润纸感跨平台 UI 组件库**

[English](README.md) · **简体中文**

一套风格克制、零 Material3 依赖的现代化组件库，直接构建于 `androidx.compose.foundation` 之上，统一驱动 **Android**、**iOS**（`iosArm64`）、**Desktop JVM**（Windows / Linux / macOS）、**macOS 原生**（`macosArm64`）与 **WebAssembly**（`wasmJs`）。以四层暖中性纸感表面、双轴光学可变排版、纯 Kotlin OKLCH 莫奈动态色板与 120Hz 阻尼弹簧物理动效为核心。

[![CI](https://github.com/ShintoKosei/Opuix/actions/workflows/ci.yml/badge.svg)](https://github.com/ShintoKosei/Opuix/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Docs](https://img.shields.io/badge/文档-opuix.nl8526.com-D97757)](https://opuix.nl8526.com/zh_CN/)
[![License](https://img.shields.io/badge/License-Apache--2.0-blue)](LICENSE)

<br clear="right" />

---

## 支持平台

![Android](https://img.shields.io/badge/Android-API%2026%2B%20APK-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-16%2B%20arm64%20IPA-000000?logo=apple&logoColor=white)
![Windows](https://img.shields.io/badge/Windows-极简%20Fat%20JAR-0078D4?logo=windows&logoColor=white)
![macOS](https://img.shields.io/badge/macOS-Apple%20Silicon%20原生%20(.dmg)-000000?logo=apple&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-极简%20Fat%20JAR-FCC624?logo=linux&logoColor=black)
![Web](https://img.shields.io/badge/Web-WebAssembly%20(Wasm)-654FF0?logo=webassembly&logoColor=white)

## 在线演示、文档与全平台下载

[![Web Demo](https://img.shields.io/badge/在线演示-WebAssembly-D97757?logo=googlechrome&logoColor=white)](https://opuix.nl8526.com/demo/)
[![Documentation](https://img.shields.io/badge/使用文档-VitePress-16A34A?logo=readthedocs&logoColor=white)](https://opuix.nl8526.com/zh_CN/)
[![Releases](https://img.shields.io/badge/安装包下载-全平台%20Releases-2088FF?logo=githubactions&logoColor=white)](https://github.com/ShintoKosei/Opuix/releases)

---

## 真机实拍预览

![Opuix 真机实拍：首页、项目展览、流式对话与设置页](docs/public/preview-device.jpg)

---

## 核心架构特性

- **零 Material3 依赖**：直接基于 `androidx.compose.foundation` 编写，从根源消除隐式主题干扰、多余阴影与传递性体积冗余。
- **四层暖中性表面层级**：以细腻的明度阶梯（`bg`、`surfaceSheet`、`surfaceAlt`、`surfaceComposer`）与 `0.75dp` 细线描边塑造通透秩序，兼顾暖纸浅色与深邃暖黑模式。
- **双轴可变排版体系**：内置 **Inter v4**、**Newsreader**、**JetBrains Mono** 及轻量静态 `wght=465` **Noto Serif SC** 中文衬线子集（桌面端与 macOS 直接合并入 `opuix_serif_var.ttf`，单平台严格控制在 `1,160 KB` 内），精细校准 `550` 强调字重、`420`/`430` 衬线字重与等宽数字（`tnum`）。
- **纯 Kotlin OKLCH 莫奈引擎**：零外部依赖的运行时感知色板派生算法，完整支持 `9` 种 `PaletteStyle` 风格与 `Spec2021 / Spec2025` 双规范。
- **120Hz 阻尼弹簧物理动效**：涵盖点击原点圆形亮暗遮罩切换、弹性双层底栏横滑预览、AOSP 预测性返回退场、变形输入胶囊与顺滑触感滑块。
- **147 枚配对矢量图标与双语展厅**：统一 `20×20` 线框/实心 `OpuixIcons` 图标目录，配套支持「跟随系统 / 简体中文 / English」热切换与移动端 / `1280×800` 桌面端 / WebAssembly 自适应展厅。

---

## 组件目录（40+ 导出组件）

<details>
<summary><strong>展开查看全部 8 大交互专题</strong></summary>

| 专题 | 核心组件 |
| :--- | :--- |
| **导航与顶栏** | `RaisedSheetScaffold`、`ChromeTopBar`、`SearchTopBar`、`OpuixSearchCapsuleField`、`NavigationBar`（极简 / 悬浮胶囊 / 停靠）、`OpuixNavigationRail`、`DepthNavigationDrawer` |
| **按钮与操作** | `Button`（五态变体 / 三档尺寸）、`CircularIconButton`、`IconButton`、`ConnectedIconButtonGroup`、`ExtendedFab` |
| **输入、编辑与滑块** | `TextField`、`OpuixExpandingTextArea`、`ComposerBar`、`VoiceDockControls`、`OpuixSlider`、`OpuixRangeSlider`、`OpuixVerticalSlider` |
| **卡片与设置项** | `Surface`、`Card`、`SegmentedCardGroup`、`BasicComponent`、`SuperArrow`、`SuperSwitch`、`SuperCheckbox`、`SuperRadio`、`ColorModeSelector`、`OpuixLargeMediaCard`、`OpuixSmallMediaCard`、`OpuixImageCarousel`、`OpuixFanCardCarousel` |
| **标签、徽章与进度** | `Chip`、`Tag`、`StatusDot`、`SegmentedControl`、`Banner`、`OpuixLinearProgress`、`OpuixQuotaProgressBar`、`OpuixCircularProgress`、`MeterBar`、`AnimatedCheckmark` |
| **弹窗与反馈** | `SuperDialog`、`SuperInputDialog`、`SuperBottomSheet`、`DropdownMenu`、`SnackbarHost` |
| **排版与代码块** | `OpuixTheme`、`OpuixMarkdown`、9 语言高亮 `CodeBlock`、`InlineCode`、`OpuixBrandMark` |
| **动效与图标库** | `CircularRevealTheme`、`OpuixAospNavigation`、`OpuixSnowfallHost`、`OpuixIcons`（`147` 枚线框/实心矢量） |

</details>

---

## 快速开始

### 方式一：Gradle Composite Build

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

### 方式二：GitHub Packages 或本地 Maven

```bash
./gradlew :opuix:publishToMavenLocal
```

---

## 运行交互式展厅 (`:gallery` 与 `:androidApp`)

### 直接运行 Release 发行包（`v0.1.5`）

| 平台 / 架构 | Release 发行文件 | 说明 |
| :--- | :--- | :--- |
| **Android (`arm64-v8a`)** | `opuix-v0.1.5-android-arm64-v8a.apk` | 主流 64 位 ARM 手机与平板推荐（`versionCode` `64`） |
| **Android (`armeabi-v7a`)** | `opuix-v0.1.5-android-armeabi-v7a.apk` | 32 位 ARM Android 设备（`versionCode` `61`） |
| **Android (`x86_64`)** | `opuix-v0.1.5-android-x86_64.apk` | 64 位 x86 模拟器与平板（`versionCode` `63`） |
| **Android (`x86`)** | `opuix-v0.1.5-android-x86.apk` | 32 位 x86 模拟器与旧设备（`versionCode` `62`） |
| **Android (`universal`)** | `opuix-v0.1.5-android-universal.apk` | 全架构通用安装包（`versionCode` `60`） |
| **iOS (`arm64`)** | `opuix-v0.1.5-ios-arm64-nosign.ipa` | 免签侧载包（支持 AltStore / SideStore / Sideloadly / Feather / TrollStore）；由 `ubuntu-24.04` 经 `macos-cross-action@v1`（`enable-ios` / `package-ipa` / `verify`）零密钥直出，并由 `xcode-linux-arm-action/actions/boot-and-test@v1` 在 `ubuntu-24.04-arm` 无头 iOS `27.2.1` 实跑截屏验证 |
| **Windows (`x64`)** | `opuix-v0.1.5-windows-x64.jar` | 极简可执行 Fat JAR（`java -jar`，需本机 JDK 17+） |
| **Linux (`x64`)** | `opuix-v0.1.5-linux-x64.jar` | 极简可执行 Fat JAR（`java -jar`，需本机 JDK 17+） |
| **macOS (`arm64`)** | `opuix-v0.1.5-macos-arm64.dmg` | Apple Silicon 原生 Kotlin/Native 镜像（`< 15 MiB`，无需 JDK） |
| **Web (`wasmJs`)** | `opuix-v0.1.5-web-demo.zip` | 静态 WebAssembly 演示包（同步部署于 `/demo/`） |
| **组件库 (Maven)** | `opuix-v0.1.5-maven-repo.zip` | 离线 Maven 仓库（含 `android` / `iosArm64` / `desktop` / `macosArm64` / `wasmJs`） |

```bash
# Windows x64 极简可执行 Fat JAR（需本机 JDK 17+）
java -jar opuix-v0.1.5-windows-x64.jar

# Linux x64 极简可执行 Fat JAR（需本机 JDK 17+）
java -jar opuix-v0.1.5-linux-x64.jar

# macOS Apple Silicon (arm64)：挂载 opuix-v0.1.5-macos-arm64.dmg（Kotlin/Native 原生二进制，无需 JDK）
```

### 从源码构建

```bash
# Desktop JVM（1280×800 响应式桌面窗口）
./gradlew :gallery:run

# Android 调试包
./gradlew :androidApp:assembleDebug

# macOS Apple Silicon (macosArm64) 编译校验
./gradlew :opuix:compileKotlinMacosArm64 :gallery:compileKotlinMacosArm64

# WebAssembly 浏览器演示包
./gradlew :gallery:wasmJsBrowserDistribution
```

### 校验与文档开发

```bash
# 校验内置字体体积、许可协议与 100% 中文覆盖率
python tools/build_fonts.py --verify-only

# 运行单元测试并构建 Android、Desktop 与 macOS arm64 端
./gradlew :opuix:desktopTest :opuix:compileKotlinMacosArm64 :gallery:compileKotlinDesktop :gallery:compileKotlinMacosArm64 :androidApp:assembleDebug

# 本地预览 VitePress v2 文档站
cd docs && bun install && bun run docs:dev
```

---

## 致谢与开源许可

- 内置排版字体遵循 **SIL Open Font License 1.1**：**Inter v4**、**Newsreader**、**JetBrains Mono** 与 **Noto Serif SC**。
- 矢量图标几何轮廓源自 **Fluent UI System Icons**（**MIT License**）。
- 完整第三方声明详见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) 与 [`opuix/THIRD_PARTY_LICENSES/`](opuix/THIRD_PARTY_LICENSES/)。

版权所有 © 2026 [ShintoKosei](https://github.com/ShintoKosei) & Opuix 贡献者。基于 [Apache License, Version 2.0](LICENSE) 许可开源发布。
