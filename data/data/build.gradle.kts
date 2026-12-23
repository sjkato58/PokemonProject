plugins {
    id("pokemon.android-library")
    id("pokemon.koin")
}

android {
    namespace = "com.mtfuji.sakura.data"
}

dependencies {
    implementation(projects.core.network)
    implementation(projects.data.dataBase)
    implementation(projects.domain.domainBase)
    testImplementation(projects.data.dataTest)
    testImplementation(libs.ktor.client.mock)
}
