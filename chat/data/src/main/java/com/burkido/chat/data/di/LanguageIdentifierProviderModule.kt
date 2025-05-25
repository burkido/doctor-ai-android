package com.burkido.chat.data.di

import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentifier
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object LanguageIdentifierModule {

    @Provides
    fun provideLanguageIdentifier(): LanguageIdentifier {
        return LanguageIdentification.getClient()
    }
}