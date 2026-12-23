package com.mtfuji.sakura.data.pokemon.sources.remote

import com.mtfuji.sakura.core.network.safeGet
import com.mtfuji.sakura.data.pokemon.dto.PokemonListDto
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter

class PokemonRemoteDataSourceImpl(
    private val httpClient: HttpClient,
) : PokemonRemoteDataSource {

    override suspend fun getPokemonList(
        offset: Int,
        limit: Int,
    ): Result<PokemonListDto, DataError.Network> = httpClient.safeGet("pokemon") {
        parameter("offset", offset)
        parameter("limit", limit)
    }
}
