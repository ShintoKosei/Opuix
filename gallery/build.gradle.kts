import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.binaryen.BinaryenExec
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

val opuixVersion: String = providers.gradleProperty("opuixVersion").orElse("0.1.0").get()
val desktopPackageVersion: String = providers.gradleProperty("desktopPackageVersion").orElse("1.0.0").get()

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        moduleName = "opuixDemo"
        browser {
            commonWebpackConfig {
                outputFileName = "opuix-demo.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":opuix"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.ui)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
        val wasmJsMain by getting {
            resources.srcDir("../opuix/src/wasmJsMain/resources")
        }
    }
}

android {
    namespace = "com.nl8526.opuix.gallery"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nl8526.opuix.gallery"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = opuixVersion
    }

    val keystoreProperties = Properties().apply {
        val file = rootProject.file("keystore.properties")
        if (file.isFile) file.inputStream().use(::load)
    }
    val envStorePath = System.getenv("KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
    val releaseStorePath = envStorePath ?: keystoreProperties.getProperty("storeFile")
    val hasReleaseSigning = !releaseStorePath.isNullOrBlank() && file(releaseStorePath).isFile

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStorePath!!)
                storePassword = System.getenv("KEYSTORE_PASS") ?: keystoreProperties.getProperty("storePassword")
                keyAlias = System.getenv("KEY_ALIAS") ?: keystoreProperties.getProperty("keyAlias")
                keyPassword = System.getenv("KEY_PASSWORD") ?: keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    val enableR8 = providers.gradleProperty("enableR8").orNull?.toBoolean() ?: true

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "DebugProbesKt.bin",
                "META-INF/*.version",
            )
        }
    }

    buildTypes {
        debug {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        release {
            isMinifyEnabled = enableR8
            isShrinkResources = enableR8
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-android.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.desktop {
    application {
        mainClass = "com.nl8526.opuix.gallery.MainKt"
        buildTypes.release.proguard {
            version.set("7.10.0")
            // shortcut: ProGuard Preverifier stalls >110s on large Compose methods; re-enable after splitting Gallery composables.
            isEnabled.set(false)
            optimize.set(false)
            obfuscate.set(false)
            configurationFiles.from(project.file("proguard-desktop.pro"))
        }
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Dmg, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "OpuixGallery"
            packageVersion = desktopPackageVersion
            description = "Interactive showcase gallery for the Opuix Compose Multiplatform UI component library."
            vendor = "ShintoKosei"
            modules("jdk.unsupported")
        }
    }
}

// Local dev uses fast -O1 (~20s, ~8.0 MB); CI/release passes -PwasmOptLevel=z for tighter -Oz output
// while skipping the multi-minute --gufa pass.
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
    binaryenArgs = if (wasmOptLevel == "z") {
        (baseFlags + listOf("--inline-functions-with-loops", "--fast-math", "-Oz")).toMutableList()
    } else {
        (baseFlags + listOf("-O1")).toMutableList()
    }
}
