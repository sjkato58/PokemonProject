plugins {
    id("com.android.application")
    id("pokemon.detekt")
}

android {
    compileSdk = catalog.version("androidCompileSdk").toInt()

    defaultConfig {
        minSdk = catalog.version("androidMinSdk").toInt()
        targetSdk = catalog.version("androidTargetSdk").toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        val javaVersion = JavaVersion.toVersion(catalog.version("projectJvmTarget"))
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
}
