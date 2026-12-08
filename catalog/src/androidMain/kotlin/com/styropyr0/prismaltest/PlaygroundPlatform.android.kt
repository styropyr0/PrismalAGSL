package com.styropyr0.prismaltest

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.edit
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File

private const val PREFS_NAME = "glass_playground"
private const val WALLPAPER_FILE_NAME = "playground_wallpaper"

private class AndroidPlaygroundWallpaper(
    private val context: Context,
    initialUri: Uri?,
) : PlaygroundWallpaper {
    var uri by mutableStateOf(initialUri)
        private set

    var generation by mutableIntStateOf(0)
        private set

    var launch: (() -> Unit)? = null

    override val hasCustomImage: Boolean
        get() = uri != null

    override fun pick() {
        launch?.invoke()
    }

    fun update(sourceUri: Uri) {
        uri = saveWallpaper(context, sourceUri) ?: sourceUri
        generation++
    }

    @Composable
    override fun Image(modifier: Modifier) {
        val imageUri = uri ?: return
        key(generation) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUri)
                    .memoryCacheKey("playground-wallpaper-$generation")
                    .diskCacheKey("playground-wallpaper-$generation")
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = modifier,
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
actual fun rememberPlaygroundWallpaper(): PlaygroundWallpaper {
    val context = LocalContext.current
    val wallpaper = remember {
        AndroidPlaygroundWallpaper(context, wallpaperFile(context).takeIf { it.exists() }?.toUri())
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) wallpaper.update(uri)
    }
    wallpaper.launch = {
        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    return wallpaper
}

private fun saveWallpaper(context: Context, sourceUri: Uri): Uri? {
    return try {
        val file = wallpaperFile(context)
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        file.toUri()
    } catch (_: Exception) {
        null
    }
}

private fun wallpaperFile(context: Context): File = File(context.filesDir, WALLPAPER_FILE_NAME)

@Composable
actual fun rememberPlaygroundStore(): PlaygroundStore {
    val context = LocalContext.current
    return remember(context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val pending = mutableMapOf<String, Any>()
        object : PlaygroundStore {
            override fun contains(key: String) = prefs.contains(key)
            override fun getFloat(key: String, default: Float) = prefs.getFloat(key, default)
            override fun getInt(key: String, default: Int) = prefs.getInt(key, default)
            override fun getBoolean(key: String, default: Boolean) = prefs.getBoolean(key, default)
            override fun putFloat(key: String, value: Float) { pending[key] = value }
            override fun putInt(key: String, value: Int) { pending[key] = value }
            override fun putBoolean(key: String, value: Boolean) { pending[key] = value }
            override fun apply() {
                prefs.edit {
                    pending.forEach { (key, value) ->
                        when (value) {
                            is Float -> putFloat(key, value)
                            is Int -> putInt(key, value)
                            is Boolean -> putBoolean(key, value)
                        }
                    }
                }
                pending.clear()
            }
        }
    }
}

actual fun fullScreenDialogProperties(): DialogProperties =
    DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
