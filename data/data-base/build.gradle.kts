plugins {
    id("pokemon.domain-module")
    id("pokemon.kotlinx-serialization")
}

dependencies {
    // Source contracts expose the shared Result and DataError types.
    api(projects.domain.domainBase)
}
