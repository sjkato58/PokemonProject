plugins {
    id("pokemon.android-application")
    id("pokemon.compose")
    id("pokemon.koin")
    id("pokemon.kotlinx-serialization")
}

android {
    namespace = "com.mtfuji.sakura"

    defaultConfig {
        applicationId = "com.mtfuji.sakura"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
}

dependencies {
    implementation(projects.core.network)
    implementation(projects.core.ui)
    implementation(projects.data.data)
    implementation(projects.domain.domain)
    implementation(projects.feature.home.ui)
    implementation(projects.feature.search.ui)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.koin.android)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
