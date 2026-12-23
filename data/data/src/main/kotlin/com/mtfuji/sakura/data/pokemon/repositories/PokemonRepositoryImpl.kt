package com.mtfuji.sakura.data.pokemon.repositories

import com.mtfuji.sakura.data.pokemon.mappers.toPokemonPageModel
import com.mtfuji.sakura.data.pokemon.sources.remote.PokemonRemoteDataSource
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.common.map
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel
import com.mtfuji.sakura.domain.pokemon.repositories.PokemonRepository

class PokemonRepositoryImpl(
    private val remoteDataSource: PokemonRemoteDataSource,
) : PokemonRepository {

    override suspend fun getPokemonPage(
        offset: Int,
        limit: Int,
    ): Result<PokemonPageModel, DataError.Network> =
        remoteDataSource.getPokemonList(offset, limit).map { it.toPokemonPageModel(offset) }
}
