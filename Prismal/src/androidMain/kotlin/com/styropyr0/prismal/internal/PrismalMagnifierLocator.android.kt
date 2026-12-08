package com.styropyr0.prismal.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView

@Composable
internal actual fun rememberPrismalMagnifierLocator(): PrismalMagnifierLocator {
    val view = LocalView.current
    return remember(view) {
        object : PrismalMagnifierLocator {
            override fun find(boundsInRoot: Rect, silenceSystemMagnifier: Boolean) =
                PrismalPlatformMagnifierBridge.find(view, boundsInRoot, silenceSystemMagnifier)
        }
    }
}
