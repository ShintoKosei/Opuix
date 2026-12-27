# 快速开始

Opuix 基于单一 Kotlin Multiplatform 代码库，完整支持 **Android**、**Desktop JVM**（Windows / Linux / macOS）、**macOS 原生**（`macosArm64`）以及 **WebAssembly**（`wasmJs`）。

## 环境要求

- **Kotlin**：`2.5.0+`
- **Compose Multiplatform**：`1.13.0+`
- **Android**：`minSdk 26`、`compileSdk 37.2`、JDK 17+
- **Desktop / Web**：JDK 17+（CI 默认使用 Zulu JDK 21）
- **macOS 原生**：Apple Silicon（`macosArm64`，macOS 13.0+）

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
    implementation("com.nl8526.opuix:opuix:0.1.4")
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

### 直接运行 Release 发行包（`v0.1.4`）

| 平台 / 架构 | Release 发行文件 | 说明 |
| :--- | :--- | :--- |
| **Android (`arm64-v8a`)** | `opuix-v0.1.4-android-arm64-v8a.apk` | 主流 64 位 ARM 手机与平板推荐（`versionCode` `54`） |
| **Android (`armeabi-v7a`)** | `opuix-v0.1.4-android-armeabi-v7a.apk` | 32 位 ARM Android 设备（`versionCode` `51`） |
| **Android (`x86_64`)** | `opuix-v0.1.4-android-x86_64.apk` | 64 位 x86 模拟器与平板（`versionCode` `53`） |
| **Android (`x86`)** | `opuix-v0.1.4-android-x86.apk` | 32 位 x86 模拟器与旧设备（`versionCode` `52`） |
| **Android (`universal`)** | `opuix-v0.1.4-android-universal.apk` | 全架构通用安装包（`versionCode` `50`） |
| **Windows (`x64`)** | `opuix-v0.1.4-windows-x64.jar` | 极简可执行 Fat JAR（`java -jar`，需本机 JDK 17+） |
| **Linux (`x64`)** | `opuix-v0.1.4-linux-x64.jar` | 极简可执行 Fat JAR（`java -jar`，需本机 JDK 17+） |
| **macOS (`arm64`)** | `opuix-v0.1.4-macos-arm64.dmg` | Apple Silicon 原生 Kotlin/Native 镜像（`< 15 MiB`，无需 JDK） |
| **Web (`wasmJs`)** | `opuix-v0.1.4-web-demo.zip` | 静态 WebAssembly 演示包 |
| **组件库 (Maven)** | `opuix-v0.1.4-maven-repo.zip` | 离线 Maven 仓库（含 `android` / `desktop` / `macosArm64` / `wasmJs`） |

```bash
# Windows x64 极简可执行 Fat JAR（需本机 JDK 17+）
java -jar opuix-v0.1.4-windows-x64.jar

# Linux x64 极简可执行 Fat JAR（需本机 JDK 17+）
java -jar opuix-v0.1.4-linux-x64.jar

# macOS Apple Silicon (arm64)：挂载 opuix-v0.1.4-macos-arm64.dmg（原生二进制，无需 JDK）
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
