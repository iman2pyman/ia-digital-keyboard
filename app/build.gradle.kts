plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.iadigital.keyboard"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.iadigital.keyboard"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }
}

dependencies {
    implementation("com.google.android.material:material:1.12.0")
}
