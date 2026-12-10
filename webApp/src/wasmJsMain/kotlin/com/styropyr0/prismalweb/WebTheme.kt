package com.styropyr0.prismalweb

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.styropyr0.prismaltest.resources.Res
import com.styropyr0.prismaltest.resources.prismal_logo
import org.jetbrains.compose.resources.painterResource

internal val LocalWebFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

internal val DefaultAccent = Color(0xFF0A84FF)

internal val LocalAccent = compositionLocalOf { DefaultAccent }

internal class WebPalette(
    val text: Color,
    val secondary: Color,
    val tertiary: Color,
    val hairline: Color,
    val pill: Color,
    val accent: Color,
    val gradient: List<Color>,
)

@Composable
internal fun rememberWebPalette(): WebPalette {
    val dark = isSystemInDarkTheme()
    val accent = LocalAccent.current
    return remember(dark, accent) {
        if (dark) {
            WebPalette(
                text = Color(0xFFF5F5F7),
                secondary = Color(0xFFF5F5F7).copy(alpha = 0.68f),
                tertiary = Color(0xFFF5F5F7).copy(alpha = 0.46f),
                hairline = Color.White.copy(alpha = 0.14f),
                pill = Color.White.copy(alpha = 0.12f),
                accent = accent,
                gradient = listOf(Color(0xFF8FD3FF), Color(0xFFB9A6FF), Color(0xFFFFA8D5)),
            )
        } else {
            WebPalette(
                text = Color(0xFF0B0B0F),
                secondary = Color(0xFF0B0B0F).copy(alpha = 0.64f),
                tertiary = Color(0xFF0B0B0F).copy(alpha = 0.44f),
                hairline = Color.Black.copy(alpha = 0.10f),
                pill = Color.White.copy(alpha = 0.62f),
                accent = accent,
                gradient = listOf(Color(0xFF1E66F5), Color(0xFF7B3FF2), Color(0xFFD63384)),
            )
        }
    }
}

@Composable
internal fun webTextStyle(size: TextUnit, weight: FontWeight = FontWeight.Normal, color: Color = Color.Unspecified): TextStyle =
    TextStyle(fontFamily = LocalWebFont.current, fontSize = size, fontWeight = weight, color = color)

@Composable
internal fun PrismalLogo(size: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(Res.drawable.prismal_logo), contentDescription = "Prismal", modifier = modifier.size(size))
}
