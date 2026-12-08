package com.styropyr0.prismal.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@Composable
internal actual fun rememberPrismalHapticPerformer(): PrismalHapticPerformer {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) {
        PrismalHapticPerformer { kind ->
            feedback.performHapticFeedback(
                when (kind) {
                    PrismalHapticKind.Tick -> HapticFeedbackType.SegmentTick
                    PrismalHapticKind.Scrub -> HapticFeedbackType.SegmentFrequentTick
                    PrismalHapticKind.ToggleOn -> HapticFeedbackType.ToggleOn
                    PrismalHapticKind.ToggleOff -> HapticFeedbackType.ToggleOff
                    PrismalHapticKind.Confirm -> HapticFeedbackType.Confirm
                }
            )
        }
    }
}
