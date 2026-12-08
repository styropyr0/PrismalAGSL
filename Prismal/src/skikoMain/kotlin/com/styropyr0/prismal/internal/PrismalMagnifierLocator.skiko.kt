package com.styropyr0.prismal.internal

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned

/**
 * Skia platforms have no text magnifier to hook into, so the loupe follows the pointer while it
 * drags in the host (moving the cursor or extending a selection), held within the host's bounds.
 * Events are only observed, never consumed, so the text field keeps handling them.
 */
private class PointerMagnifierLocator : PrismalMagnifierLocator {
    private var dragPositionInRoot by mutableStateOf(Offset.Unspecified)
    private var coordinates: LayoutCoordinates? = null
    private val source = PrismalMagnifierSource { dragPositionInRoot }

    override val inputModifier: Modifier = Modifier
        .onGloballyPositioned { coordinates = it }
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val slop = viewConfiguration.touchSlop
                var dragging = false
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes
                        .firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    if (!dragging && (change.position - down.position).getDistance() > slop) dragging = true
                    if (dragging) {
                        dragPositionInRoot = coordinates?.takeIf { it.isAttached }
                            ?.let { host ->
                                val clamped = Offset(
                                    change.position.x.coerceIn(0f, host.size.width.toFloat()),
                                    change.position.y.coerceIn(0f, host.size.height.toFloat())
                                )
                                host.localToRoot(clamped)
                            }
                            ?: Offset.Unspecified
                    }
                }
                dragPositionInRoot = Offset.Unspecified
            }
        }

    override fun find(boundsInRoot: Rect, silenceSystemMagnifier: Boolean): PrismalMagnifierSource = source
}

@Composable
internal actual fun rememberPrismalMagnifierLocator(): PrismalMagnifierLocator = remember { PointerMagnifierLocator() }
