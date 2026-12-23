plugins {
    id("pokemon.android-library")
    id("pokemon.koin")
    id("pokemon.ktor")
}

android {
    namespace = "com.mtfuji.sakura.core.network"
}

dependencies {
    // Part of this module's public API: safeGet extends HttpClient and returns Result<T, DataError.Network>.
    api(libs.ktor.client.core)
    api(projects.domain.domainBase)
}
