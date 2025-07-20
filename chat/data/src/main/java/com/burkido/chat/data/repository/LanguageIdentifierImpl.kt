package com.burkido.chat.data.repository

import com.burkido.chat.domain.LanguageIdentifierRepository
import com.google.mlkit.nl.languageid.LanguageIdentifier
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume

class LanguageIdentifierImpl @Inject constructor(
    private val languageIdentifier: LanguageIdentifier
) : LanguageIdentifierRepository {

    // Direct mapping from ML Kit language codes to supported languages
    private val languageMapping = mapOf(
        // Directly supported languages
        "en" to "en", "ar" to "ar", "de" to "de", "es" to "es",
        "fr" to "fr", "hi" to "hi", "it" to "it", "ja" to "ja",
        "ko" to "ko", "pt" to "pt", "ru" to "ru", "tr" to "tr", "zh" to "zh",
        
        // ML Kit script variants mapped to base languages
        "zh-Latn" to "zh", "hi-Latn" to "hi", "ja-Latn" to "ja",
        "ar-Latn" to "ar", "ru-Latn" to "ru"
    )

    override suspend fun identifyLanguage(input: String): String {
        return try {
            suspendCancellableCoroutine { continuation ->
                languageIdentifier.identifyLanguage(input)
                    .addOnSuccessListener { languageCode ->
                        Timber.d("[LANGUAGE] Identified language code: $languageCode")
                        val mappedLanguage = languageMapping[languageCode] ?: "en"
                        continuation.resume(mappedLanguage)
                    }
                    .addOnFailureListener { _ ->
                        Timber.e("[LANGUAGE] Language identification failed, defaulting to English")
                        // On failure, default to English
                        continuation.resume("en")
                    }
            }
        } catch (e: Exception) {
            Timber.e(e, "[LANGUAGE] Language identification failed")
            "en" // Default to English on any exception
        }
    }
}