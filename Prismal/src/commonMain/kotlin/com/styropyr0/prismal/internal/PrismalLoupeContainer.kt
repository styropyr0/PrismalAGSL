package com.styropyr0.prismal.internal

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

@Composable
internal expect fun BoxScope.PrismalLoupeContainer(
    topLeft: IntOffset,
    size: IntSize,
    loupe: @Composable (Modifier) -> Unit,
)
