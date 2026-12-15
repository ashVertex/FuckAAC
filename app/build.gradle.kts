plugins {
    id("com.android.application")
}

android {
    namespace = "app.fuckaac"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.fuckaac"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
