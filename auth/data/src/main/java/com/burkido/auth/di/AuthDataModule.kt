package com.burkido.auth.di

import com.burkido.auth.data.AuthRepositoryImpl
import com.burkido.auth.data.GoogleAuthClient
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.SocialAuthentication
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataModule {

    @Binds
    abstract fun bindAuthRepository(repository: AuthRepositoryImpl): AuthRepository

    @Binds
    @GoogleAuthentication
    abstract fun bindGoogleAuthentication(googleAuthClient: GoogleAuthClient): SocialAuthentication
}
