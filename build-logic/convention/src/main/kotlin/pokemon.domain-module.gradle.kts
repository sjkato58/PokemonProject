import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure Kotlin module with no Android dependencies. Also used by :data:data-base and :data:data-test.
plugins {
    id("org.jetbrains.kotlin.jvm")
    id("pokemon.detekt")
    id("pokemon.unit-test")
}

java {
    val javaVersion = JavaVersion.toVersion(catalog.version("projectJvmTarget"))
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(catalog.version("projectJvmTarget")))
    }
}
