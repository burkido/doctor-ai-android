package com.burkido.core.network

import com.burkido.core.datastore.SecureDatastoreProvider
import com.burkido.core.domain.result.Result
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import timber.log.Timber

class HttpClientFactory(
    private val secureDatastoreProvider: SecureDatastoreProvider,
) {
    fun build(): HttpClient {
        return HttpClient(CIO) {
            install(ContentNegotiation) {
                json(
                    json = Json { ignoreUnknownKeys = true }
                )
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Timber.d(message)
                    }
                }
                level = LogLevel.ALL
            }
            defaultRequest {
                contentType(ContentType.Application.Json)
            }
            install(Auth) {
                bearer {
                    loadTokens {
                        with(secureDatastoreProvider.readValue()) {
                            BearerTokens(accessToken, refreshToken)
                        }
                    }

                    refreshTokens {
                        try {
                            val currentAuth = secureDatastoreProvider.readValue()

                            if (currentAuth.refreshToken.isBlank()) {
                                Timber.w("Refresh token is empty, skipping refresh")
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
                                    val newAuth = currentAuth.copy(
                                        accessToken = response.data.accessToken,
                                        refreshToken = response.data.refreshToken
                                    )
                                    secureDatastoreProvider.setValue(newAuth)
                                    Timber.d("Token refreshed successfully")
                                    BearerTokens(newAuth.accessToken, newAuth.refreshToken)
                                }

                                is Result.Failure -> {
                                    Timber.e("Failed to refresh token: ${response.error}")
                                    // Handle specific error cases if needed
                                    BearerTokens("", "")
                                }
                            }
                        } catch (e: Exception) {
                            Timber.e(e, "Exception during token refresh")
                            // Return empty tokens on error
                            BearerTokens("", "")
                        }
                    }

                    // Configure auth validation and handling
                    sendWithoutRequest { request -> !request.url.toString().contains("auth/login") }
                }
            }
        }
    }
}