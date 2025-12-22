plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.shitalhandloom"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.shitalhandloom"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
}
val firebase_bom_version = "34.6.0" // NOTE: This variable is now unused, but kept for context.

// In your app/build.gradle.kts

dependencies {

    // --- 1. AndroidX & Compose Dependencies (Using libs.versions.toml variables) ---

    // Core AndroidX (General utility and app compatibility)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.appcompat)

    implementation("com.google.firebase:firebase-auth")
    // Activity KTX (REQUIRED for registerForActivityResult in non-Compose code)
    implementation("androidx.activity:activity-ktx:1.8.2")

    // Fragment KTX (REQUIRED for registerForActivityResult in Fragments)
    implementation("androidx.fragment:fragment-ktx:1.6.2")

    // icons
    implementation("androidx.compose.material:material-icons-extended:1.7.6")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // --- 2. Jetpack Compose & UI ---
    implementation(platform(libs.androidx.compose.bom))

    // Standard Compose UI components
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3) // Compose Material 3

    // Coil (Image loading for Compose)
    implementation("io.coil-kt:coil-compose:2.5.0")

    // --- 3. Credentials & Google Services ---
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    // --- 4. Views/XML Material Components ---
    implementation(libs.material)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.androidx.activity)
    implementation(libs.material3)


    // --- 5. Testing ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.tooling.preview)
    debugImplementation(libs.androidx.ui.test.manifest)
}