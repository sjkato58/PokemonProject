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

    lint {
        configureProjectLint()
        // Report on every module this app depends on, so :app:lintDebug covers the whole project.
        checkDependencies = true
    }

    compileOptions {
        val javaVersion = JavaVersion.toVersion(catalog.version("projectJvmTarget"))
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
}
