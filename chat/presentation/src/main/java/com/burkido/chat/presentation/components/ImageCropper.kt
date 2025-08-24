package com.burkido.chat.presentation.components

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import com.burkido.chat.presentation.util.ImageHandler
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.canhub.cropper.CropImageView
import com.canhub.cropper.CropImageView.RequestSizeOptions
import com.medicineai.chat.presentation.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun rememberImageCropperState(uri: String? = null): ImageCropperState {
    val state = remember { ImageCropperState() }
    if (uri != null) {
        LaunchedEffect(uri) {
            state.load(uri.toUri())
        }

        LaunchedEffect(
            state.aspectRatio,
            state.isAutoZoomEnabled,
            state.cropShape,
            state.guidelines
        ) {
            state.applyConfig()
        }
    }
    return state
}

@Stable
@Suppress("unused")
class ImageCropperState {
    internal var cropper by mutableStateOf<CropImageView?>(null)
        private set

    private var uri: Uri = Uri.EMPTY

    /**
     * Configs
     */
    var aspectRatio by mutableStateOf(1 to 1)
    var isAutoZoomEnabled by mutableStateOf(true)
    var isFixAspectRatio by mutableStateOf(false) // Set to false for free cropping
    var cropShape by mutableStateOf(CropImageView.CropShape.RECTANGLE)
    var guidelines by mutableStateOf(CropImageView.Guidelines.ON)

    fun load(imageUri: Uri) {
        uri = imageUri

        if (cropper?.imageUri != imageUri) {
            cropper?.setImageUriAsync(imageUri)
        }
    }

    suspend fun crop(
        context: Context,
        saveUri: Uri,
        reqWidth: Int = 0,
        reqHeight: Int = 0,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 90,
        options: RequestSizeOptions = RequestSizeOptions.RESIZE_INSIDE,
    ): Unit = withContext(Dispatchers.IO) {
        val bitmap = cropper?.getCroppedImage(reqWidth, reqHeight, options)

        bitmap?.let { bmp ->
            context.contentResolver.openOutputStream(saveUri)?.use { out ->
                bmp.compress(format, quality, out)
            }
        }
    }

    internal fun applyConfig() {
        cropper?.setAspectRatio(aspectRatio.first, aspectRatio.second)
        cropper?.setFixedAspectRatio(isFixAspectRatio)
        cropper?.isAutoZoomEnabled = isAutoZoomEnabled
        cropper?.cropShape = cropShape
        cropper?.guidelines = guidelines
    }

    internal fun viewFactory(context: Context): FrameLayout {
        val layout = FrameLayout(context)
        val cropperView = CropImageView(context)
        layout.addView(
            cropperView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            )
        )
        cropper = cropperView
        return layout
    }

    internal fun viewUpdate(view: FrameLayout) {
        load(uri)
        applyConfig()
    }

    internal fun viewRelease(view: FrameLayout) {
        cropper?.clearImage()
        cropper = null
    }
}

@Composable
fun ImageCropper(
    state: ImageCropperState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            factory = state::viewFactory,
            update = state::viewUpdate,
            onRelease = state::viewRelease
        )
    }
}

@Composable
fun ImageCropperDialog(
    imageUri: Uri?,
    onImageCropped: (Uri) -> Unit,
    onCropCancelled: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val cropperState = rememberImageCropperState(imageUri?.toString())
    val imageHandler = ImageHandler(context)
    
    Dialog(
        onDismissRequest = onCropCancelled,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MaterialTheme.spacing.medium)
            ) {
                Text(
                    text = stringResource(R.string.crop_image_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = MaterialTheme.spacing.small)
                )
                
                Text(
                    text = stringResource(R.string.crop_image_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = MaterialTheme.spacing.medium)
                )
                
                // Image cropper view
                imageUri?.let { uri ->
                    ImageCropper(
                        state = cropperState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onCropCancelled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))
                    
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    // Create a temporary URI for the cropped image
                                    val croppedUri = imageHandler.createTempImageUri()
                                    
                                    // Crop and save the image
                                    cropperState.crop(
                                        context = context,
                                        saveUri = croppedUri,
                                        format = Bitmap.CompressFormat.JPEG,
                                        quality = 85
                                    )
                                    
                                    // Pass the cropped image URI back
                                    onImageCropped(croppedUri)
                                } catch (e: Exception) {
                                    // Handle cropping error
                                    onCropCancelled()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.crop_image))
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ImageCropperDialogPreview() {
    MedicineAITheme {
        ImageCropperDialog(
            imageUri = null,
            onImageCropped = {},
            onCropCancelled = {}
        )
    }
}
