plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.shivapanchakshara.odia"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.shivapanchakshara.odia"
        minSdk = 24
        targetSdk = 36
        versionCode = 5
        versionName = "1.1.1"
    }

    // A fixed key for sideloaded builds, so a new APK installs as an update over
    // the previous one instead of failing with "app not installed". This is a
    // sideloading key, NOT a Play key: generate your own before publishing.
    signingConfigs {
        create("sideload") {
            storeFile = file("shiva-sideload.jks")
            storePassword = "shivastotram"
            keyAlias = "shiva"
            keyPassword = "shivastotram"
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
    }

    buildFeatures {
        compose = true
    }

    // The mp3 must stay uncompressed so MediaPlayer can open it straight from
    // assets with openFd() instead of us copying 23 MB into cache.
    androidResources {
        noCompress += "mp3"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("sideload")
        }
        release {
            // CI releases are signed with the same sideloading key so that each
            // build installs over the last one. Replace with your own key for Play.
            signingConfig = signingConfigs.getByName("sideload")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")

    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
