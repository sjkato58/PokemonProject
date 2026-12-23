package com.mtfuji.sakura.data.pokemon.sources.remote

import com.mtfuji.sakura.data.pokemon.dto.PokemonListDto
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result

interface PokemonRemoteDataSource {
    suspend fun getPokemonList(offset: Int, limit: Int): Result<PokemonListDto, DataError.Network>
}
