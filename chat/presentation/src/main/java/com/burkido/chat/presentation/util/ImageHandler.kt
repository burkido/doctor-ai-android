package com.burkido.chat.presentation.util

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import timber.log.Timber
import java.io.File

class ImageHandler(private val context: Context) {
    
    private var tempImageUri: Uri? = null
    
    /**
     * Creates a temporary image file and returns its URI for camera capture
     */
    fun createTempImageUri(): Uri {
        val tempFile = File.createTempFile(
            "temp_image_${System.currentTimeMillis()}",
            ".jpg",
            context.cacheDir
        ).apply {
            createNewFile()
        }
        
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        
        tempImageUri = uri
        return uri
    }
    
    /**
     * Gets the last created temp image URI
     */
    fun getTempImageUri(): Uri? = tempImageUri
    
    /**
     * Cleans up temporary files
     */
    fun cleanup() {
        tempImageUri?.let { uri ->
            try {
                val file = File(uri.path ?: return@let)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                Timber.w(e, "Failed to cleanup temp image file")
            }
        }
        tempImageUri = null
    }
}

@Composable
fun rememberImageHandler(): ImageHandler {
    val context = LocalContext.current
    return remember { ImageHandler(context) }
}

@Composable
fun rememberCameraLauncher(
    imageHandler: ImageHandler,
    onImageCaptured: (Uri) -> Unit,
    onError: () -> Unit = {}
): ActivityResultLauncher<Uri> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageHandler.getTempImageUri()?.let { uri ->
                onImageCaptured(uri)
            } ?: onError()
        } else {
            onError()
        }
    }
}

@Composable
fun rememberGalleryLauncher(
    onImageSelected: (Uri) -> Unit,
    onError: () -> Unit = {}
): ActivityResultLauncher<PickVisualMediaRequest> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImageSelected(uri)
        } else {
            onError()
        }
    }
}
