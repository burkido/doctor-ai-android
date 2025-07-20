package com.burkido.chat.domain

interface LanguageIdentifierRepository {

    suspend fun identifyLanguage(input: String): String
}