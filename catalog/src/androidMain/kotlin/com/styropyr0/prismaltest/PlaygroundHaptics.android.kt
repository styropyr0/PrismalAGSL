package com.styropyr0.prismaltest

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

private class AndroidPlaygroundHaptics(private val view: View) : PlaygroundHaptics {
    private fun perform(modern: Int, minSdk: Int, fallback: Int) {
        if (PlaygroundHapticsSettings.enabled) {
            view.performHapticFeedback(if (Build.VERSION.SDK_INT >= minSdk) modern else fallback)
        }
    }

    override fun selectionTick() = perform(
        HapticFeedbackConstants.SEGMENT_TICK,
        Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
        HapticFeedbackConstants.CLOCK_TICK
    )

    override fun gestureStart() = perform(
        HapticFeedbackConstants.GESTURE_START,
        Build.VERSION_CODES.R,
        HapticFeedbackConstants.VIRTUAL_KEY
    )
}

@Composable
actual fun rememberPlaygroundHaptics(): PlaygroundHaptics {
    val view = LocalView.current
    return remember(view) { AndroidPlaygroundHaptics(view) }
}
