package com.styropyr0.prismal.internal

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

@Composable
internal actual fun BoxScope.PrismalLoupeContainer(
    topLeft: IntOffset,
    size: IntSize,
    loupe: @Composable (Modifier) -> Unit,
) {
    loupe(
        Modifier
            .matchParentSize()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(Constraints.fixed(size.width, size.height))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(topLeft)
                }
            }
    )
}
