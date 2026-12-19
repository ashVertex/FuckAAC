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
        versionName = "1.0"
    }
    // La firma de la versión publicada viene del entorno (GitHub Actions); sin ella, se compila sin firmar.
    val keystore = System.getenv("FUCKAAC_KEYSTORE")
    if (keystore != null) {
        signingConfigs.create("release") {
            storeFile = file(keystore)
            storePassword = System.getenv("FUCKAAC_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("FUCKAAC_KEY_ALIAS")
            keyPassword = System.getenv("FUCKAAC_KEY_PASSWORD")
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
