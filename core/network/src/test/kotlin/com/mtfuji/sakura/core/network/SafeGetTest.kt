package com.mtfuji.sakura.core.network

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import org.junit.jupiter.api.Test

class SafeGetTest {

    @Serializable
    private data class Item(val name: String)

    @Test
    fun `given valid json when getting then body is parsed and unknown keys are ignored`() = runTest {
        val result = get { respond("""{"name": "a", "extra": 1}""", headers = contentType("application/json")) }

        assertThat(result).isEqualTo(Result.Success(Item("a")))
    }

    @Test
    fun `given server error when getting then server error is returned`() = runTest {
        val result = get { respondError(HttpStatusCode.ServiceUnavailable) }

        assertThat(result).isEqualTo(Result.Failure(DataError.Network.SERVER_ERROR))
    }

    @Test
    fun `given connection fails when getting then no internet is returned`() = runTest {
        val result = get { throw IOException("offline") }

        assertThat(result).isEqualTo(Result.Failure(DataError.Network.NO_INTERNET))
    }

    @Test
    fun `given malformed json when getting then serialization error is returned`() = runTest {
        val result = get { respond("""{"unexpected": true}""", headers = contentType("application/json")) }

        assertThat(result).isEqualTo(Result.Failure(DataError.Network.SERIALIZATION))
    }

    @Test
    fun `given html response when getting then serialization error is returned`() = runTest {
        val result = get { respond("<html></html>", headers = contentType("text/html")) }

        assertThat(result).isEqualTo(Result.Failure(DataError.Network.SERIALIZATION))
    }

    private suspend fun get(handler: MockRequestHandler): Result<Item, DataError.Network> =
        HttpClientFactory.create(MockEngine(handler)).safeGet("item")

    private fun contentType(value: String) = headersOf(HttpHeaders.ContentType, value)
}
