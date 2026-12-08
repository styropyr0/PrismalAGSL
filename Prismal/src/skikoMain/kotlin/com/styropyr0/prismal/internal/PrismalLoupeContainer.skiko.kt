package com.styropyr0.prismal.internal

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

private class LoupePositionProvider(private val topLeft: IntOffset) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset = anchorBounds.topLeft + topLeft
}

/**
 * Skia platforms share one coordinate space between the window and its popups, so the loupe is
 * drawn in a non-focusable popup sized to the loupe. That keeps it above every ancestor clip (glass
 * cards clip their content to their shape) while the text field keeps receiving the drag.
 */
@Composable
internal actual fun BoxScope.PrismalLoupeContainer(
    topLeft: IntOffset,
    size: IntSize,
    loupe: @Composable (Modifier) -> Unit,
) {
    val positionProvider = remember(topLeft) { LoupePositionProvider(topLeft) }
    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(focusable = false, clippingEnabled = false)
    ) {
        loupe(
            Modifier.layout { measurable, _ ->
                val placeable = measurable.measure(Constraints.fixed(size.width, size.height))
                layout(size.width, size.height) { placeable.place(0, 0) }
            }
        )
    }
}
