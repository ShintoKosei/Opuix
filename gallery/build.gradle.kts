import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJLinkTask
import org.jetbrains.compose.desktop.application.tasks.AbstractProguardTask
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.wasm.binaryen.BinaryenExec
import java.io.File
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

val desktopPackageVersion: String = providers.gradleProperty("desktopPackageVersion").orElse("1.1.1").get()

kotlin {
    android {
        namespace = "com.nl8526.opuix.gallery.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 26
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("opuixDemo")
        browser {
            commonWebpackConfig {
                outputFileName = "opuix-demo.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":opuix"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
            implementation(libs.compose.ui)
        }
        named("desktopMain") {
            dependencies {
                implementation(libs.compose.foundation)
            }
        }
        named("wasmJsMain") {
            resources.srcDir("../opuix/src/wasmJsMain/resources")
        }
    }
}

composeCompiler {
    includeSourceInformation.set(false)
    includeTraceMarkers.set(false)
}

compose.desktop {
    application {
        mainClass = "com.nl8526.opuix.gallery.MainKt"
        buildTypes.release.proguard {
            version.set("7.10.0")
            isEnabled.set(true)
            optimize.set(false)
            obfuscate.set(true)
            configurationFiles.from(project.file("proguard-desktop.pro"))
        }
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Dmg, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "OpuixGallery"
            packageVersion = desktopPackageVersion
            description = "Interactive showcase gallery for the Opuix Compose Multiplatform UI component library."
            vendor = "ShintoKosei"
            modules("jdk.unsupported")
            macOS {
                bundleID = "com.nl8526.opuix.gallery"
                iconFile.set(project.file("icons/OpuixGallery.icns"))
            }
        }
    }
}

tasks.withType<AbstractJLinkTask>().configureEach {
    freeArgs.add("--compress=zip-9")
}

tasks.withType<AbstractProguardTask>().configureEach {
    doLast {
        val osName = System.getProperty("os.name").lowercase()
        val osArch = System.getProperty("os.arch").lowercase()

        val jnaTarget = when {
            osName.contains("linux") && (osArch == "x86_64" || osArch == "amd64") -> "linux-x86-64"
            osName.contains("linux") && (osArch == "aarch64" || osArch == "arm64") -> "linux-aarch64"
            osName.contains("windows") && (osArch == "x86_64" || osArch == "amd64") -> "win32-x86-64"
            osName.contains("windows") && (osArch == "aarch64" || osArch == "arm64") -> "win32-aarch64"
            osName.contains("mac") && (osArch == "x86_64" || osArch == "amd64") -> "darwin-x86-64"
            osName.contains("mac") && (osArch == "aarch64" || osArch == "arm64") -> "darwin-aarch64"
            else -> null
        }
        val skikoTarget = when {
            osName.contains("linux") && (osArch == "x86_64" || osArch == "amd64") -> "linux-x64"
            osName.contains("linux") && (osArch == "aarch64" || osArch == "arm64") -> "linux-arm64"
            osName.contains("windows") && (osArch == "x86_64" || osArch == "amd64") -> "windows-x64"
            osName.contains("windows") && (osArch == "aarch64" || osArch == "arm64") -> "windows-arm64"
            osName.contains("mac") && (osArch == "x86_64" || osArch == "amd64") -> "macos-x64"
            osName.contains("mac") && (osArch == "aarch64" || osArch == "arm64") -> "macos-arm64"
            else -> null
        }
        val isWindows = osName.contains("windows")
        val nativeExts = listOf(".so", ".dll", ".dylib", ".a")
        val keepNativeExt = when {
            isWindows -> ".dll"
            osName.contains("mac") -> ".dylib"
            osName.contains("linux") -> ".so"
            else -> null
        }

        destinationDir.asFile.get().listFiles()?.filter { it.extension == "jar" }?.forEach { jarFile ->
            val tempFile = File(jarFile.parentFile, jarFile.name + ".tmp")
            ZipFile(jarFile).use { zipIn ->
                ZipOutputStream(tempFile.outputStream().buffered()).use { zipOut ->
                    zipOut.setLevel(Deflater.BEST_COMPRESSION)
                    val entries = zipIn.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        val name = entry.name
                        val isKotlinMeta = name.endsWith(".kotlin_builtins") ||
                            (name.startsWith("META-INF/") && name.endsWith(".kotlin_module"))
                        val isNative = nativeExts.any { name.endsWith(it) }
                        val isForeignExt = isNative && keepNativeExt != null && !name.endsWith(keepNativeExt)
                        val isForeignJna = isNative && jnaTarget != null &&
                            name.startsWith("com/sun/jna/") && !name.contains(jnaTarget)
                        val isForeignSkiko = skikoTarget != null &&
                            name.contains("skiko-") &&
                            (name.contains("windows-") || name.contains("linux-") || name.contains("macos-")) &&
                            !name.contains(skikoTarget)
                        val isUnusedIcu = !isWindows && name == "icudtl.dat"
                        if (isKotlinMeta || isForeignExt || isForeignJna || isForeignSkiko || isUnusedIcu) {
                            continue
                        }
                        val outEntry = ZipEntry(name).apply {
                            time = entry.time
                        }
                        zipOut.putNextEntry(outEntry)
                        if (!entry.isDirectory) {
                            zipIn.getInputStream(entry).copyTo(zipOut)
                        }
                        zipOut.closeEntry()
                    }
                }
            }
            jarFile.delete()
            tempFile.renameTo(jarFile)
        }
    }
}

