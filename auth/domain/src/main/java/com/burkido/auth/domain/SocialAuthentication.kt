package com.burkido.auth.domain

interface SocialAuthentication {

    suspend fun connectSocialAccount(): SocialLoginResult?
}