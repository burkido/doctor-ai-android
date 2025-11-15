package com.burkido.chat.presentation.util

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import java.io.IOException

object TextExtractor {
    
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    
    /**
     * Extracts text from an image URI using ML Kit Text Recognition.
     * 
     * @param context Application context
     * @param imageUri URI of the image to process
     * @return Extracted text or null if extraction fails
     */
    suspend fun extractTextFromImage(context: Context, imageUri: Uri): String? {
        return try {
            val image = InputImage.fromFilePath(context, imageUri)
            val result = recognizer.process(image).await()
            
            val extractedText = result.text.trim()
            
            if (extractedText.isEmpty()) {
                Timber.w("No text found in image")
                return null
            }
            
            Timber.d("Extracted text: $extractedText")
            extractedText
            
        } catch (e: IOException) {
            Timber.e(e, "Error reading image file")
            null
        } catch (e: Exception) {
            Timber.e(e, "Error extracting text from image")
            null
        }
    }
    
    /**
     * Extracts detailed text information including blocks, lines, and elements.
     * Currently returns just the text, but can be extended for more detailed analysis.
     */
    suspend fun extractDetailedText(context: Context, imageUri: Uri): TextExtractionResult? {
        return try {
            val image = InputImage.fromFilePath(context, imageUri)
            val result = recognizer.process(image).await()
            
            if (result.text.isEmpty()) {
                return null
            }
            
            val blocks = result.textBlocks.map { block ->
                TextBlock(
                    text = block.text,
                    boundingBox = block.boundingBox,
                    lines = block.lines.map { line ->
                        TextLine(
                            text = line.text,
                            boundingBox = line.boundingBox
                        )
                    }
                )
            }
            
            TextExtractionResult(
                fullText = result.text,
                blocks = blocks
            )
            
        } catch (e: Exception) {
            Timber.e(e, "Error extracting detailed text from image")
            null
        }
    }
}

data class TextExtractionResult(
    val fullText: String,
    val blocks: List<TextBlock>
)

data class TextBlock(
    val text: String,
    val boundingBox: android.graphics.Rect?,
    val lines: List<TextLine>
)

data class TextLine(
    val text: String,
    val boundingBox: android.graphics.Rect?
)
