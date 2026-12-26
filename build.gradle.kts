plugins {
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
}

subprojects {
    // CMP 1.12+/1.13 checkComposeUiTestConfigurationFor* false-positives on Skiko dependencies (CMP-4906).
    tasks.matching { it.name.startsWith("checkComposeUiTestConfigurationFor") }.configureEach {
        enabled = false
    }
}
