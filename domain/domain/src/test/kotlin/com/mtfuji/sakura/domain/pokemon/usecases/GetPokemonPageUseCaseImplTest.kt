package com.mtfuji.sakura.domain.pokemon.usecases

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.FakePokemonRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class GetPokemonPageUseCaseImplTest {
    private val repository = FakePokemonRepository()
    private val useCase = GetPokemonPageUseCaseImpl(repository)

    @Test
    fun `given an offset when invoked then repository is asked for one page from that offset`() = runTest {
        val result = useCase(offset = 80)

        assertThat(result).isEqualTo(repository.result)
        assertThat(repository.requests).containsExactly(
            FakePokemonRepository.Request(offset = 80, limit = GetPokemonPageUseCaseImpl.PAGE_SIZE),
        )
    }

    @Test
    fun `given repository fails when invoked then the error is returned`() = runTest {
        repository.result = Result.Failure(DataError.Network.SERVER_ERROR)

        assertThat(useCase(offset = 0)).isEqualTo(Result.Failure(DataError.Network.SERVER_ERROR))
    }
}
