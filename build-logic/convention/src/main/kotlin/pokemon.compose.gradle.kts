// Apply after an Android plugin.
plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    val bom = platform(catalog.library("androidx-compose-bom"))
    add("implementation", bom)
    add("implementation", catalog.library("androidx-compose-ui"))
    add("implementation", catalog.library("androidx-compose-ui-graphics"))
    add("implementation", catalog.library("androidx-compose-ui-tooling-preview"))
    add("implementation", catalog.library("androidx-compose-material3"))
    add("debugImplementation", bom)
    add("debugImplementation", catalog.library("androidx-compose-ui-tooling"))
}
