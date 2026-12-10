package com.styropyr0.prismalweb

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.components.PrismalGlassButton
import com.styropyr0.prismal.components.PrismalGlassMenu
import com.styropyr0.prismal.components.PrismalGlassMenuItem
import com.styropyr0.prismal.components.PrismalGlassSlider
import com.styropyr0.prismal.components.prismalMenuAnchor
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.shapes.PrismalCapsule
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismaltest.PlaygroundWallpaper
import kotlin.math.roundToInt

@Composable
private fun IconGlassButton(icon: ImageVector, description: String, backdrop: PrismalBackdrop, tint: Color, onClick: () -> Unit) {
    PrismalGlassButton(
        onClick = onClick,
        backdrop = backdrop,
        height = 52.dp,
        shape = { PrismalCapsule() },
        contentPadding = PaddingValues(0.dp),
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.width(52.dp)
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(21.dp))
    }
}

@Composable
internal fun IconButtonsCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    var liked by remember { mutableStateOf(false) }
    var added by remember { mutableIntStateOf(0) }
    var shared by remember { mutableIntStateOf(0) }
    GlassCard(backdrop, "Icon buttons", modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconGlassButton(if (liked) F7.HeartFill else F7.Heart, "Like", backdrop, if (liked) Color(0xFFFF375F) else palette.text) { liked = !liked }
            IconGlassButton(F7.Share, "Share", backdrop, palette.text) { shared++ }
            IconGlassButton(F7.Plus, "Add", backdrop, palette.text) { added++ }
            IconGlassButton(F7.Gear, "Settings", backdrop, palette.text) {}
        }
        Spacer(Modifier.height(18.dp))
        Text("${if (liked) "Liked" else "Not liked"} · shared $shared · added $added", color = palette.secondary, fontSize = 15.sp)
    }
}

@Composable
internal fun MenuCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    val options = listOf("Newest", "Oldest", "Most popular", "Alphabetical")
    var selected by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var anchor by remember { mutableStateOf(Rect.Zero) }
    GlassCard(backdrop, "Menu", modifier) {
        PrismalGlassButton(
            onClick = { open = true },
            backdrop = backdrop,
            modifier = Modifier.prismalMenuAnchor { anchor = it }
        ) {
            Text("Sort: ${options[selected]}", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
            Spacer(Modifier.width(8.dp))
            Icon(F7.ChevronDown, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("A glass dropdown anchored to its button.", color = palette.secondary, fontSize = 15.sp)
    }
    PrismalGlassMenu(expanded = open, onDismissRequest = { open = false }, anchorBounds = anchor, backdrop = backdrop, width = 220.dp, effects = sceneGlassEffects(), specular = sceneSpecular()) {
        options.forEachIndexed { index, option ->
            PrismalGlassMenuItem(option, onClick = { selected = index; open = false }, selected = index == selected, textStyle = webTextStyle(16.sp), selectedColor = palette.accent)
        }
    }
}

@Composable
internal fun MediaPlayerCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    var position by remember { mutableFloatStateOf(0.32f) }
    var playing by remember { mutableStateOf(false) }
    var track by remember { mutableIntStateOf(0) }
    val tracks = listOf("Refraction" to "Prismal", "Caustics" to "Skia Ensemble", "Specular" to "The Shaders")
    val minutes = (position * 214).toInt()
    GlassCard(backdrop, "Now playing", modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tracks[track].first, color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("  ·  ${tracks[track].second}", color = palette.secondary, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text("${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}", color = palette.secondary, fontSize = 14.sp)
        }
        Spacer(Modifier.height(6.dp))
        PrismalGlassSlider(value = { position }, onValueChange = { position = it }, valueRange = 0f..1f, visibilityThreshold = 0.001f, backdrop = backdrop, accentColor = LocalAccent.current)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconGlassButton(F7.Backward, "Previous", backdrop, palette.text) { track = (track + tracks.size - 1) % tracks.size; position = 0f }
            Spacer(Modifier.width(14.dp))
            PrismalGlassButton(
                onClick = { playing = !playing },
                backdrop = backdrop,
                height = 52.dp,
                shape = { PrismalCapsule() },
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.width(72.dp)
            ) {
                Icon(if (playing) F7.Pause else F7.Play, contentDescription = if (playing) "Pause" else "Play", tint = palette.text, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            IconGlassButton(F7.Forward, "Next", backdrop, palette.text) { track = (track + 1) % tracks.size; position = 0f }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChipsCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    val chips = listOf("Blur", "Refraction", "Dispersion", "Specular", "Vibrancy", "Depth")
    var picked by remember { mutableStateOf(setOf("Blur", "Refraction")) }
    GlassCard(backdrop, "Filter chips · ${picked.size} on", modifier) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            chips.forEach { chip ->
                val on = chip in picked
                PrismalGlassButton(
                    onClick = { picked = if (on) picked - chip else picked + chip },
                    backdrop = backdrop,
                    height = 38.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    if (on) {
                        Icon(F7.Checkmark, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(chip, color = if (on) palette.accent else palette.text, fontSize = 14.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BackgroundPicker(
    backdrop: PrismalBackdrop,
    selected: WallpaperChoice,
    upload: PlaygroundWallpaper,
    onSelect: (WallpaperChoice) -> Unit,
    dim: Float,
    onDimChange: (Float) -> Unit,
) {
    val palette = rememberWebPalette()
    GlassCard(backdrop, "Background · ${selected.label}", Modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            WallpaperChoice.entries.forEach { choice ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        Modifier
                            .size(width = 150.dp, height = 96.dp)
                            .clip(shape)
                            .border(if (choice == selected) 2.5.dp else 1.dp, if (choice == selected) palette.accent else palette.hairline, shape)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                if (choice == WallpaperChoice.Custom) upload.pick()
                                onSelect(choice)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (choice != WallpaperChoice.Custom || upload.hasCustomImage) {
                            Wallpaper(choice, upload, Modifier.fillMaxSize())
                        } else {
                            Box(Modifier.fillMaxSize().drawPrismalGlass(backdrop = backdrop, shape = { PrismalRoundedRectangle(18.dp) }, effects = sceneGlassEffects(), specular = sceneSpecular(), depthShadow = sceneDepthShadow()))
                            Icon(F7.Plus, contentDescription = "Upload image", tint = palette.text, modifier = Modifier.size(26.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(if (choice == WallpaperChoice.Custom && upload.hasCustomImage) "Your image · change" else if (choice == WallpaperChoice.Custom) "Upload image" else choice.label, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Box(Modifier.widthIn(max = 520.dp)) {
            Column {
                SliderRow("Background darkness", "${(dim * 100).roundToInt()}%", dim, 0f..0.9f, onDimChange, backdrop, palette)
            }
        }
    }
}
