plugins {
    id("pokemon.android-library")
    id("pokemon.compose")
    id("pokemon.koin")
    id("pokemon.kotlinx-serialization")
}

dependencies {
    add("implementation", project(":domain:domain-base"))
    add("implementation", project(":core:ui"))

    add("implementation", catalog.library("androidx-lifecycle-runtime-compose"))
    add("implementation", catalog.library("androidx-lifecycle-viewmodel-compose"))
    add("implementation", catalog.library("androidx-navigation-compose"))
    add("implementation", catalog.library("koin-compose-viewmodel"))

    add("testImplementation", project(":domain:domain-test"))

    add("androidTestImplementation", platform(catalog.library("androidx-compose-bom")))
    add("androidTestImplementation", catalog.library("androidx-compose-ui-test-junit4"))
    add("androidTestImplementation", catalog.library("androidx-junit"))
    add("androidTestImplementation", catalog.library("androidx-espresso-core"))
    add("debugImplementation", catalog.library("androidx-compose-ui-test-manifest"))
}
