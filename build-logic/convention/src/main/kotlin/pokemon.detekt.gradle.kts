import io.gitlab.arturbosch.detekt.Detekt

// Applied by the application, library and domain-module plugins, so every module is checked.
plugins {
    id("io.gitlab.arturbosch.detekt")
}

val configDir = rootProject.file("config/detekt")
val layer = path.split(":")[1]

detekt {
    buildUponDefaultConfig = true
    parallel = true
    // detekt skips androidTest by default.
    source.from("src/androidTest/kotlin", "src/androidTest/java")
    config.from(configDir.resolve("detekt.yml"))
    when (layer) {
        "domain", "data" -> config.from(configDir.resolve("layer-$layer.yml"))
        "feature" -> {
            // A new feature needs its own feature-<name>.yml; detekt fails if it is missing.
            val feature = path.split(":")[2]
            config.from(configDir.resolve("layer-feature.yml"), configDir.resolve("feature-$feature.yml"))
        }
    }
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = catalog.version("projectJvmTarget")
}

if (layer == "feature") {
    // A separate task because detekt 1.x allows only one ForbiddenImport setup per run.
    val detektScreens = tasks.register<Detekt>("detektScreens") {
        description = "Checks the rules that apply only to *Screen.kt files."
        group = "verification"
        setSource(files("src/main/kotlin", "src/main/java"))
        include("**/*Screen.kt")
        config.setFrom(configDir.resolve("screens.yml"))
        buildUponDefaultConfig = false
    }
    // finalizedBy, not dependsOn, so a failure in one does not hide findings from the other.
    tasks.named("detekt") { finalizedBy(detektScreens) }
}

dependencies {
    add("detektPlugins", catalog.library("compose-rules-detekt"))
}
