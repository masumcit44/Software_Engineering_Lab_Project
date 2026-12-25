plugins {
    id("com.android.application")
}

android {
    namespace = "com.eu.agroleaf"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.eu.agroleaf"
        minSdk = 24          // Android 7.0 and newer
        targetSdk = 34       // 34 keeps the normal status bar (35+ forces edge-to-edge drawing)
        versionCode = 2      // a whole number that must go up with every release
        versionName = "1.0"  // the version people see

        // Keep only the phone CPU types (ARM). x86 libraries are for emulators and make the APK much bigger.
        // Note: an x86 emulator image can no longer run this build; use a real phone or an ARM image.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Basic Android screens (AppCompatActivity, Button, TextView ...)
    implementation("androidx.appcompat:appcompat:1.7.1")
    // Runs our AI model (agroleaf.onnx) on the phone
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")
    // Unit tests that run on the laptop (./gradlew testDebugUnitTest)
    testImplementation("junit:junit:4.13.2")
    // Real JSON parser for laptop tests (Android's own org.json is only a stub there)
    testImplementation("org.json:json:20240303")
}
