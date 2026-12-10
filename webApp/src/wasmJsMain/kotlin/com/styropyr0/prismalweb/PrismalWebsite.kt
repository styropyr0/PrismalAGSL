package com.styropyr0.prismalweb

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.PrismalGlass
import com.styropyr0.prismal.components.LocalPrismalParentGlassLayer
import com.styropyr0.prismal.components.PrismalGlassBottomTab
import com.styropyr0.prismal.components.PrismalGlassBottomTabs
import com.styropyr0.prismal.components.PrismalGlassButton
import com.styropyr0.prismal.components.PrismalGlassProgressBar
import com.styropyr0.prismal.components.PrismalGlassSlider
import com.styropyr0.prismal.components.PrismalGlassStepper
import com.styropyr0.prismal.components.PrismalGlassToggle
import com.styropyr0.prismal.components.PrismalHorizontalSelector
import com.styropyr0.prismal.components.PrismalRangeSlider
import com.styropyr0.prismal.components.PrismalSegmentedControl
import com.styropyr0.prismal.components.PrismalTextMagnifierHost
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.shapes.PrismalCapsule
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import com.styropyr0.prismaltest.formatFixed
import com.styropyr0.prismaltest.rememberPlaygroundStore
import com.styropyr0.prismaltest.rememberPlaygroundWallpaper
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val RepositoryUrl = "https://github.com/styropyr0/PrismalAGSL"
private val ContentMaxWidth = 1180.dp
internal val GridGap = 20.dp

private enum class Section(val label: String, val eyebrow: String) {
    Components("Components", "01 · Components"),
    Magnifier("Magnifier", "02 · Magnifier"),
    Background("Backdrops", "03 · Backdrops"),
    Playground("Playground", "04 · Playground"),
}

private const val WallpaperKey = "web.wallpaper"
private const val LibraryVersion = "1.0.8"

private val TabLabelStyle = TextStyle(
    fontSize = 10.sp,
    lineHeight = 11.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)
)

private const val DimKey = "web.dim"
private const val AccentKey = "web.accent"

private val NavigationTabs: List<Pair<ImageVector, String>> = listOf(
    F7.House to "Home",
    F7.Grid to Section.Components.label,
    F7.Search to Section.Magnifier.label,
    F7.Photo to Section.Background.label,
    F7.Sliders to Section.Playground.label,
)

