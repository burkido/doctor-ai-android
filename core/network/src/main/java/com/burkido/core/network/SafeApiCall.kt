package com.burkido.core.network

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import timber.log.Timber
import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <reified T> safeApiCall(execute: () -> HttpResponse): Result<T, DataError.Network> {
    return try {
        responseToResult(execute())
    } catch (e: UnresolvedAddressException) {
        Result.Failure(DataError.Network.NoInternetConnection)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.e(e, "HttpClient Network error: ${e.message}")
        Result.Failure(DataError.Network.Unknown)
    }
}

suspend inline fun <reified T> responseToResult(response: HttpResponse): Result<T, DataError.Network> {
    return when (response.status.value) {
        in 200..299 -> Result.Success(response.body<T>())
        else -> {
            Timber.e("HttpClient responseToResult error: ${response.status.value} ${response.status.description}")
            val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
            Result.Failure(DataError.Network.Server(error.detail))
        }
    }
}

fun constructRoute(route: String): String = "https://YOUR_API_BASE_URL/api/v1/$route"

@Serializable
data class ErrorResponse(val detail: String)