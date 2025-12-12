plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.nexoftcase.phonecontacts"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nexoftcase.phonecontacts"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core Android components
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation("com.airbnb.android:lottie-compose:6.1.0")

    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Jetpack Compose UI framework
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    //Google Fonts
    implementation("androidx.compose.ui:ui-text-google-fonts:1.10.0")

    // ViewModel integration for Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    // Extended Material icons (for UI elements like delete, edit icons)
    implementation("androidx.compose.material:material-icons-extended:1.6.0")

    // Navigation component for multi-screen flow
    implementation("androidx.navigation:navigation-compose:2.7.6")

    // Hilt navigation integration for Compose
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

    // Retrofit - REST API client for backend communication
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp - HTTP client with logging interceptor for debugging
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Room - Local database for caching contacts
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Hilt - Dependency injection framework for Clean Architecture
    implementation("com.google.dagger:hilt-android:2.48")
    ksp("com.google.dagger:hilt-compiler:2.48")

    // Coil - Image loading and caching library for contact photos
    implementation("io.coil-kt:coil-compose:2.5.0")

    // Lottie - Animation library for loading indicators
    implementation("com.airbnb.android:lottie-compose:6.3.0")

    // Accompanist - Runtime permissions handler for contacts access
    implementation("com.google.accompanist:accompanist-permissions:0.33.2-alpha")

    // Palette - Extracts dominant colors from images for shadow effects
    implementation("androidx.palette:palette-ktx:1.0.0")

    // Gson - JSON serialization/deserialization for API responses
    implementation("com.google.code.gson:gson:2.10.1")

    // Unit testing
    testImplementation(libs.junit)

    // Android instrumented testing
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Compose UI testing and debugging tools
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}