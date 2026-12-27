import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    `maven-publish`
}

val opuixVersion: String = providers.gradleProperty("opuixVersion").orElse("0.1.5").get()

group = "com.nl8526.opuix"
version = opuixVersion

kotlin {
    withSourcesJar(true)

    android {
        namespace = "com.nl8526.opuix"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 26
        androidResources.enable = true
        optimization {
            consumerKeepRules.publish = true
            consumerKeepRules.files.add(project.file("consumer-rules.pro"))
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    macosArm64()

    iosArm64()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.animation)
            api(libs.compose.ui)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
        }
    }
}

composeCompiler {
    stabilityConfigurationFiles.add(layout.projectDirectory.file("stability_config.conf"))
    includeSourceInformation.set(false)
    includeTraceMarkers.set(false)
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("Opuix")
            description.set(
                "Editorial warm-paper Compose Multiplatform UI component library with dual-axis variable typography, OKLCH Monet dynamic palettes, and calibrated spring physics.",
            )
            url.set("https://github.com/ShintoKosei/Opuix")
            licenses {
                license {
                    name.set("The Apache License, Version 2.0")
                    url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                }
            }
            developers {
                developer {
                    id.set("ShintoKosei")
                    name.set("ShintoKosei")
                    url.set("https://github.com/ShintoKosei")
                }
            }
            scm {
                url.set("https://github.com/ShintoKosei/Opuix")
                connection.set("scm:git:https://github.com/ShintoKosei/Opuix.git")
                developerConnection.set("scm:git:ssh://git@github.com/ShintoKosei/Opuix.git")
            }
        }
    }
    repositories {
        maven {
            name = "localStaging"
            url = uri(rootProject.layout.buildDirectory.dir("maven-repo"))
        }
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/ShintoKosei/Opuix")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
