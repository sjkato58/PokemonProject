package com.mtfuji.sakura.data.pokemon.dto

import kotlinx.serialization.Serializable

/** Response of `GET /pokemon`. */
@Serializable
data class PokemonListDto(
    val count: Int,
    val next: String? = null,
    val results: List<PokemonListItemDto>,
)

@Serializable
data class PokemonListItemDto(
    val name: String,
    val url: String,
)
