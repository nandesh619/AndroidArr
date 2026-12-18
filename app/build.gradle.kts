plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "org.androidarr"
    compileSdk = 35
    defaultConfig {
        applicationId = "org.androidarr"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.1.1-spike"
    }
    flavorDimensions += "executionPolicy"
    productFlavors {
        create("modern") {
            dimension = "executionPolicy"
            targetSdk = 35
            applicationIdSuffix = ".modern"
            versionNameSuffix = "-modern"
        }
        create("legacy28") {
            dimension = "executionPolicy"
            targetSdk = 28
            applicationIdSuffix = ".legacy28"
            versionNameSuffix = "-legacy28"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
