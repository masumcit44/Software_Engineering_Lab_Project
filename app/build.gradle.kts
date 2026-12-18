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
        versionCode = 1
        versionName = "0.1"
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
}
