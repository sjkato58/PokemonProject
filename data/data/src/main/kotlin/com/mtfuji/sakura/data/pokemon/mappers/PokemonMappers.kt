package com.mtfuji.sakura.data.pokemon.mappers

import com.mtfuji.sakura.data.pokemon.dto.PokemonListDto
import com.mtfuji.sakura.data.pokemon.dto.PokemonListItemDto
import com.mtfuji.sakura.domain.pokemon.models.PokemonModel
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel

private const val ARTWORK_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"

internal fun PokemonListDto.toPokemonPageModel(offset: Int): PokemonPageModel = PokemonPageModel(
    pokemon = results.mapNotNull { it.toPokemonModel() },
    nextOffset = if (next != null && results.isNotEmpty()) offset + results.size else null,
)

/** The list endpoint has no id field, so it is read from the end of the resource url. */
internal fun PokemonListItemDto.toPokemonModel(): PokemonModel? {
    val id = url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: return null
    return PokemonModel(id = id, name = name, imageUrl = "$ARTWORK_URL/$id.png")
}
