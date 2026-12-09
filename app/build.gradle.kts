plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.simplescreenlock.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.simplescreenlock.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            // Keep the release build small and simple. No minify, no extra rules.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        // BuildConfig gives the About dialog the app version name.
        buildConfig = true
    }

    // One APK that runs on both 32-bit and 64-bit phones (itel A50C is 32-bit).
    splits {
        abi {
            isEnable = false
        }
    }
}

dependencies {
    // Only free AndroidX libraries. No internet, analytics or ad libraries.
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}
