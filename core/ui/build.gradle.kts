plugins {
    id("pokemon.android-library")
    id("pokemon.compose")
}

android {
    namespace = "com.mtfuji.sakura.core.ui"
}

dependencies {
    implementation(projects.domain.domainBase)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
