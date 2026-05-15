plugins {
    id("com.android.application")
}

android {
    compileSdk = 34
    namespace = "net.spiritkind.shlagbaum"
    defaultConfig {
        applicationId = "net.spiritkind.shlagbaum"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}