@Composable
fun PrismalWebsite() {
    val backdrop = rememberPrismalGlassLayer()
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val sectionOffsets = remember { mutableStateMapOf<Section, Int>() }
    var pinnedTab by remember { mutableStateOf<Int?>(null) }
    val activeTab by remember {
        derivedStateOf {
            pinnedTab ?: run {
                val scroll = scrollState.value
                if (scrollState.maxValue > 0 && scroll >= scrollState.maxValue - 4) {
                    Section.entries.size
                } else {
                    Section.entries.indexOfLast { section ->
                        sectionOffsets[section]?.let { scroll >= it - 4 } == true
                    } + 1
                }
            }
        }
    }
    val selectTab: (Int) -> Unit = { tab ->
        val target = if (tab == 0) 0 else sectionOffsets[Section.entries[tab - 1]]
        if (target != null) {
            pinnedTab = tab
            scope.launch {
                try {
                    scrollState.animateScrollTo(target)
                } finally {
                    pinnedTab = null
                }
            }
        }
    }
    val dark = isSystemInDarkTheme()
    val store = rememberPlaygroundStore()
    val upload = rememberPlaygroundWallpaper()
    var wallpaper by remember {
        val saved = WallpaperChoice.entries.getOrNull(store.getInt(WallpaperKey, -1))
        mutableStateOf(saved?.takeIf { it != WallpaperChoice.Custom } ?: if (dark) WallpaperChoice.Ocean else WallpaperChoice.Shore)
    }
    val selectWallpaper: (WallpaperChoice) -> Unit = {
        wallpaper = it
        store.putInt(WallpaperKey, it.ordinal)
    }
    val scrim = if (dark) Color(0xFF05060A) else Color(0xFFF7F8FB)
    var dim by remember { mutableFloatStateOf(store.getFloat(DimKey, if (dark) 0.55f else 0.45f)) }
    val setDim: (Float) -> Unit = {
        dim = it
        store.putFloat(DimKey, it)
    }
    var accent by remember { mutableStateOf(Color(store.getInt(AccentKey, DefaultAccent.toArgb()))) }
    val setAccent: (Color) -> Unit = {
        accent = it
        store.putInt(AccentKey, it.toArgb())
    }

    val pageLayer = rememberPrismalGlassLayer()
    val lensSettings = remember { LensSettings() }

    CompositionLocalProvider(LocalLensSettings provides lensSettings, LocalAccent provides accent) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().prismalGlassLayer(pageLayer)) {
                Box(Modifier.fillMaxSize().prismalGlassLayer(backdrop)) {
                    Wallpaper(wallpaper, upload, Modifier.fillMaxSize())
                    Box(Modifier.fillMaxSize().drawBehind { drawRect(scrim.copy(alpha = dim)) })
                }

                Column(
                    Modifier.fillMaxSize().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth().padding(horizontal = 32.dp)
                    ) {
                        Spacer(Modifier.height(150.dp))
                        Hero(backdrop, RepositoryUrl, onExplore = { selectTab(1) })
                        Spacer(Modifier.height(110.dp))
                        FeatureStrip(backdrop)
                        Spacer(Modifier.height(150.dp))
                        PageSection(Section.Components, "Every control, made of glass", "Live components rendered by Skia from the same shaders that run as AGSL on Android.", sectionOffsets) {
                            ComponentGrid(backdrop)
                        }
                        PageSection(Section.Magnifier, "A liquid text loupe", "Click into the text and drag to move the cursor or select. The loupe follows your pointer and magnifies what's underneath.", sectionOffsets) {
                            MagnifierDemo(backdrop)
                        }
                        PageSection(Section.Background, "Glass reads its surroundings", "Swap the wallpaper or drop in your own image and watch every surface on the page adapt.", sectionOffsets) {
                            BackgroundPicker(backdrop, wallpaper, upload, selectWallpaper, dim, setDim)
                        }
                        PageSection(Section.Playground, "Tune the material", "Drag the lens around and adjust refraction, color and edges live. Every glass surface on the page follows along.", sectionOffsets) {
                            LensPlayground(backdrop, accent, setAccent)
                        }
                        Footer(onTop = { selectTab(0) })
                    }
                }
            }

            TopBar(
                backdrop = pageLayer,
                activeTab = { activeTab },
                onSelectTab = selectTab,
                dim = dim,
                onDimChange = setDim,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun TopBar(
    backdrop: PrismalBackdrop,
    activeTab: () -> Int,
    onSelectTab: (Int) -> Unit,
    dim: Float,
    onDimChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = rememberWebPalette()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val tabsOnTop = maxWidth >= 900.dp
        val showWideSlider = maxWidth >= 1100.dp
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp, start = 24.dp, end = 24.dp)
                .widthIn(max = ContentMaxWidth - 40.dp)
                .fillMaxWidth()
                .height(64.dp)
        ) {
            GlassPill(backdrop, Modifier.align(Alignment.CenterStart)) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelectTab(0) }
                        .padding(start = 14.dp, end = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrismalLogo(36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Prismal", color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em)
                }
            }
            if (tabsOnTop) {
                SectionTabs(backdrop, activeTab, onSelectTab, Modifier.align(Alignment.Center).width(400.dp))
            }
            GlassPill(backdrop, Modifier.align(Alignment.CenterEnd)) {
                Row(Modifier.padding(start = 20.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(F7.Sun, contentDescription = "Background darkness", tint = palette.secondary, modifier = Modifier.size(20.dp))
                    PrismalGlassSlider(
                        value = { dim },
                        onValueChange = onDimChange,
                        valueRange = 0f..0.9f,
                        visibilityThreshold = 0.001f,
                        backdrop = backdrop,
                        modifier = Modifier.width(if (showWideSlider) 160.dp else 110.dp).padding(horizontal = 12.dp),
                        accentColor = LocalAccent.current
                    )
                }
            }
        }
        if (!tabsOnTop) {
            SectionTabs(
                backdrop,
                activeTab,
                onSelectTab,
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
                    .width(minOf(maxWidth - 32.dp, 400.dp))
            )
        }
    }
}

