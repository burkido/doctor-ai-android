package com.burkido.core.network

import com.burkido.core.datastore.AuthInfo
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
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import timber.log.Timber

class HttpClientFactory(
    private val secureDatastoreProvider: SecureDatastoreProvider,
    //private val authenticationManager: AuthenticationManager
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
                        val authInfo = secureDatastoreProvider.readValue()
                        BearerTokens(
                            accessToken = authInfo.accessToken,
                            refreshToken = authInfo.refreshToken
                        )
                    }
                    refreshTokens {
                        val info = secureDatastoreProvider.readValue()
                        val response = client.post<RefreshTokenRequest, RefreshTokenResponse>(
                            route = "login/refresh-token",
                            body = RefreshTokenRequest(
                                refreshToken = info.refreshToken,
                            )
                        )
                        if (response is Result.Success) {
                            val newAuthInfo = AuthInfo(
                                accessToken = response.data.accessToken,
                                refreshToken = info.refreshToken,
                                userId = info.userId,
                                isPremium = info.isPremium,
                                remainingCredits = info.remainingCredits
                            )
                            secureDatastoreProvider.setValue(newAuthInfo)

                            BearerTokens(
                                accessToken = newAuthInfo.accessToken,
                                refreshToken = newAuthInfo.refreshToken
                            )
                        } else {
                            //authenticationManager.onUnauthorized()
                            BearerTokens(
                                accessToken = "",
                                refreshToken = ""
                            )
                        }
                    }
                }
            }
        }
    }
}