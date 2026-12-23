package com.mtfuji.sakura.domain.pokemon.repositories

import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel

interface PokemonRepository {
    suspend fun getPokemonPage(offset: Int, limit: Int): Result<PokemonPageModel, DataError.Network>
}
