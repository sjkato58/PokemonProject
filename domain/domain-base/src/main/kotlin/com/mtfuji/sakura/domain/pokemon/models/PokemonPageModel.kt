package com.mtfuji.sakura.domain.pokemon.models

/** @property nextOffset offset of the following page, or null when this is the last one. */
data class PokemonPageModel(
    val pokemon: List<PokemonModel>,
    val nextOffset: Int?,
)
