
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.jarvis.gamingoptimizer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.jarvis.gamingoptimizer"
        minSdk = 23
        targetSdk = 32
        versionCode = 2
        versionName = "1.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.viewpager2:viewpager2:1.1.0")
}
