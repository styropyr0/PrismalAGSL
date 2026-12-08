package com.styropyr0.prismaltest

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.window.DialogProperties
import com.styropyr0.prismal.PrismalBackdrop
import kotlinx.browser.document
import kotlinx.browser.localStorage
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.get
import org.w3c.dom.HTMLInputElement
import org.w3c.files.FileReader
import org.w3c.files.get

private const val STORE_PREFIX = "glass_playground."

private class WebPlaygroundWallpaper : PlaygroundWallpaper {
    var bitmap by mutableStateOf<ImageBitmap?>(null)

    override val hasCustomImage: Boolean
        get() = bitmap != null

    override fun pick() {
        val input = document.createElement("input").unsafeCast<HTMLInputElement>()
        input.type = "file"
        input.accept = "image/*"
        input.onchange = {
            input.files?.get(0)?.let { file ->
                val reader = FileReader()
                reader.onload = {
                    val buffer = reader.result?.unsafeCast<ArrayBuffer>()
                    if (buffer != null) {
                        val bytes = Int8Array(buffer).let { array -> ByteArray(array.length) { array[it] } }
                        bitmap = runCatching { bytes.decodeToImageBitmap() }.getOrNull() ?: bitmap
                    }
                }
                reader.readAsArrayBuffer(file)
            }
        }
        input.click()
    }

    @Composable
    override fun Image(modifier: Modifier) {
        val image = bitmap ?: return
        Image(
            bitmap = image,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
actual fun rememberPlaygroundWallpaper(): PlaygroundWallpaper = remember { WebPlaygroundWallpaper() }

private object LocalStoragePlaygroundStore : PlaygroundStore {
    private fun read(key: String): String? = localStorage.getItem(STORE_PREFIX + key)
    private fun write(key: String, value: String) = localStorage.setItem(STORE_PREFIX + key, value)

    override fun contains(key: String) = read(key) != null
    override fun getFloat(key: String, default: Float) = read(key)?.toFloatOrNull() ?: default
    override fun getInt(key: String, default: Int) = read(key)?.toIntOrNull() ?: default
    override fun getBoolean(key: String, default: Boolean) = read(key)?.toBooleanStrictOrNull() ?: default
    override fun putFloat(key: String, value: Float) = write(key, value.toString())
    override fun putInt(key: String, value: Int) = write(key, value.toString())
    override fun putBoolean(key: String, value: Boolean) = write(key, value.toString())
    override fun apply() = Unit
}

@Composable
actual fun rememberPlaygroundStore(): PlaygroundStore = LocalStoragePlaygroundStore

@Composable
actual fun rememberIsHighPerformanceDevice(): Boolean = true

@Composable
actual fun DeviceSensorsSection(
    backdrop: PrismalBackdrop,
    params: GlassPlaygroundParams,
    luminance: () -> Float,
) = Unit

@Composable
actual fun rememberPlaygroundHaptics(): PlaygroundHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) {
        object : PlaygroundHaptics {
            override fun selectionTick() {
                if (PlaygroundHapticsSettings.enabled) feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }

            override fun gestureStart() {
                if (PlaygroundHapticsSettings.enabled) feedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            }
        }
    }
}

actual fun fullScreenDialogProperties(): DialogProperties =
    DialogProperties(usePlatformDefaultWidth = false, usePlatformInsets = false)
