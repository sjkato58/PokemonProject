package com.mtfuji.sakura.domain.pokemon

import com.mtfuji.sakura.domain.pokemon.models.PokemonModel
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel

object PokemonDummyData {
    val bulbasaur = PokemonModel(id = 1, name = "bulbasaur", imageUrl = "https://example.com/1.png")
    val ivysaur = PokemonModel(id = 2, name = "ivysaur", imageUrl = "https://example.com/2.png")

    val firstPage = PokemonPageModel(pokemon = listOf(bulbasaur), nextOffset = 1)
    val lastPage = PokemonPageModel(pokemon = listOf(ivysaur), nextOffset = null)
}
