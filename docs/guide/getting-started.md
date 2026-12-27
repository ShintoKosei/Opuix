# Getting Started

Opuix targets **Android**, **iOS** (`iosArm64`), **Desktop JVM** (Windows, Linux, macOS), **macOS Native** (`macosArm64`), and **WebAssembly** (`wasmJs`) from a single Kotlin Multiplatform codebase.

## Requirements

- **Kotlin**: `2.5.0+`
- **Compose Multiplatform**: `1.13.0+`
- **Android**: `minSdk 26`, `compileSdk 37.2`, JDK 17+
- **Desktop / Web**: JDK 17+ (CI uses Zulu JDK 21)
- **macOS Native**: Apple Silicon (`macosArm64`, macOS 13.0+)
- **iOS**: `iosArm64`, iOS 16.0+ (`com.nl8526.opuix:opuix-iosarm64:0.1.5`)

## Integration

### Option 1: Gradle Composite Build (Recommended for Local Iteration)

In your host project's `settings.gradle.kts`:

```kotlin
includeBuild("../Opuix") {
    dependencySubstitution {
        substitute(module("com.nl8526.opuix:opuix")).using(project(":opuix"))
    }
}
```

Then declare the dependency in your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.nl8526.opuix:opuix:0.1.5")
}
```

### Option 2: GitHub Packages

Add the repository to `settings.gradle.kts` and authenticate with your GitHub token:

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/ShintoKosei/Opuix")
    credentials {
        username = providers.gradleProperty("gpr.user").orElse(System.getenv("GITHUB_ACTOR")).orNull
        password = providers.gradleProperty("gpr.key").orElse(System.getenv("GITHUB_TOKEN")).orNull
    }
}
```

### Option 3: Local Maven Repository

```bash
./gradlew :opuix:publishToMavenLocal
```

## Minimal Example

```kotlin
@Composable
fun App() {
    var darkTheme by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) }
    var prompt by remember { mutableStateOf("") }

    OpuixTheme(darkTheme = darkTheme) {
        RaisedSheetScaffold(
            topBar = {
                ChromeTopBar(
                    title = "Opuix",
                    largeTitle = true,
                )
            },
            bottomBar = {
                NavigationBar(
                    items = listOf(
                        NavigationBarItem("Chat", OpuixIcons.Chat, OpuixIcons.ChatFilled),
                        NavigationBarItem("Projects", OpuixIcons.Folder, OpuixIcons.FolderFilled),
                        NavigationBarItem("Code", OpuixIcons.Code, OpuixIcons.CodeFilled),
                        NavigationBarItem("Artifacts", OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
                    ),
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it },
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
            // Screen content respecting overlay + navigation insets
        }
    }
}
```

## Running the Showcase Gallery

### Prebuilt Release Artifacts (`v0.1.5`)

| Platform / Target | Release Asset | Notes |
| :--- | :--- | :--- |
| **Android (`arm64-v8a`)** | `opuix-v0.1.5-android-arm64-v8a.apk` | Recommended for modern 64-bit ARM devices (`versionCode` `64`) |
| **Android (`armeabi-v7a`)** | `opuix-v0.1.5-android-armeabi-v7a.apk` | 32-bit ARM Android devices (`versionCode` `61`) |
| **Android (`x86_64`)** | `opuix-v0.1.5-android-x86_64.apk` | 64-bit x86 emulators & Chromebooks (`versionCode` `63`) |
| **Android (`x86`)** | `opuix-v0.1.5-android-x86.apk` | 32-bit x86 emulators & legacy devices (`versionCode` `62`) |
| **Android (`universal`)** | `opuix-v0.1.5-android-universal.apk` | Universal multi-ABI fallback APK (`versionCode` `60`) |
| **iOS (`arm64`)** | `opuix-v0.1.5-ios-arm64-nosign.ipa` | Ad-hoc signed sideload IPA (AltStore / SideStore / Sideloadly / Feather / TrollStore); built zero-secret on `ubuntu-24.04` via `macos-cross-action@v1` (`enable-ios`, `package-ipa`, `verify`) & boot-verified on headless iOS `27.2.1` |
| **Windows (`x64`)** | `opuix-v0.1.5-windows-x64.jar` | Slim runnable Fat JAR (`java -jar`, requires JDK 17+) |
| **Linux (`x64`)** | `opuix-v0.1.5-linux-x64.jar` | Slim runnable Fat JAR (`java -jar`, requires JDK 17+) |
| **macOS (`arm64`)** | `opuix-v0.1.5-macos-arm64.dmg` | Native Kotlin/Native Apple Silicon app (`< 15 MiB`, zero JVM required) |
| **Web (`wasmJs`)** | `opuix-v0.1.5-web-demo.zip` | Static WebAssembly browser demo bundle |
| **Library (Maven)** | `opuix-v0.1.5-maven-repo.zip` | Offline Maven repository (`android`, `iosArm64`, `desktop`, `macosArm64`, `wasmJs`) |

```bash
# Windows x64 slim runnable Fat JAR (requires JDK 17+)
java -jar opuix-v0.1.5-windows-x64.jar

# Linux x64 slim runnable Fat JAR (requires JDK 17+)
java -jar opuix-v0.1.5-linux-x64.jar

# macOS Apple Silicon (arm64): mount opuix-v0.1.5-macos-arm64.dmg (native binary, zero JVM required)
```

### Building from Source

```bash
# Desktop JVM (1280x800 responsive shell)
./gradlew :gallery:run

# Android Debug APK
./gradlew :androidApp:assembleDebug

# macOS Apple Silicon (macosArm64) compilation
./gradlew :opuix:compileKotlinMacosArm64 :gallery:compileKotlinMacosArm64

# WebAssembly Browser Demo
./gradlew :gallery:wasmJsBrowserDistribution
```
