package com.mtfuji.sakura.domain.pokemon.usecases

import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel
import com.mtfuji.sakura.domain.pokemon.repositories.PokemonRepository

class GetPokemonPageUseCaseImpl(
    private val pokemonRepository: PokemonRepository,
) : GetPokemonPageUseCase {

    override suspend fun invoke(offset: Int): Result<PokemonPageModel, DataError.Network> =
        pokemonRepository.getPokemonPage(offset = offset, limit = PAGE_SIZE)

    companion object {
        const val PAGE_SIZE = 40
    }
}
