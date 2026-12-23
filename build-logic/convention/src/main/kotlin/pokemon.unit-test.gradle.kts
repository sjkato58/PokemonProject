// JUnit5 unit tests. Apply after an Android or Kotlin plugin has created the test configurations.
dependencies {
    add("testImplementation", platform(catalog.library("junit5-bom")))
    add("testImplementation", catalog.library("junit5-jupiter"))
    add("testRuntimeOnly", catalog.library("junit5-platform-launcher"))
    add("testImplementation", catalog.library("kotlinx-coroutines-test"))
    add("testImplementation", catalog.library("assertk"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