@Composable
private fun GlassPill(backdrop: PrismalBackdrop, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val pillLayer = rememberPrismalGlassLayer()
    CompositionLocalProvider(LocalPrismalParentGlassLayer provides pillLayer) {
        Box(
            modifier
                .height(64.dp)
                .drawPrismalGlass(
                    backdrop = backdrop,
                    shape = { PrismalCapsule() },
                    effects = sceneGlassEffects(),
                    specular = sceneSpecular(),
                    depthShadow = sceneDepthShadow(),
                    nestedGlassSource = pillLayer
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
private fun SectionTabs(
    backdrop: PrismalBackdrop,
    activeTab: () -> Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = rememberWebPalette()
    PrismalGlassBottomTabs(
        selectedTabIndex = activeTab,
        onTabSelected = { if (it != activeTab()) onSelectTab(it) },
        backdrop = backdrop,
        tabsCount = NavigationTabs.size,
        specular = sceneSpecular(),
        blurRadius = 10.dp,
        dropletContentScaleX = 0.97f,
        dropletContentScaleY = 0.97f,
        renderWithLowOverhead = false,
        modifier = modifier,
        dropletContentTint = LocalAccent.current
    ) {
        NavigationTabs.forEachIndexed { index, (icon, label) ->
            PrismalGlassBottomTab(
                onClick = { onSelectTab(index) },
                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(icon, contentDescription = label, tint = palette.text, modifier = Modifier.size(25.dp))
                Text(label, style = TabLabelStyle.copy(fontFamily = LocalWebFont.current), color = palette.text, maxLines = 1)
            }
        }
    }
}

@Composable
private fun PageSection(
    section: Section,
    title: String,
    subtitle: String,
    offsets: MutableMap<Section, Int>,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = rememberWebPalette()
    val density = LocalDensity.current
    Column(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                offsets[section] = (it.positionInParent().y - with(density) { 112.dp.toPx() }).roundToInt().coerceAtLeast(0)
            }
            .padding(bottom = 144.dp)
    ) {
        Text(section.eyebrow.uppercase(), color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.12.em)
        Spacer(Modifier.height(14.dp))
        Text(title, color = palette.text, fontSize = 44.sp, lineHeight = 50.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.035).em)
        Spacer(Modifier.height(14.dp))
        Text(subtitle, color = palette.secondary, fontSize = 18.sp, lineHeight = 28.sp, modifier = Modifier.widthIn(max = 660.dp))
        Spacer(Modifier.height(44.dp))
        content()
    }
}

@Composable
internal fun GlassCard(
    backdrop: PrismalBackdrop,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = rememberWebPalette()
    val cardLayer = rememberPrismalGlassLayer()
    CompositionLocalProvider(LocalPrismalParentGlassLayer provides cardLayer) {
        Column(
            modifier
                .drawPrismalGlass(
                    backdrop = backdrop,
                    shape = { PrismalRoundedRectangle(26.dp) },
                    effects = sceneGlassEffects(),
                    specular = sceneSpecular(),
                    depthShadow = sceneDepthShadow(),
                    nestedGlassSource = cardLayer
                )
                .padding(24.dp)
        ) {
            Text(title.uppercase(), color = palette.secondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.em)
            Spacer(Modifier.height(20.dp))
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComponentGrid(backdrop: PrismalBackdrop) {
    val palette = rememberWebPalette()
    var segment by remember { mutableIntStateOf(1) }
    var toggled by remember { mutableStateOf(true) }
    var notifications by remember { mutableStateOf(false) }
    var level by remember { mutableFloatStateOf(0.45f) }
    var range by remember { mutableStateOf(200f..650f) }
    var stepper by remember { mutableIntStateOf(3) }
    var mode by remember { mutableIntStateOf(1) }
    val sceneEffects = sceneGlassEffects()
    val labelStyle = webTextStyle(15.sp, FontWeight.SemiBold)

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = (maxWidth / 340.dp).toInt().coerceIn(1, 3)
        val cardWidth = (maxWidth - GridGap * (columns - 1)) / columns - 1.dp
        val card = Modifier.width(cardWidth).height(196.dp)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(GridGap),
            verticalArrangement = Arrangement.spacedBy(GridGap),
            maxItemsInEachRow = columns
        ) {
            GlassCard(backdrop, "Segmented control", card) {
                PrismalSegmentedControl(
                    labels = listOf("Quarks", "Proton", "Atom"),
                    selectedIndex = segment,
                    onSelected = { segment = it },
                    backdrop = backdrop,
                    textStyle = webTextStyle(15.sp, FontWeight.SemiBold),
                    textColor = palette.text
                )
            }
            GlassCard(backdrop, "Toggles", card) {
                ToggleRow("Liquid glass", toggled, { toggled = it }, backdrop, palette)
                Spacer(Modifier.height(16.dp))
                ToggleRow("Notifications", notifications, { notifications = it }, backdrop, palette)
            }
            GlassCard(backdrop, "Slider · ${(level * 100).formatFixed(0)}%", card) {
                PrismalGlassSlider(
                    value = { level },
                    onValueChange = { level = it },
                    valueRange = 0f..1f,
                    visibilityThreshold = 0.001f,
                    backdrop = backdrop,
                    accentColor = LocalAccent.current
                )
                Spacer(Modifier.height(28.dp))
                PrismalGlassProgressBar(progress = { level }, backdrop = backdrop, accentColor = LocalAccent.current)
            }
            GlassCard(backdrop, "Range · $${range.start.roundToInt()} – $${range.endInclusive.roundToInt()}", card) {
                PrismalRangeSlider(
                    value = { range },
                    onValueChange = { range = it },
                    valueRange = 0f..1000f,
                    visibilityThreshold = 0.1f,
                    minDistance = 50f,
                    backdrop = backdrop,
                    accentColor = LocalAccent.current
                )
            }
            GlassCard(backdrop, "Stepper", card) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    PrismalGlassStepper(value = stepper, onValueChange = { stepper = it }, backdrop = backdrop, valueRange = 0..10, effects = { sceneEffects() }, specular = sceneSpecular())
                    Text("$stepper", color = palette.text, fontSize = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.03).em)
                }
            }
            GlassCard(backdrop, "Horizontal selector", card) {
                PrismalHorizontalSelector(
                    labels = listOf("Video", "Photo", "Portrait", "Pano"),
                    selectedIndex = mode,
                    onSelected = { mode = it },
                    backdrop = backdrop,
                    textStyle = labelStyle,
                    textColor = palette.text
                )
            }
            IconButtonsCard(backdrop, card)
            ChipsCard(backdrop, card)
            MenuCard(backdrop, card)
        }
    }
}

