package com.mtfuji.sakura.feature.home.ui.mappers

import com.mtfuji.sakura.domain.pokemon.models.PokemonModel
import com.mtfuji.sakura.feature.home.ui.models.PokemonUi
import java.util.Locale

internal fun PokemonModel.toPokemonUi(): PokemonUi = PokemonUi(
    id = id,
    name = name.split("-").joinToString(" ") { word ->
        word.replaceFirstChar { it.titlecase(Locale.ROOT) }
    },
    number = "#" + id.toString().padStart(4, '0'),
    imageUrl = imageUrl,
)
