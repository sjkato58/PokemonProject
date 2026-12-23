package com.mtfuji.sakura.domain.pokemon

import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel
import com.mtfuji.sakura.domain.pokemon.usecases.GetPokemonPageUseCase
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/** Serves [pages] by offset. Set [error] to fail, or [isPaused] to hold calls until [resume]. */
class FakeGetPokemonPageUseCase : GetPokemonPageUseCase {
    var pages: Map<Int, PokemonPageModel> = mapOf(
        0 to PokemonDummyData.firstPage,
        1 to PokemonDummyData.lastPage,
    )
    var error: DataError.Network? = null
    var isPaused = false
    val requestedOffsets = mutableListOf<Int>()

    private val waiting = mutableListOf<Continuation<Unit>>()

    override suspend fun invoke(offset: Int): Result<PokemonPageModel, DataError.Network> {
        requestedOffsets += offset
        if (isPaused) suspendCoroutine { waiting += it }
        error?.let { return Result.Failure(it) }
        return Result.Success(pages.getValue(offset))
    }

    fun resume() {
        isPaused = false
        val toResume = waiting.toList()
        waiting.clear()
        toResume.forEach { it.resume(Unit) }
    }
}
