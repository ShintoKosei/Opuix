# Getting Started

Opuix targets **Android**, **Desktop JVM** (Windows, macOS, Linux), and **WebAssembly** (`wasmJs`) from a single Kotlin Multiplatform codebase.

## Requirements

- **Kotlin**: `2.1.10+`
- **Compose Multiplatform**: `1.7.3+`
- **Android**: `minSdk 26`, `compileSdk 35`, JDK 17+
- **Desktop / Web**: JDK 17+ (CI uses Zulu JDK 21)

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
    implementation("com.nl8526.opuix:opuix:0.1.0")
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

```bash
# Desktop JVM (1280x800 responsive shell)
./gradlew :gallery:run

# Android Debug APK
./gradlew :gallery:assembleDebug

# WebAssembly Browser Demo
./gradlew :gallery:wasmJsBrowserDistribution
```
