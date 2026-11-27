plugins {
    id("com.android.application")
}

android {
    namespace = "com.indexai.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.indexai.app"
        minSdk = 23
        targetSdk = 35
        // 与原始 APK 的 1.0.2 / 66 对齐（宿主重建版多一位，便于区分）
        versionCode = 67
        versionName = "1.0.2-host"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        noCompress += "html"
    }
}

// 没有第三方依赖：宿主只用 android.webkit.WebView 与 android.app.Activity
