package com.styropyr0.prismaltest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import com.styropyr0.prismal.PrismalBackdrop

@Stable
interface PlaygroundWallpaper {
    val hasCustomImage: Boolean

    fun pick()

    @Composable
    fun Image(modifier: Modifier)
}

@Composable
expect fun rememberPlaygroundWallpaper(): PlaygroundWallpaper

interface PlaygroundStore {
    fun contains(key: String): Boolean
    fun getFloat(key: String, default: Float): Float
    fun getInt(key: String, default: Int): Int
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putFloat(key: String, value: Float)
    fun putInt(key: String, value: Int)
    fun putBoolean(key: String, value: Boolean)
    fun apply()
}

@Composable
expect fun rememberPlaygroundStore(): PlaygroundStore

@Composable
expect fun rememberIsHighPerformanceDevice(): Boolean

/** Live device readings grouped in glass, where the platform exposes them. */
@Composable
expect fun DeviceSensorsSection(
    backdrop: PrismalBackdrop,
    params: GlassPlaygroundParams,
    luminance: () -> Float,
)

expect fun fullScreenDialogProperties(): DialogProperties
