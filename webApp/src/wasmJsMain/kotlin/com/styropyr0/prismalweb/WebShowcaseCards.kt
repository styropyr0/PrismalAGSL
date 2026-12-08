package com.styropyr0.prismalweb

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.PrismalDefaultTintAlpha
import com.styropyr0.prismal.components.PrismalGlassBottomTab
import com.styropyr0.prismal.components.PrismalGlassBottomTabs
import com.styropyr0.prismal.components.PrismalGlassButton
import com.styropyr0.prismal.components.PrismalGlassMenu
import com.styropyr0.prismal.components.PrismalGlassMenuItem
import com.styropyr0.prismal.components.PrismalGlassProgressBar
import com.styropyr0.prismal.components.PrismalGlassSlider
import com.styropyr0.prismal.components.prismalMenuAnchor
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.shapes.PrismalCapsule
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismaltest.PlaygroundWallpaper

private val Accent = Color(0xFF0A84FF)

@Composable
internal fun TabBarCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf(Icons.Filled.Home to "Home", Icons.Filled.Search to "Search", Icons.Filled.Star to "Saved", Icons.Filled.Person to "Profile")
    GlassCard(backdrop, "Tab bar · ${tabs[tab].second}", modifier) {
        PrismalGlassBottomTabs(
            selectedTabIndex = { tab },
            onTabSelected = { tab = it },
            backdrop = backdrop,
            tabsCount = tabs.size
        ) {
            tabs.forEachIndexed { index, (icon, label) ->
                PrismalGlassBottomTab(onClick = { tab = index }) {
                    Icon(icon, contentDescription = label, tint = palette.text, modifier = Modifier.size(22.dp))
                    Text(label, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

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
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(24.dp))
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
            IconGlassButton(if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Like", backdrop, if (liked) Color(0xFFFF375F) else palette.text) { liked = !liked }
            IconGlassButton(Icons.Filled.Share, "Share", backdrop, palette.text) { shared++ }
            IconGlassButton(Icons.Filled.Add, "Add", backdrop, palette.text) { added++ }
            IconGlassButton(Icons.Filled.Settings, "Settings", backdrop, palette.text) {}
        }
        Spacer(Modifier.height(18.dp))
        Text("${if (liked) "Liked" else "Not liked"} · shared $shared · added $added", color = palette.secondary, fontSize = 15.sp)
    }
}

@Composable
internal fun ProgressCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    val transition = rememberInfiniteTransition(label = "upload")
    val upload by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "upload"
    )
    GlassCard(backdrop, "Progress", modifier) {
        Text("Uploading · ${(upload * 100).toInt()}%", color = palette.text, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        PrismalGlassProgressBar(progress = { upload }, backdrop = backdrop)
        Spacer(Modifier.height(22.dp))
        Text("Syncing", color = palette.text, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        PrismalGlassProgressBar(progress = { 0f }, backdrop = backdrop, indeterminate = true)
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
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = palette.text, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("A glass dropdown anchored to its button.", color = palette.secondary, fontSize = 15.sp)
    }
    PrismalGlassMenu(expanded = open, onDismissRequest = { open = false }, anchorBounds = anchor, backdrop = backdrop, width = 220.dp, effects = sceneGlassEffects(), specular = sceneSpecular()) {
        options.forEachIndexed { index, option ->
            PrismalGlassMenuItem(option, onClick = { selected = index; open = false }, selected = index == selected)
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
        PrismalGlassSlider(value = { position }, onValueChange = { position = it }, valueRange = 0f..1f, visibilityThreshold = 0.001f, backdrop = backdrop)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconGlassButton(Icons.Filled.KeyboardArrowLeft, "Previous", backdrop, palette.text) { track = (track + tracks.size - 1) % tracks.size; position = 0f }
            Spacer(Modifier.width(14.dp))
            PrismalGlassButton(
                onClick = { playing = !playing },
                backdrop = backdrop,
                height = 52.dp,
                shape = { PrismalCapsule() },
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.Center,
                tint = Accent,
                modifier = Modifier.width(72.dp)
            ) {
                if (playing) Text("❚❚", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                else Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            IconGlassButton(Icons.Filled.KeyboardArrowRight, "Next", backdrop, palette.text) { track = (track + 1) % tracks.size; position = 0f }
        }
    }
}

@Composable
internal fun SearchFieldCard(backdrop: PrismalBackdrop, modifier: Modifier) {
    val palette = rememberWebPalette()
    val sceneEffects = sceneGlassEffects()
    var query by remember { mutableStateOf("") }
    val results = listOf("Segmented control", "Slider", "Range slider", "Stepper", "Toggle", "Text magnifier", "Ruler selector")
        .filter { query.isNotBlank() && it.contains(query.trim(), ignoreCase = true) }
    GlassCard(backdrop, "Search field", modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .drawPrismalGlass(backdrop = backdrop, shape = { PrismalCapsule() }, effects = sceneEffects, specular = sceneSpecular(), depthShadow = sceneDepthShadow())
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Search components", color = palette.secondary, fontSize = 16.sp)
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.text, fontSize = 16.sp),
                    cursorBrush = SolidColor(Accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            when {
                query.isBlank() -> "Try “slider” or “toggle”."
                results.isEmpty() -> "No matches"
                else -> results.joinToString(" · ")
            },
            color = palette.secondary,
            fontSize = 15.sp,
            maxLines = 2
        )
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
                    tint = if (on) Accent else Color.Unspecified,
                    tintAlpha = if (on) 0.85f else PrismalDefaultTintAlpha,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    if (on) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(chip, color = if (on) Color.White else palette.text, fontSize = 14.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium)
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
                            .border(if (choice == selected) 3.dp else 1.dp, if (choice == selected) Color.White else Color.White.copy(alpha = 0.3f), shape)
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
                            Icon(Icons.Filled.Add, contentDescription = "Upload image", tint = palette.text, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(if (choice == WallpaperChoice.Custom && upload.hasCustomImage) "Your image · change" else if (choice == WallpaperChoice.Custom) "Upload image" else choice.label, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
