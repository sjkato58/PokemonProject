package com.mtfuji.sakura.data.pokemon

import com.mtfuji.sakura.data.pokemon.dto.PokemonListDto
import com.mtfuji.sakura.data.pokemon.sources.remote.PokemonRemoteDataSource
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result

class FakePokemonRemoteDataSource : PokemonRemoteDataSource {
    var result: Result<PokemonListDto, DataError.Network> =
        Result.Success(PokemonApiDummyData.pokemonListDto)

    override suspend fun getPokemonList(
        offset: Int,
        limit: Int,
    ): Result<PokemonListDto, DataError.Network> = result
}
