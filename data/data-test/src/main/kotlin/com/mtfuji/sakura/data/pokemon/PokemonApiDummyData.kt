package com.mtfuji.sakura.data.pokemon

import com.mtfuji.sakura.data.pokemon.dto.PokemonListDto
import com.mtfuji.sakura.data.pokemon.dto.PokemonListItemDto

object PokemonApiDummyData {
    val bulbasaurDto = PokemonListItemDto("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/")
    val ivysaurDto = PokemonListItemDto("ivysaur", "https://pokeapi.co/api/v2/pokemon/2/")

    val pokemonListDto = PokemonListDto(
        count = 1351,
        next = "https://pokeapi.co/api/v2/pokemon?offset=2&limit=2",
        results = listOf(bulbasaurDto, ivysaurDto),
    )

    val pokemonListJson = """
        {
          "count": 1351,
          "next": "https://pokeapi.co/api/v2/pokemon?offset=2&limit=2",
          "previous": null,
          "results": [
            {"name": "bulbasaur", "url": "https://pokeapi.co/api/v2/pokemon/1/"},
            {"name": "ivysaur", "url": "https://pokeapi.co/api/v2/pokemon/2/"}
          ]
        }
    """.trimIndent()
}
