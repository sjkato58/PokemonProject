package com.mtfuji.sakura.data.pokemon.sources.remote

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.mtfuji.sakura.core.network.HttpClientFactory
import com.mtfuji.sakura.data.pokemon.PokemonApiDummyData
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class PokemonRemoteDataSourceImplTest {

    @Test
    fun `given valid response when list is requested then url is correct and body is parsed`() = runTest {
        var requestedUrl = ""
        val dataSource = dataSource { request ->
            requestedUrl = request.url.toString()
            respond(
                content = PokemonApiDummyData.pokemonListJson,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val result = dataSource.getPokemonList(offset = 0, limit = 2)

        assertThat(requestedUrl).isEqualTo("https://pokeapi.co/api/v2/pokemon?offset=0&limit=2")
        assertThat(result).isEqualTo(Result.Success(PokemonApiDummyData.pokemonListDto))
    }

    @Test
    fun `given server error when list is requested then the error is returned`() = runTest {
        val dataSource = dataSource { respondError(HttpStatusCode.ServiceUnavailable) }

        assertThat(dataSource.getPokemonList(offset = 0, limit = 2))
            .isEqualTo(Result.Failure(DataError.Network.SERVER_ERROR))
    }

    private fun dataSource(handler: MockRequestHandler) =
        PokemonRemoteDataSourceImpl(HttpClientFactory.create(MockEngine(handler)))
}
