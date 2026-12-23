plugins {
    id("pokemon.kotlinx-serialization")
}

dependencies {
    add("implementation", catalog.library("ktor-client-core"))
    add("implementation", catalog.library("ktor-client-okhttp"))
    add("implementation", catalog.library("ktor-client-content-negotiation"))
    add("implementation", catalog.library("ktor-serialization-kotlinx-json"))
    add("testImplementation", catalog.library("ktor-client-mock"))
}
