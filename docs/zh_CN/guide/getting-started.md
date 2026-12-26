# 快速开始

Opuix 基于单一 Kotlin Multiplatform 代码库，完整支持 **Android**、**Desktop JVM**（Windows / macOS / Linux）以及 **WebAssembly**（`wasmJs`）。

## 环境要求

- **Kotlin**：`2.1.10+`
- **Compose Multiplatform**：`1.7.3+`
- **Android**：`minSdk 26`、`compileSdk 35`、JDK 17+
- **Desktop / Web**：JDK 17+（CI 默认使用 Zulu JDK 21）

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
    implementation("com.nl8526.opuix:opuix:0.1.0")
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

```bash
# Desktop JVM（1280×800 响应式桌面窗口）
./gradlew :gallery:run

# Android 调试包
./gradlew :gallery:assembleDebug

# WebAssembly 浏览器演示包
./gradlew :gallery:wasmJsBrowserDistribution
```