@Composable
internal fun ToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    backdrop: PrismalBackdrop,
    palette: WebPalette,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        PrismalGlassToggle(selected = { checked }, onSelect = onChange, backdrop = backdrop, accentColor = LocalAccent.current)
    }
}

@Composable
private fun MagnifierDemo(backdrop: PrismalBackdrop) {
    val palette = rememberWebPalette()
    var text by remember {
        mutableStateOf(
            "Prismal renders glass with runtime shaders: AGSL on Android and SkSL through Skia on iOS, " +
                "desktop and the web. Drag across this paragraph to select words and watch the liquid " +
                "loupe magnify the text under your pointer."
        )
    }
    GlassCard(backdrop, "Try it", Modifier.fillMaxWidth()) {
        PrismalTextMagnifierHost(backdrop = backdrop) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = webTextStyle(22.sp).copy(color = palette.text, lineHeight = 34.sp),
                cursorBrush = SolidColor(palette.text),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LensPlayground(backdrop: PrismalBackdrop, accent: Color, onAccentChange: (Color) -> Unit) {
    val palette = rememberWebPalette()
    val density = LocalDensity.current
    val settings = LocalLensSettings.current
    var lensOffset by remember { mutableStateOf(Offset(60f, 60f)) }
    val stageHeight = 440.dp
    val lensWidth = 300.dp
    val lensHeight = 200.dp

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = (maxWidth / 340.dp).toInt().coerceIn(1, 3)
        val cardWidth = (maxWidth - GridGap * (columns - 1)) / columns - 1.dp
        val stageWidth = if (columns > 1) maxWidth - cardWidth - GridGap - 1.dp else maxWidth
        Column(verticalArrangement = Arrangement.spacedBy(GridGap)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(GridGap),
                verticalArrangement = Arrangement.spacedBy(GridGap)
            ) {
                Box(Modifier.width(stageWidth).height(stageHeight)) {
                    Box(
                        Modifier
                            .offset { IntOffset(lensOffset.x.roundToInt(), lensOffset.y.roundToInt()) }
                            .size(lensWidth, lensHeight)
                            .pointerDrag { drag ->
                                val maxX = with(density) { (stageWidth - lensWidth).toPx() }
                                val maxY = with(density) { (stageHeight - lensHeight).toPx() }
                                lensOffset = Offset(
                                    (lensOffset.x + drag.x).coerceIn(0f, maxX.coerceAtLeast(0f)),
                                    (lensOffset.y + drag.y).coerceIn(0f, maxY.coerceAtLeast(0f))
                                )
                            }
                            .drawPrismalGlass(
                                backdrop = backdrop,
                                shape = { PrismalRoundedRectangle(settings.cornerRadius.dp) },
                                effects = sceneGlassEffects(),
                                specular = sceneSpecular(),
                                depthShadow = sceneDepthShadow()
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Drag me", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                GlassCard(backdrop, "Highlight color", Modifier.width(cardWidth)) {
                    ColorPicker(accent, onAccentChange)
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(GridGap),
                verticalArrangement = Arrangement.spacedBy(GridGap),
                maxItemsInEachRow = columns
            ) {
                GlassCard(backdrop, "Refraction", Modifier.width(cardWidth)) {
                    SliderRow("Blur", "${settings.blur.roundToInt()} pt", settings.blur, 0f..24f, { settings.blur = it }, backdrop, palette)
                    SliderRow("Refraction height", "${settings.refractionHeight.roundToInt()} pt", settings.refractionHeight, 0f..60f, { settings.refractionHeight = it }, backdrop, palette)
                    SliderRow("Refraction amount", "${settings.refractionAmount.roundToInt()} pt", settings.refractionAmount, 0f..80f, { settings.refractionAmount = it }, backdrop, palette)
                    SliderRow("Chromatic aberration", "${(settings.chromaticAberration * 100).roundToInt()}%", settings.chromaticAberration, 0f..1f, { settings.chromaticAberration = it }, backdrop, palette)
                    ToggleRow("Depth effect", settings.depthEffect, { settings.depthEffect = it }, backdrop, palette)
                }
                GlassCard(backdrop, "Color", Modifier.width(cardWidth)) {
                    SliderRow("Saturation", "${(settings.saturation * 100).roundToInt()}%", settings.saturation, 0f..3f, { settings.saturation = it }, backdrop, palette)
                    SliderRow("Brightness", signedPercent(settings.brightness), settings.brightness, -0.4f..0.4f, { settings.brightness = it }, backdrop, palette)
                    SliderRow("Contrast", "${(settings.contrast * 100).roundToInt()}%", settings.contrast, 0.5f..1.5f, { settings.contrast = it }, backdrop, palette)
                }
                GlassCard(backdrop, "Edge and shape", Modifier.width(cardWidth)) {
                    PrismalSegmentedControl(
                        labels = EdgeStyle.entries.map { it.label },
                        selectedIndex = settings.edgeStyle.ordinal,
                        onSelected = { settings.edgeStyle = EdgeStyle.entries[it] },
                        backdrop = backdrop,
                        textStyle = webTextStyle(13.sp, FontWeight.SemiBold),
                        textColor = palette.text,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                    SliderRow("Edge width", "${settings.edgeWidth.formatFixed(1)} pt", settings.edgeWidth, 0f..3f, { settings.edgeWidth = it }, backdrop, palette)
                    SliderRow("Shadow", "${(settings.shadow * 100).roundToInt()}%", settings.shadow, 0f..1f, { settings.shadow = it }, backdrop, palette)
                    SliderRow("Lens corner radius", "${settings.cornerRadius.roundToInt()} pt", settings.cornerRadius, 8f..100f, { settings.cornerRadius = it }, backdrop, palette)
                    PrismalGlassButton(onClick = settings::reset, backdrop = backdrop) {
                        Text("Reset", color = palette.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp))
                    }
                }
            }
        }
    }
}

private fun signedPercent(value: Float): String {
    val percent = (value * 100).roundToInt()
    return if (percent > 0) "+$percent%" else "$percent%"
}

@Composable
internal fun SliderRow(
    label: String,
    value: String,
    current: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    backdrop: PrismalBackdrop,
    palette: WebPalette,
) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(value, color = palette.secondary, fontSize = 14.sp)
    }
    PrismalGlassSlider(
        value = { current },
        onValueChange = onChange,
        valueRange = range,
        visibilityThreshold = 0.01f,
        backdrop = backdrop,
        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
        accentColor = LocalAccent.current
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Footer(onTop: () -> Unit) {
    val palette = rememberWebPalette()
    val uriHandler = LocalUriHandler.current
    Column(Modifier.fillMaxWidth().padding(bottom = 56.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.hairline))
        Spacer(Modifier.height(36.dp))
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PrismalLogo(30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Prismal", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.02).em)
                }
                Spacer(Modifier.height(10.dp))
                Text("Liquid glass for Compose Multiplatform.", color = palette.secondary, fontSize = 14.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                FooterLink("GitHub") { uriHandler.openUri(RepositoryUrl) }
                FooterLink("Releases") { uriHandler.openUri("$RepositoryUrl/releases") }
                FooterLink("License") { uriHandler.openUri("$RepositoryUrl/blob/master/LICENSE") }
                FooterLink("Back to top ↑", onTop)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(
            "MIT License · Rendering pipeline: ${PrismalGlass.pipeline} · Built with Compose Multiplatform and Kotlin/Wasm",
            color = palette.tertiary,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun FooterLink(label: String, onClick: () -> Unit) {
    val palette = rememberWebPalette()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val color by animateColorAsState(if (hovered) palette.text else palette.secondary, tween(150))
    Text(
        label,
        color = color,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    )
}

private fun Modifier.pointerDrag(onDrag: (Offset) -> Unit): Modifier =
    pointerInput(Unit) {
        detectDragGestures { change, amount ->
            change.consume()
            onDrag(amount)
        }
    }
