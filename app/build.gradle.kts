plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.google.services)
}

android {

    // Application namespace
    namespace = "com.example.basketbuddy"

    // Android SDK used to compile the application
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    // Default application configuration
    defaultConfig {

        applicationId = "com.example.basketbuddy"

        // Minimum supported Android version
        minSdk = 34

        // Target Android version
        targetSdk = 36

        // Application version information
        versionCode = 1
        versionName = "1.0"

        // Android instrumentation test runner
        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    // Application build configurations
    buildTypes {

        release {

            // Disable code minification
            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    // Java compatibility
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Enable Jetpack Compose
    buildFeatures {
        compose = true
    }
}

// Configure Room database schema exports
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {

    // Core Android dependencies
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Jetpack Compose dependencies
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Room database dependencies
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)

    // Room database code generation
    ksp(libs.androidx.room.compiler)

    // ViewModel dependencies
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    // Lifecycle-aware state management
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Unit testing dependencies
    testImplementation(libs.junit)

    // Android instrumentation testing
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Room database testing
    androidTestImplementation(libs.androidx.room.testing)

    // Compose UI testing
    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    // Debugging and UI previews
    debugImplementation(libs.androidx.compose.ui.tooling)

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    // Firebase dependencies
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

}