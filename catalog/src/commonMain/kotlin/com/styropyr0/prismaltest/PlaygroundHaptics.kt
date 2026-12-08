package com.styropyr0.prismaltest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object PlaygroundHapticsSettings {
    var enabled by mutableStateOf(true)
}

@Stable
interface PlaygroundHaptics {
    fun selectionTick()
    fun gestureStart()
}

@Composable
expect fun rememberPlaygroundHaptics(): PlaygroundHaptics
