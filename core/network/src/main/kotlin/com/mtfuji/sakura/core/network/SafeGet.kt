package com.mtfuji.sakura.core.network

import com.mtfuji.sakura.domain.common.DataError
import com.mtfuji.sakura.domain.common.Result
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import java.io.IOException

/** Runs a GET and turns HTTP and transport failures into [DataError.Network]. */
suspend inline fun <reified T> HttpClient.safeGet(
    path: String,
    block: HttpRequestBuilder.() -> Unit = {},
): Result<T, DataError.Network> = try {
    val response = get(path, block)
    if (response.status.isSuccess()) {
        Result.Success(response.body<T>())
    } else {
        Result.Failure(response.status.value.toNetworkError())
    }
} catch (_: HttpRequestTimeoutException) {
    Result.Failure(DataError.Network.REQUEST_TIMEOUT)
} catch (_: ConnectTimeoutException) {
    Result.Failure(DataError.Network.REQUEST_TIMEOUT)
} catch (_: SocketTimeoutException) {
    Result.Failure(DataError.Network.REQUEST_TIMEOUT)
} catch (_: ContentConvertException) {
    Result.Failure(DataError.Network.SERIALIZATION)
} catch (_: NoTransformationFoundException) {
    // The body was not JSON, for example a captive portal page.
    Result.Failure(DataError.Network.SERIALIZATION)
} catch (_: IOException) {
    Result.Failure(DataError.Network.NO_INTERNET)
}

@Suppress("MagicNumber") // HTTP status codes
@PublishedApi
internal fun Int.toNetworkError(): DataError.Network = when (this) {
    404 -> DataError.Network.NOT_FOUND
    408 -> DataError.Network.REQUEST_TIMEOUT
    429 -> DataError.Network.TOO_MANY_REQUESTS
    in 500..599 -> DataError.Network.SERVER_ERROR
    else -> DataError.Network.UNKNOWN
}
