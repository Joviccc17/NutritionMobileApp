import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Read signing credentials from local.properties (never committed to VCS).
// At defense: show this block and explain why credentials live outside the repo.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) load(f.inputStream())
}

android {
    namespace = "hr.algebra.androidfinal"
    compileSdk = 36

    defaultConfig {
        applicationId = "hr.algebra.androidfinal"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
    }

    // ── Signing ───────────────────────────────────────────────────────────────
    // I6 minimal — app signing keys.
    // storeFile is relative to the app/ module directory.
    // Credentials are read from local.properties so the keystore password is
    // never hardcoded in a file that goes into version control.
    signingConfigs {
        create("release") {
            storeFile     = file(localProps["KEYSTORE_PATH"] as? String ?: "release.keystore")
            storePassword = localProps["KEYSTORE_PASSWORD"] as? String ?: ""
            keyAlias      = localProps["KEY_ALIAS"]          as? String ?: ""
            keyPassword   = localProps["KEY_PASSWORD"]       as? String ?: ""
        }
    }

    // ── Build types ───────────────────────────────────────────────────────────
    buildTypes {
        debug {
            // Keep debug unobfuscated for easier development / Logcat reading.
            isMinifyEnabled = false
        }
        release {
            // I6 minimal — code obfuscation + resource shrinking via R8.
            // R8 replaces ProGuard as the default shrinker since AGP 3.4.
            // It inlines, removes dead code, and renames identifiers, then
            // applies the keep rules from proguard-android-optimize.txt +
            // our project-specific proguard-rules.pro.
            isMinifyEnabled   = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.livedata)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.swiperefreshlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}