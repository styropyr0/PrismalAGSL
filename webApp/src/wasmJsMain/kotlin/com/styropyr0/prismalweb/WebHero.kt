package com.styropyr0.prismalweb

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.components.PrismalGlassButton
import com.styropyr0.prismal.components.PrismalSegmentedControl
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import kotlin.math.roundToInt

private val HeroWideBreakpoint = 1000.dp

@Composable
internal fun Hero(backdrop: PrismalBackdrop, repositoryUrl: String, onExplore: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= HeroWideBreakpoint) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HeroCopy(backdrop, repositoryUrl, onExplore, centered = false, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(40.dp))
                HeroShowcase(backdrop)
            }
        } else {
            HeroCopy(backdrop, repositoryUrl, onExplore, centered = true, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun HeroCopy(
    backdrop: PrismalBackdrop,
    repositoryUrl: String,
    onExplore: () -> Unit,
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = rememberWebPalette()
    val uriHandler = LocalUriHandler.current
    val align = if (centered) TextAlign.Center else TextAlign.Start
    Column(modifier, horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        Text(
            "COMPOSE MULTIPLATFORM · AGSL · SKIA",
            color = palette.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.14.em
        )
        Spacer(Modifier.height(22.dp))
        val titleSize = if (centered) 54.sp else 72.sp
        Text(
            buildAnnotatedString {
                append("Liquid glass,\n")
                withStyle(SpanStyle(brush = Brush.linearGradient(palette.gradient))) {
                    append("everywhere.")
                }
            },
            color = palette.text,
            fontSize = titleSize,
            lineHeight = titleSize * 1.02f,
            letterSpacing = (-0.045).em,
            fontWeight = FontWeight.Bold,
            textAlign = align
        )
        Spacer(Modifier.height(24.dp))
        Text(
            "Backdrop blur, edge refraction, specular light and a full set of interactive glass controls. " +
                "One Compose API, rendered by AGSL on Android and Skia on iOS, desktop and the web.",
            color = palette.secondary,
            fontSize = 19.sp,
            lineHeight = 30.sp,
            textAlign = align,
            modifier = Modifier.widthIn(max = 540.dp)
        )
        Spacer(Modifier.height(36.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PrismalGlassButton(
                onClick = onExplore,
                backdrop = backdrop,
                height = 52.dp,
                contentPadding = PaddingValues(horizontal = 26.dp),
                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
            ) {
                Text("Explore components", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Text("→", color = palette.secondary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            PrismalGlassButton(
                onClick = { uriHandler.openUri(repositoryUrl) },
                backdrop = backdrop,
                height = 52.dp,
                contentPadding = PaddingValues(horizontal = 26.dp),
                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
            ) {
                Text("View on GitHub", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(44.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
            HeroStat("16+", "glass components")
            HeroStat("4", "platforms")
            HeroStat("1", "shared API")
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String) {
    val palette = rememberWebPalette()
    Column {
        Text(value, color = palette.text, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.03).em)
        Spacer(Modifier.height(2.dp))
        Text(label, color = palette.secondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun HeroShowcase(backdrop: PrismalBackdrop) {
    val palette = rememberWebPalette()

    var segment by remember { mutableIntStateOf(0) }
    var glass by remember { mutableStateOf(true) }
    var intensity by remember { mutableFloatStateOf(0.62f) }

    Box(Modifier.size(width = 500.dp, height = 500.dp)) {
        Box(Modifier.offset(x = 120.dp).width(300.dp)) {
            PrismalSegmentedControl(
                labels = listOf("Light", "Dark", "Auto"),
                selectedIndex = segment,
                onSelected = { segment = it },
                backdrop = backdrop,
                textStyle = webTextStyle(15.sp, FontWeight.SemiBold),
                textColor = palette.text
            )
        }
        MediaPlayerCard(
            backdrop,
            Modifier
                .offset(y = 84.dp)
                .width(350.dp)
        )
        GlassCard(
            backdrop,
            "Material",
            Modifier
                .offset(x = 160.dp, y = 300.dp)
                .width(340.dp)
        ) {
            ToggleRow("Liquid glass", glass, { glass = it }, backdrop, palette)
            Spacer(Modifier.height(14.dp))
            SliderRow("Intensity", "${(intensity * 100).roundToInt()}%", intensity, 0f..1f, { intensity = it }, backdrop, palette)
        }
    }
}

private class Feature(val icon: ImageVector, val title: String, val body: String)

private val Features = listOf(
    Feature(F7.Drop, "Real refraction", "Edges bend the backdrop like thick glass, with optional chromatic dispersion and depth."),
    Feature(F7.Sparkles, "Specular light", "Directional and ambient rim light that reacts to shape, size and theme."),
    Feature(F7.HandDraw, "Physical motion", "Droplets stretch, squash and spring under your finger, with haptics where available."),
    Feature(F7.Stack, "One API", "The same composables on Android, iOS, desktop and the web. No platform forks."),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeatureStrip(backdrop: PrismalBackdrop) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= 1000.dp -> 4
            maxWidth >= 560.dp -> 2
            else -> 1
        }
        val cardWidth = (maxWidth - GridGap * (columns - 1)) / columns - 1.dp
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(GridGap),
            verticalArrangement = Arrangement.spacedBy(GridGap),
            maxItemsInEachRow = columns
        ) {
            Features.forEach { FeatureCard(backdrop, it, cardWidth) }
        }
    }
}

@Composable
private fun FeatureCard(backdrop: PrismalBackdrop, feature: Feature, width: Dp) {
    val palette = rememberWebPalette()
    Column(
        Modifier
            .width(width)
            .height(200.dp)
            .drawPrismalGlass(
                backdrop = backdrop,
                shape = { PrismalRoundedRectangle(26.dp) },
                effects = sceneGlassEffects(),
                specular = sceneSpecular(),
                depthShadow = sceneDepthShadow()
            )
            .padding(24.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(palette.gradient.map { it.copy(alpha = 0.9f) })),
            contentAlignment = Alignment.Center
        ) {
            Icon(feature.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(feature.title, color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.01).em)
        Spacer(Modifier.height(8.dp))
        Text(feature.body, color = palette.secondary, fontSize = 14.sp, lineHeight = 21.sp)
    }
}
