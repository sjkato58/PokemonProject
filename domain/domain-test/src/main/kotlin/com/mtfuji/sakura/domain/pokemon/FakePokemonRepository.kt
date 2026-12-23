package com.mtfuji.sakura.domain.pokemon

import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel
import com.mtfuji.sakura.domain.pokemon.repositories.PokemonRepository

class FakePokemonRepository : PokemonRepository {
    var result: Result<PokemonPageModel, DataError.Network> =
        Result.Success(PokemonDummyData.firstPage)
    val requests = mutableListOf<Request>()

    override suspend fun getPokemonPage(
        offset: Int,
        limit: Int,
    ): Result<PokemonPageModel, DataError.Network> {
        requests += Request(offset, limit)
        return result
    }

    data class Request(val offset: Int, val limit: Int)
}
