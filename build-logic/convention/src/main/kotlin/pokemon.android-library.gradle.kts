plugins {
    id("com.android.library")
    id("pokemon.detekt")
    id("pokemon.unit-test")
}

android {
    compileSdk = catalog.version("androidCompileSdk").toInt()

    defaultConfig {
        minSdk = catalog.version("androidMinSdk").toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    lint {
        configureProjectLint()
    }

    compileOptions {
        val javaVersion = JavaVersion.toVersion(catalog.version("projectJvmTarget"))
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
}
