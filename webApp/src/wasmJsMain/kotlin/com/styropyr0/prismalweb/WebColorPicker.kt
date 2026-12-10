package com.styropyr0.prismalweb

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal val SystemAccents = listOf(
    Color(0xFF0A84FF),
    Color(0xFF5E5CE6),
    Color(0xFFBF5AF2),
    Color(0xFFFF375F),
    Color(0xFFFF453A),
    Color(0xFFFF9F0A),
    Color(0xFFFFD60A),
    Color(0xFF30D158),
    Color(0xFF66D4CF),
    Color(0xFF64D2FF),
)

private class Hsv(val hue: Float, val saturation: Float, val value: Float)

private fun Color.toHsv(): Hsv {
    val maxC = max(red, max(green, blue))
    val minC = min(red, min(green, blue))
    val delta = maxC - minC
    val hue = when {
        delta == 0f -> 0f
        maxC == red -> 60f * (((green - blue) / delta).mod(6f))
        maxC == green -> 60f * (((blue - red) / delta) + 2f)
        else -> 60f * (((red - green) / delta) + 4f)
    }
    return Hsv(hue, if (maxC == 0f) 0f else delta / maxC, maxC)
}

internal fun Color.hexString(): String =
    "#" + (toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColorPicker(color: Color, onColorChange: (Color) -> Unit, modifier: Modifier = Modifier) {
    val palette = rememberWebPalette()
    val density = LocalDensity.current
    val initial = remember { color.toHsv() }
    var hue by remember { mutableFloatStateOf(initial.hue) }
    var saturation by remember { mutableFloatStateOf(initial.saturation) }
    var brightness by remember { mutableFloatStateOf(initial.value) }
    val emit by rememberUpdatedState(onColorChange)

    fun sync(newColor: Color) {
        val hsv = newColor.toHsv()
        if (hsv.saturation > 0f) hue = hsv.hue
        saturation = hsv.saturation
        brightness = hsv.value
        emit(newColor)
    }

    fun push() = emit(Color.hsv(hue, saturation, brightness))

    Column(modifier) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .drawBehind {
                    drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                }
                .pointerHoverIcon(PointerIcon.Crosshair)
                .pointerInput(Unit) {
                    fun update(position: Offset, size: IntSize) {
                        saturation = (position.x / size.width).coerceIn(0f, 1f)
                        brightness = 1f - (position.y / size.height).coerceIn(0f, 1f)
                        push()
                    }
                    detectTapGestures { update(it, size) }
                }
                .pointerInput(Unit) {
                    detectDragGestures(onDragStart = {
                        saturation = (it.x / size.width).coerceIn(0f, 1f)
                        brightness = 1f - (it.y / size.height).coerceIn(0f, 1f)
                        push()
                    }) { change, _ ->
                        change.consume()
                        saturation = (change.position.x / size.width).coerceIn(0f, 1f)
                        brightness = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        push()
                    }
                }
        ) {
            val knob = 22.dp
            val x = with(density) { (maxWidth.toPx() * saturation - knob.toPx() / 2).roundToInt() }
            val y = with(density) { (maxHeight.toPx() * (1f - brightness) - knob.toPx() / 2).roundToInt() }
            Box(
                Modifier
                    .offset { IntOffset(x, y) }
                    .size(knob)
                    .shadow(4.dp, CircleShape)
                    .border(3.dp, Color.White, CircleShape)
                    .background(Color.hsv(hue, saturation, brightness), CircleShape)
            )
        }
        Spacer(Modifier.height(14.dp))
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient((0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) }))
                .pointerHoverIcon(PointerIcon.Hand)
                .pointerInput(Unit) {
                    detectTapGestures {
                        hue = (it.x / size.width).coerceIn(0f, 1f) * 359.9f
                        if (saturation < 0.05f) saturation = 1f
                        push()
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        hue = (change.position.x / size.width).coerceIn(0f, 1f) * 359.9f
                        if (saturation < 0.05f) saturation = 1f
                        push()
                    }
                }
        ) {
            val knob = 20.dp
            val x = with(density) { ((maxWidth - knob).toPx() * (hue / 360f) + 0f).roundToInt() }
            Box(
                Modifier
                    .offset { IntOffset(x, with(density) { 2.dp.roundToPx() }) }
                    .size(knob)
                    .shadow(3.dp, CircleShape)
                    .border(3.dp, Color.White, CircleShape)
                    .background(Color.hsv(hue, 1f, 1f), CircleShape)
            )
        }
        Spacer(Modifier.height(18.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            SystemAccents.forEach { swatch ->
                val selected = abs(swatch.toArgb() - color.toArgb()) == 0
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(if (selected) 2.5.dp else 0.dp, if (selected) palette.text else Color.Transparent, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sync(swatch) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(18.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(10.dp))
            Text(color.hexString(), color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text(
                "Reset",
                color = palette.secondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { sync(DefaultAccent) }
            )
        }
    }
}
