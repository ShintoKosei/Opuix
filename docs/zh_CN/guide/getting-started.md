# 快速开始

Opuix 基于单一 Kotlin Multiplatform 代码库，完整支持 **Android**、**iOS**（`iosArm64`）、**Desktop JVM**（Windows / Linux / macOS）、**macOS 原生**（`macosArm64`）以及 **WebAssembly**（`wasmJs`）。

## 环境要求

- **Kotlin**：`2.5.0+`
- **Compose Multiplatform**：`1.13.0+`
- **Android**：`minSdk 26`、`compileSdk 37.2`、JDK 17+
- **Desktop / Web**：JDK 17+（CI 默认使用 Zulu JDK 21）
- **macOS 原生**：Apple Silicon（`macosArm64`，macOS 13.0+）
- **iOS**：`iosArm64`，iOS 16.0+（`com.nl8526.opuix:opuix-iosarm64:0.1.5`）

## 接入方式

### 方式一：Gradle Composite Build（推荐本地联调）

在宿主项目的 `settings.gradle.kts` 中引入：

```kotlin
includeBuild("../Opuix") {
    dependencySubstitution {
        substitute(module("com.nl8526.opuix:opuix")).using(project(":opuix"))
    }
}
```

在应用模块 `build.gradle.kts` 中添加依赖：

```kotlin
dependencies {
    implementation("com.nl8526.opuix:opuix:0.1.5")
}
```

### 方式二：GitHub Packages

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/ShintoKosei/Opuix")
    credentials {
        username = providers.gradleProperty("gpr.user").orElse(System.getenv("GITHUB_ACTOR")).orNull
        password = providers.gradleProperty("gpr.key").orElse(System.getenv("GITHUB_TOKEN")).orNull
    }
}
```

### 方式三：本地 Maven 仓库

```bash
./gradlew :opuix:publishToMavenLocal
```

## 运行官方展厅

### 直接运行 Release 发行包（`v0.1.5`）

| 平台 / 架构 | Release 发行文件 | 说明 |
| :--- | :--- | :--- |
| **Android (`arm64-v8a`)** | `opuix-v0.1.5-android-arm64-v8a.apk` | 主流 64 位 ARM 手机与平板推荐（`versionCode` `64`） |
| **Android (`armeabi-v7a`)** | `opuix-v0.1.5-android-armeabi-v7a.apk` | 32 位 ARM Android 设备（`versionCode` `61`） |
| **Android (`x86_64`)** | `opuix-v0.1.5-android-x86_64.apk` | 64 位 x86 模拟器与平板（`versionCode` `63`） |
| **Android (`x86`)** | `opuix-v0.1.5-android-x86.apk` | 32 位 x86 模拟器与旧设备（`versionCode` `62`） |
| **Android (`universal`)** | `opuix-v0.1.5-android-universal.apk` | 全架构通用安装包（`versionCode` `60`） |
| **iOS (`arm64`)** | `opuix-v0.1.5-ios-arm64-nosign.ipa` | 免签侧载包（AltStore / SideStore / Sideloadly / Feather / TrollStore）；由 `ubuntu-24.04` 经 `macos-cross-action@v1` 零密钥直出，并在 `ubuntu-24.04-arm` 无头 iOS `27.2.1` 实跑截屏验证 |
| **Windows (`x64`)** | `opuix-v0.1.5-windows-x64.jar` | 极简可执行 Fat JAR（`java -jar`，需本机 JDK 17+） |
| **Linux (`x64`)** | `opuix-v0.1.5-linux-x64.jar` | 极简可执行 Fat JAR（`java -jar`，需本机 JDK 17+） |
| **macOS (`arm64`)** | `opuix-v0.1.5-macos-arm64.dmg` | Apple Silicon 原生 Kotlin/Native 镜像（`< 15 MiB`，无需 JDK） |
| **Web (`wasmJs`)** | `opuix-v0.1.5-web-demo.zip` | 静态 WebAssembly 演示包 |
| **组件库 (Maven)** | `opuix-v0.1.5-maven-repo.zip` | 离线 Maven 仓库（含 `android` / `iosArm64` / `desktop` / `macosArm64` / `wasmJs`） |

```bash
# Windows x64 极简可执行 Fat JAR（需本机 JDK 17+）
java -jar opuix-v0.1.5-windows-x64.jar

# Linux x64 极简可执行 Fat JAR（需本机 JDK 17+）
java -jar opuix-v0.1.5-linux-x64.jar

# macOS Apple Silicon (arm64)：挂载 opuix-v0.1.5-macos-arm64.dmg（原生二进制，无需 JDK）
```

### 从源码构建

```bash
# Desktop JVM（1280×800 响应式桌面窗口）
./gradlew :gallery:run

# Android 调试包
./gradlew :androidApp:assembleDebug

# macOS Apple Silicon (macosArm64) 编译
./gradlew :opuix:compileKotlinMacosArm64 :gallery:compileKotlinMacosArm64

# WebAssembly 浏览器演示包
./gradlew :gallery:wasmJsBrowserDistribution
```
