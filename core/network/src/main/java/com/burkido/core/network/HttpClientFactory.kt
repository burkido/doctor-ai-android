package com.burkido.core.network

import com.burkido.core.datastore.DatastoreKeys
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.Result
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.CIOEngineConfig
import io.ktor.client.plugins.HttpCallValidator
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.util.Locale

class HttpClientFactory(
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider,
    private val datastoreProvider: DatastoreProvider
) {

    fun build(): HttpClient {
        return HttpClient(CIO) {
            installContentNegotiation()
            installLogging()
            setupDefaultRequest()
            installAuth()
            installHttpRequestRetry()
            installHttpCallValidator()
        }
    }

    private fun HttpClientConfig<CIOEngineConfig>.installContentNegotiation() {
        install(ContentNegotiation) {
            json(
                json = Json { ignoreUnknownKeys = true }
            )
        }
    }

    private fun HttpClientConfig<CIOEngineConfig>.installLogging() {
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    Timber.d(message)
                }
            }
            level = LogLevel.ALL
        }
    }

    private fun HttpClientConfig<CIOEngineConfig>.setupDefaultRequest() {
        defaultRequest {
            headers {
                append("Accept-Language", Locale.getDefault().toLanguageTag())
                append("X-Application-Key", "com.burkido.medicineai")   // TODO: Replaceable with BuildConfig.APPLICATION_KEY
            }
            contentType(ContentType.Application.Json)
        }
    }

    private fun HttpClientConfig<CIOEngineConfig>.installAuth() {
        install(Auth) {
            bearer {
                loadTokens {
                    with(secureAuthDatastoreProvider.readValue()) {
                        Timber.d("[REFRESH] Bearer token loaded: $accessToken")
                        BearerTokens(accessToken, refreshToken)
                    }
                }

                refreshTokens {
                    try {
                        Timber.d("[REFRESH] Bearer token refresh started")
                        val currentAuth = secureAuthDatastoreProvider.readValue()

                        if (currentAuth.refreshToken.isBlank()) {
                            Timber.d("[REFRESH] No refresh token available")
                            //markAuthFailure()
                            return@refreshTokens BearerTokens("", "")
                        }

                        val response = safeApiCall<RefreshTokenResponse> {
                            client.post(constructRoute("auth/refresh-token")) {
                                markAsRefreshTokenRequest()
                                contentType(ContentType.Application.Json)
                                setBody(RefreshTokenRequest(refreshToken = currentAuth.refreshToken))
                            }
                        }

                        when (response) {
                            is Result.Success -> {
                                Timber.d("[REFRESH] Bearer token refresh succeeded ${response.data.accessToken}, ${response.data.refreshToken}")
                                val newAuth = currentAuth.copy(
                                    accessToken = response.data.accessToken,
                                    refreshToken = response.data.refreshToken
                                )
                                secureAuthDatastoreProvider.setValue(newAuth)
                                BearerTokens(newAuth.accessToken, newAuth.refreshToken)
                            }

                            is Result.Failure -> {
                                Timber.d("[REFRESH] Bearer token refresh failed ${response.error}")
                                markAuthFailure()
                                BearerTokens("", "")
                            }
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "[REFRESH ] Bearer token refresh failed")
                        val currentAuth = secureAuthDatastoreProvider.readValue()
                        if (currentAuth.refreshToken.isNotBlank()) {
                            markAuthFailure()
                        }
                        BearerTokens("", "")
                    }
                }

                sendWithoutRequest { request -> !request.url.toString().contains("auth/login") }
            }
        }
    }

    private suspend fun markAuthFailure() {
        try {
            secureAuthDatastoreProvider.clear()
            datastoreProvider.setValue(DatastoreKeys.KEY_AUTH_FAILURE, true)
        } catch (e: Exception) {
            Timber.e(e, "Failed to mark auth failure")
        }
    }

    private fun HttpClientConfig<CIOEngineConfig>.installHttpRequestRetry() {
        install(HttpRequestRetry) {
            retryOnServerErrors(maxRetries = 3)
            exponentialDelay()
        }
    }

    private fun HttpClientConfig<CIOEngineConfig>.installHttpCallValidator() {
        install(HttpCallValidator) {
            validateResponse { response ->
                val url = response.request.url.toString()
                val isAuthRoute = url.contains("auth/")
                val isRefreshRoute = url.contains("auth/refresh-token")

                if (isAuthRoute && !isRefreshRoute && response.status.isSuccess()) {
                    response.call.client.authProvider<BearerAuthProvider>()?.clearToken()
                }
            }
        }
    }
}