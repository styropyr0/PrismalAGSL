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
    val inputModifier: Modifier get() = Modifier

    fun find(boundsInRoot: Rect, silenceSystemMagnifier: Boolean): PrismalMagnifierSource?
}

@Composable
internal expect fun rememberPrismalMagnifierLocator(): PrismalMagnifierLocator
