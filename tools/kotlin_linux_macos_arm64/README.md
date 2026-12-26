<!-- SPDX-License-Identifier: Apache-2.0 -->
# Kotlin/Native Linux -> Apple Silicon macOS (`macos_arm64`) Overlay

Project-agnostic tooling to compile and cross-link Kotlin/Native `macos_arm64` binaries directly on
Linux (`linux_x64`) using pinned upstream JetBrains Kotlin 2.5.0 distributions, an Apple `MacOSX.sdk`
with Command Line Tools Swift/Clang resources, and LLVM 18 Darwin tools (`ld64.lld`,
`llvm-libtool-darwin`, `llvm-strip`, `dsymutil`).

> Strictly targets Apple Silicon (`macos_arm64`) alongside iOS targets (`ios_arm64`,
> `ios_simulator_arm64`, `ios_x64`). Kotlin 2.5.0 supports Apple Silicon macOS only.

## How It Works

1. **`scripts/build_fast.py` + `patch-compiler/compile.py`**: Downloads and SHA-256-verifies the three
   upstream Kotlin 2.5.0 `native/utils` sources (`HostManager.kt`, `Apple.kt`, `ClangArgs.kt`), applies
   `kotlin-2.5.0.patch` and `xtool-libclang.patch` with zero-fuzz matching, and compiles
   `patched-utils.jar` against SHA-256-pinned Kotlin 2.5.0 release JARs.
2. **`scripts/prepare.py` + `scripts/overlay.py`**: Downloads and SHA-256-verifies the Kotlin/Native
   `linux-x86_64` host distribution and overlays `macos_arm64` target klibs from the `macos-aarch64`
   distribution, patches `kotlin-native-utils` and `kotlin-compiler-embeddable` after `javap -protected -s`
   JVM ABI verification, and writes an idempotent `# darwinkit ...` target block into
   `kn/konan/konan.properties` (`osVersionMin.macos_arm64=<min-macos>`).
3. **`scripts/toolchain.py` + `scripts/ld_wrapper.py`**: Builds `<work>/apple-toolchain` wrapping
   `ld64.lld` to rewrite hardcoded Xcode/CLT search paths and append Swift library search directories.
4. **`setup_linux_macos_overlay.py`**: Cache-aware CLI entrypoint that stages `<work>/apple-usr/lib/{swift,clang}`,
   runs `toolchain.py`, refreshes `konan.properties` on warm cache hits, and stores `.tar.gz` downloads
   in `--archive-cache-dir` (outside `<work>`) on cold misses.
5. **`scripts/native_tool.py` + `scripts/repos.init.gradle`**: Invokes `./gradlew` with the local
   patched Maven overlay repository and `-Pkotlin.native.home=<work>/kn`.

## Usage

### 1. Provision or Refresh the Overlay

```bash
python3 tools/kotlin_linux_macos_arm64/setup_linux_macos_overlay.py \
  --work-dir "$HOME/.cache/kn-linux-macos-2.5.0" \
  --kotlin-version 2.5.0 \
  --target macos_arm64 \
  --sdkroot "$MACOSX_SDKROOT" \
  --clt-swift-dir "$RUNNER_TEMP/ios-on-linux-sdks/clt-swift" \
  --llvm-home /usr \
  --min-macos 13.0 \
  --archive-cache-dir "$RUNNER_TEMP/kn-release-archives" \
  --write-env "$GITHUB_ENV"
```

Every CLI flag also supports an environment-variable fallback:

| Flag | Environment Fallback | Default |
| --- | --- | --- |
| `--work-dir` | `XTOOL_WORK` | *(required)* |
| `--kotlin-version` | `KOTLIN_VERSION` | `2.5.0` |
| `--target` | `XTOOL_KONAN_TARGETS` / `XTOOL_KONAN_TARGET` | `macos_arm64` |
| `--sdkroot` | `MACOSX_SDKROOT` / `SDKROOT` / `XTOOL_APPLE_SDKROOT` | auto-resolved |
| `--clt-swift-dir` | `CLT_SWIFT_DIR` / `SWIFT_RESOURCE_DIR_MACOS` | `<sdkroot>/../clt-swift` |
| `--llvm-home` | `LLVM_HOME` | `/usr/lib/llvm-18` or `/usr` |
| `--min-macos` | `MACOS_MIN` / `MACOSX_DEPLOYMENT_TARGET` | `13.0` |
| `--archive-cache-dir` | `KOTLIN_RELEASE_ARCHIVES` | `<tmp>/kn-release-archives-<ver>` |

### 2. Link a `macosArm64()` Gradle Binary

```bash
python3 tools/kotlin_linux_macos_arm64/scripts/native_tool.py gradle \
  ./gradlew :app:linkReleaseExecutableMacosArm64 --stacktrace
```

### 3. Verify Mach-O Deployment Target Directly

```bash
python3 tools/kotlin_linux_macos_arm64/scripts/macho.py \
  app/build/bin/macosArm64/releaseExecutable/MyApp.kexe 1 2 --arch arm64 --macos-min 13.0
```

## License & Attribution

Licensed under the Apache License, Version 2.0. Derived from and compatible with upstream
`ios-linux/darwinkit` (`integrations/kotlin-linux-apple`, Apache-2.0) and patches JetBrains Kotlin
`native/utils` sources (Apache-2.0).
