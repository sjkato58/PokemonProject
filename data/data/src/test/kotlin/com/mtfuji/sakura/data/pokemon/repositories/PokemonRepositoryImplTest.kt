package com.mtfuji.sakura.data.pokemon.repositories

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.mtfuji.sakura.data.pokemon.FakePokemonRemoteDataSource
import com.mtfuji.sakura.data.pokemon.PokemonApiDummyData
import com.mtfuji.sakura.data.pokemon.dto.PokemonListItemDto
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import com.mtfuji.sakura.domain.pokemon.models.PokemonModel
import com.mtfuji.sakura.domain.pokemon.models.PokemonPageModel
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class PokemonRepositoryImplTest {
    private val remoteDataSource = FakePokemonRemoteDataSource()
    private val repository = PokemonRepositoryImpl(remoteDataSource)

    @Test
    fun `given more pages when page is requested then pokemon and next offset are mapped`() = runTest {
        val result = repository.getPokemonPage(offset = 40, limit = 2)

        assertThat(result).isEqualTo(
            Result.Success(
                PokemonPageModel(
                    pokemon = listOf(
                        PokemonModel(1, "bulbasaur", artworkUrl(1)),
                        PokemonModel(2, "ivysaur", artworkUrl(2)),
                    ),
                    nextOffset = 42,
                ),
            ),
        )
    }

    @Test
    fun `given last page when page is requested then next offset is null`() = runTest {
        remoteDataSource.result =
            Result.Success(PokemonApiDummyData.pokemonListDto.copy(next = null))

        val result = repository.getPokemonPage(offset = 0, limit = 2) as Result.Success

        assertThat(result.data.nextOffset).isEqualTo(null)
    }

    @Test
    fun `given an item without an id when page is requested then it is skipped but still counted`() = runTest {
        remoteDataSource.result = Result.Success(
            PokemonApiDummyData.pokemonListDto.copy(
                results = listOf(
                    PokemonApiDummyData.bulbasaurDto,
                    PokemonListItemDto("broken", "https://pokeapi.co/api/v2/pokemon/"),
                ),
            ),
        )

        val result = repository.getPokemonPage(offset = 0, limit = 2) as Result.Success

        assertThat(result.data.pokemon.map { it.name }).isEqualTo(listOf("bulbasaur"))
        assertThat(result.data.nextOffset).isEqualTo(2)
    }

    @Test
    fun `given remote fails when page is requested then the error is returned`() = runTest {
        remoteDataSource.result = Result.Failure(DataError.Network.NO_INTERNET)

        assertThat(repository.getPokemonPage(offset = 0, limit = 2))
            .isEqualTo(Result.Failure(DataError.Network.NO_INTERNET))
    }

    private fun artworkUrl(id: Int) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}