// Local dev uses fast -O1; CI/release passes -PwasmOptLevel=z for compact -Oz + stripped output.
val wasmOptLevel: String = providers.gradleProperty("wasmOptLevel").orElse("1").get()
tasks.withType<BinaryenExec>().configureEach {
    val baseFlags = listOf(
        "--enable-gc",
        "--enable-reference-types",
        "--enable-exception-handling",
        "--enable-bulk-memory",
        "--enable-nontrapping-float-to-int",
        "--closed-world",
        "--traps-never-happen",
    )
    binaryenArguments.set(
        if (wasmOptLevel == "z") {
            baseFlags + listOf("--inline-functions-with-loops", "--fast-math", "--strip-debug", "--strip-producers", "-Oz")
        } else {
            baseFlags + listOf("-O1")
        },
    )
}

tasks.matching { it.name == "wasmJsBrowserDistribution" }.configureEach {
    doLast {
        val distDir = layout.buildDirectory.dir("dist/wasmJs/productionExecutable").get().asFile
        if (distDir.isDirectory) {
            distDir.walkTopDown().filter { it.isFile && it.extension == "map" }.forEach { it.delete() }
        }
    }
}

val macosStageFast: Boolean = providers.gradleProperty("macosStageFast").orNull?.toBoolean() ?: false
val macosStageDir = layout.buildDirectory.dir("macos-linux-stage")

tasks.register("stageMacosArm64AppJars") {
    group = "compose desktop"
    description = "Stages Desktop app JARs + intact skiko-awt-runtime-macos-arm64 JAR for Linux -> macOS cross-packaging."

    inputs.property("macosStageFast", macosStageFast)
    inputs.property("desktopPackageVersion", desktopPackageVersion)

    if (macosStageFast) {
        dependsOn("desktopJar")
        inputs.files(tasks.named("desktopJar"), configurations.named("desktopRuntimeClasspath"))
    } else {
        dependsOn("proguardReleaseJars")
        inputs.files(tasks.named("proguardReleaseJars"))
    }

    outputs.dir(macosStageDir)

    doLast {
        val stageRoot = macosStageDir.get().asFile
        val appDir = File(stageRoot, "app")
        if (stageRoot.exists()) {
            stageRoot.deleteRecursively()
        }
        appDir.mkdirs()

        val desktopRuntime = configurations.named("desktopRuntimeClasspath").get()
        val skikoVersion = desktopRuntime.resolvedConfiguration.resolvedArtifacts
            .firstOrNull { artifact ->
                val id = artifact.moduleVersion.id
                id.group == "org.jetbrains.skiko" &&
                    (id.name == "skiko-awt" || id.name.startsWith("skiko-awt-runtime-"))
            }?.moduleVersion?.id?.version
            ?: error("Unable to resolve org.jetbrains.skiko version from desktopRuntimeClasspath")

        val macosSkikoDep = dependencies.create("org.jetbrains.skiko:skiko-awt-runtime-macos-arm64:$skikoVersion")
        val macosSkikoJar = configurations.detachedConfiguration(macosSkikoDep).apply {
            isTransitive = false
        }.singleFile

        fun isExcludedSkikoRuntime(fileName: String): Boolean =
            fileName.startsWith("skiko-awt-runtime-all") ||
                fileName.startsWith("skiko-awt-runtime-linux-") ||
                fileName.startsWith("skiko-awt-runtime-windows-") ||
                fileName.startsWith("skiko-awt-runtime-macos-x64") ||
                fileName.startsWith("skiko-awt-runtime-macos-arm64")

        val sourceJars: List<File> = if (macosStageFast) {
            val jarTask = tasks.named("desktopJar", org.gradle.jvm.tasks.Jar::class.java).get()
            buildList {
                add(jarTask.archiveFile.get().asFile)
                addAll(desktopRuntime.resolve().filter { it.isFile && it.extension == "jar" })
            }
        } else {
            val pgTask = tasks.named("proguardReleaseJars", AbstractProguardTask::class.java).get()
            pgTask.destinationDir.get().asFile
                .listFiles()
                ?.filter { it.isFile && it.extension == "jar" }
                .orEmpty()
        }

        sourceJars
            .filter { !isExcludedSkikoRuntime(it.name) }
            .forEach { jar ->
                jar.copyTo(File(appDir, jar.name), overwrite = true)
            }

        // Copy JetBrains' pre-signed skiko-awt-runtime-macos-arm64 JAR 100% intact (byte-for-byte).
        macosSkikoJar.copyTo(File(appDir, macosSkikoJar.name), overwrite = true)

        val metadataJson = """
            |{
            |  "appName": "OpuixGallery",
            |  "displayName": "Opuix Gallery",
            |  "bundleId": "com.nl8526.opuix.gallery",
            |  "packageVersion": "$desktopPackageVersion",
            |  "mainClass": "com.nl8526.opuix.gallery.MainKt",
            |  "skikoVersion": "$skikoVersion",
            |  "javaToolchain": 21
            |}
            |
        """.trimMargin()
        File(stageRoot, "metadata.json").writeText(metadataJson, Charsets.UTF_8)
    }
}
