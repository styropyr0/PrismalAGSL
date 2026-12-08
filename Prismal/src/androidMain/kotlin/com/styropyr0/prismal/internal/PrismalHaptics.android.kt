package com.styropyr0.prismal.internal

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

@Composable
internal actual fun rememberPrismalHapticPerformer(): PrismalHapticPerformer {
    val view = LocalView.current
    return remember(view) {
        PrismalHapticPerformer { kind ->
            val constant = when (kind) {
                PrismalHapticKind.Tick -> pick(
                    HapticFeedbackConstants.SEGMENT_TICK,
                    Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
                    HapticFeedbackConstants.CLOCK_TICK
                )
                PrismalHapticKind.Scrub -> pick(
                    HapticFeedbackConstants.SEGMENT_FREQUENT_TICK,
                    Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
                    HapticFeedbackConstants.CLOCK_TICK
                )
                PrismalHapticKind.ToggleOn -> pick(
                    HapticFeedbackConstants.TOGGLE_ON,
                    Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
                    HapticFeedbackConstants.VIRTUAL_KEY
                )
                PrismalHapticKind.ToggleOff -> pick(
                    HapticFeedbackConstants.TOGGLE_OFF,
                    Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
                    HapticFeedbackConstants.VIRTUAL_KEY
                )
                PrismalHapticKind.Confirm -> pick(
                    HapticFeedbackConstants.CONFIRM,
                    Build.VERSION_CODES.R,
                    HapticFeedbackConstants.VIRTUAL_KEY
                )
            }
            view.performHapticFeedback(constant)
        }
    }
}

private fun pick(modern: Int, minSdk: Int, fallback: Int): Int =
    if (Build.VERSION.SDK_INT >= minSdk) modern else fallback
