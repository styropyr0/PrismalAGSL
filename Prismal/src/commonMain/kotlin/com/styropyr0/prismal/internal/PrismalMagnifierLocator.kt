package com.styropyr0.prismal.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.Modifier

internal class PrismalMagnifierSource(private val position: () -> Offset) {
    fun position(): Offset =
        try {
            position.invoke()
        } catch (_: Throwable) {
            Offset.Unspecified
        }
}

internal interface PrismalMagnifierLocator {
    /** Attached to the magnifier host, for platforms that track the drag position themselves. */
    val inputModifier: Modifier get() = Modifier

    /**
     * Finds the magnifier source of the text field whose bounds overlap [boundsInRoot].
     * When [silenceSystemMagnifier] is true, also disables the platform magnifier for it.
     */
    fun find(boundsInRoot: Rect, silenceSystemMagnifier: Boolean): PrismalMagnifierSource?
}

@Composable
internal expect fun rememberPrismalMagnifierLocator(): PrismalMagnifierLocator
