package com.styropyr0.prismal.internal

import androidx.compose.ui.window.DialogProperties

internal actual fun prismalFullScreenDialogProperties(): DialogProperties =
    DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
    )
