import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

val opuixVersion: String = providers.gradleProperty("opuixVersion").orElse("0.1.1").get()

dependencies {
    implementation(project(":gallery"))
    implementation(project(":opuix"))
    implementation(libs.androidx.activity.compose)
}

composeCompiler {
    includeSourceInformation.set(false)
    includeTraceMarkers.set(false)
}

android {
    namespace = "com.nl8526.opuix.gallery"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.nl8526.opuix.gallery"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = opuixVersion
    }

    androidResources {
        localeFilters += listOf("en", "zh")
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a")
            isUniversalApk = true
        }
    }

    val keystoreProperties = Properties().apply {
        val file = rootProject.file("keystore.properties")
        if (file.isFile) file.inputStream().use(::load)
    }
    val envStorePath = System.getenv("KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
    val releaseStorePath = envStorePath ?: keystoreProperties.getProperty("storeFile")
    val resolvedStoreFile = releaseStorePath?.takeIf { it.isNotBlank() }?.let { path ->
        val direct = file(path)
        if (direct.isFile) direct else rootProject.file(path)
    }
    val hasReleaseSigning = resolvedStoreFile != null && resolvedStoreFile.isFile

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = resolvedStoreFile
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
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            excludes += setOf(
                "kotlin/**",
                "**/*.kotlin_builtins",
                "META-INF/*.kotlin_module",
                "META-INF/androidx/**",
                "META-INF/androidx.*",
                "META-INF/com.android.tools/**",
                "META-INF/proguard/**",
                "META-INF/services/**",
                "DebugProbesKt.bin",
                "META-INF/*.version",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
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
            vcsInfo.include = false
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

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.packaging.resources.excludes.add("**")
    }
}
