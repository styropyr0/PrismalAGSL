package com.styropyr0.prismal.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlin.math.roundToInt

internal enum class PrismalHapticKind { Tick, Scrub, ToggleOn, ToggleOff, Confirm }

internal fun interface PrismalHapticPerformer {
    fun perform(kind: PrismalHapticKind)
}

@Composable
internal expect fun rememberPrismalHapticPerformer(): PrismalHapticPerformer

@Stable
internal class PrismalHaptics(
    private val performer: PrismalHapticPerformer,
    private val enabled: () -> Boolean,
) {
    private fun perform(kind: PrismalHapticKind) {
        if (!enabled()) return
        runCatching { performer.perform(kind) }
    }

    fun tick() = perform(PrismalHapticKind.Tick)

    fun scrub() = perform(PrismalHapticKind.Scrub)

    fun toggle(on: Boolean) = perform(if (on) PrismalHapticKind.ToggleOn else PrismalHapticKind.ToggleOff)

    fun confirm() = perform(PrismalHapticKind.Confirm)
}

@Composable
internal fun rememberPrismalHaptics(enabled: Boolean): PrismalHaptics {
    val performer = rememberPrismalHapticPerformer()
    val enabledState = rememberUpdatedState(enabled)
    return remember(performer) { PrismalHaptics(performer) { enabledState.value } }
}

internal fun hapticStep(value: Float, start: Float, end: Float, steps: Int): Int {
    val span = (end - start).coerceAtLeast(1e-6f)
    return (((value - start) / span) * steps).roundToInt()
}
