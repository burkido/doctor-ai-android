package com.burkido.core.network

import com.burkido.core.domain.AuthInfo
import com.burkido.core.domain.SessionStorage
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
import com.burkido.core.domain.AuthenticationManager

class HttpClientFactory(
    private val sessionStorage: SessionStorage,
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
                        val authInfo = sessionStorage.getAuthInfo()
                        BearerTokens(
                            accessToken = authInfo?.accessToken.orEmpty(),
                            refreshToken = authInfo?.refreshToken.orEmpty()
                        )
                    }
                    refreshTokens {
                        val info = sessionStorage.getAuthInfo()
                        val response = client.post<RefreshTokenRequest, RefreshTokenResponse>(
                            route = "login/refresh-token",
                            body = RefreshTokenRequest(
                                refreshToken = info?.refreshToken.orEmpty(),
                            )
                        )
                        if (response is Result.Success) {
                            val newAuthInfo = AuthInfo(
                                accessToken = response.data.accessToken,
                                refreshToken = info?.refreshToken.orEmpty(),
                                userId = info?.userId.orEmpty(),
                                isPremium = info?.isPremium ?: false,
                                remainingCredits = info?.remainingCredits ?: 0
                            )
                            sessionStorage.setAuthInfo(newAuthInfo)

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