plugins {
    id("pokemon.domain-module")
    id("pokemon.koin")
}

dependencies {
    implementation(projects.domain.domainBase)
    testImplementation(projects.domain.domainTest)
}
