package com.styropyr0.prismalweb

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import com.styropyr0.prismaltest.PlaygroundWallpaper
import com.styropyr0.prismaltest.resources.Res
import com.styropyr0.prismaltest.resources.default_wallpaper
import com.styropyr0.prismaltest.resources.default_wallpaper_light
import org.jetbrains.compose.resources.painterResource
import kotlin.math.min

internal enum class WallpaperChoice(val label: String) {
    Ocean("Ocean"),
    Shore("Shore"),
    Aurora("Aurora"),
    Sunset("Sunset"),
    Blueprint("Blueprint"),
    Custom("Your image"),
}

@Composable
internal fun Wallpaper(choice: WallpaperChoice, upload: PlaygroundWallpaper, modifier: Modifier = Modifier) {
    when (choice) {
        WallpaperChoice.Ocean, WallpaperChoice.Shore -> Image(
            painter = painterResource(if (choice == WallpaperChoice.Ocean) Res.drawable.default_wallpaper else Res.drawable.default_wallpaper_light),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        WallpaperChoice.Custom ->
            if (upload.hasCustomImage) upload.Image(modifier) else Wallpaper(WallpaperChoice.Ocean, upload, modifier)
        else -> Canvas(modifier.fillMaxSize()) {
            when (choice) {
                WallpaperChoice.Aurora -> drawAurora()
                WallpaperChoice.Sunset -> drawSunset()
                else -> drawBlueprint()
            }
        }
    }
}

private fun DrawScope.blob(color: Color, center: Offset, radius: Float) {
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius), radius, center)
}

private fun DrawScope.drawAurora() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF050A1F), Color(0xFF0B1638), Color(0xFF02040C))))
    val unit = min(size.width, size.height)
    blob(Color(0xFF1DE9B6).copy(alpha = 0.85f), Offset(size.width * 0.22f, size.height * 0.3f), unit * 0.55f)
    blob(Color(0xFF7C4DFF).copy(alpha = 0.8f), Offset(size.width * 0.7f, size.height * 0.22f), unit * 0.6f)
    blob(Color(0xFF00B0FF).copy(alpha = 0.7f), Offset(size.width * 0.55f, size.height * 0.75f), unit * 0.5f)
    blob(Color(0xFFFF4081).copy(alpha = 0.55f), Offset(size.width * 0.9f, size.height * 0.85f), unit * 0.4f)
    var x = -size.height
    while (x < size.width) {
        drawLine(Color.White.copy(alpha = 0.07f), Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = unit * 0.006f)
        x += unit * 0.06f
    }
    for (i in 0 until 90) {
        val px = ((i * 7919) % 1000) / 1000f * size.width
        val py = ((i * 104729) % 1000) / 1000f * size.height
        drawCircle(Color.White.copy(alpha = 0.6f), unit * (0.0015f + (i % 3) * 0.001f), Offset(px, py))
    }
}

private fun DrawScope.drawSunset() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF2B1055), Color(0xFFD7385E), Color(0xFFFF9A3C), Color(0xFFFFD36E))))
    val unit = min(size.width, size.height)
    val sun = Offset(size.width * 0.5f, size.height * 0.62f)
    blob(Color(0xFFFFF3B0), sun, unit * 0.45f)
    drawCircle(Color(0xFFFFF6D5), unit * 0.14f, sun)
    val horizon = size.height * 0.7f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3A1C71), Color(0xFF120A2A)), startY = horizon, endY = size.height), Offset(0f, horizon))
    var y = horizon + unit * 0.02f
    var band = 0
    while (y < size.height) {
        val half = size.width * (0.08f + band * 0.035f)
        drawLine(Color(0xFFFFC371).copy(alpha = 0.7f - band * 0.04f), Offset(sun.x - half, y), Offset(sun.x + half, y), strokeWidth = unit * 0.008f)
        y += unit * (0.025f + band * 0.006f)
        band++
    }
}

private fun DrawScope.drawBlueprint() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF0D47A1), Color(0xFF002171), Color(0xFF1A0B3D)), Offset.Zero, Offset(size.width, size.height)))
    val unit = min(size.width, size.height)
    val step = unit * 0.05f
    var x = 0f
    var column = 0
    while (x < size.width) {
        drawLine(Color.White.copy(alpha = if (column % 5 == 0) 0.22f else 0.08f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
        x += step; column++
    }
    var y = 0f
    var row = 0
    while (y < size.height) {
        drawLine(Color.White.copy(alpha = if (row % 5 == 0) 0.22f else 0.08f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
        y += step; row++
    }
    val colors = listOf(Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFF69F0AE), Color(0xFF40C4FF), Color(0xFFE040FB))
    for (i in 0 until 14) {
        val center = Offset(((i * 3571) % 1000) / 1000f * size.width, ((i * 6007) % 1000) / 1000f * size.height)
        val radius = unit * (0.03f + (i % 4) * 0.02f)
        val color = colors[i % colors.size]
        if (i % 2 == 0) drawCircle(color.copy(alpha = 0.85f), radius, center)
        else drawCircle(color, radius, center, style = Stroke(width = unit * 0.008f))
    }
}
