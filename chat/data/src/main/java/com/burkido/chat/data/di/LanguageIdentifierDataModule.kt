package com.burkido.chat.data.di

import com.burkido.chat.data.repository.LanguageIdentifierImpl
import com.burkido.chat.domain.LanguageIdentifierRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LanguageIdentifierBindingModule {

    @Binds
    abstract fun bindLanguageIdentifier(
        languageIdentifierImpl: LanguageIdentifierImpl
    ): LanguageIdentifierRepository
}