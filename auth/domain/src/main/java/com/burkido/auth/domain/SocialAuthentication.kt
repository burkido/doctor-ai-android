package com.burkido.auth.domain

import com.burkido.auth.domain.model.SocialLoginResult

interface SocialAuthentication {

    suspend fun connectSocialAccount(): SocialLoginResult?
}