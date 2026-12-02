// Top-level build configuration for Basket Buddy

plugins {

    // Android application plugin
    alias(libs.plugins.android.application) apply false

    // Kotlin Compose compiler plugin
    alias(libs.plugins.kotlin.compose) apply false

    // Kotlin Symbol Processing plugin
    alias(libs.plugins.google.ksp) apply false
}