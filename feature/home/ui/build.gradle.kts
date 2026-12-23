plugins {
    id("pokemon.android-feature")
}

android {
    namespace = "com.mtfuji.sakura.feature.home.ui"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
