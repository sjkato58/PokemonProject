package com.mtfuji.sakura.domain.pokemon.usecases

import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel

interface GetPokemonPageUseCase {
    suspend operator fun invoke(offset: Int): Result<PokemonPageModel, DataError.Network>
}
