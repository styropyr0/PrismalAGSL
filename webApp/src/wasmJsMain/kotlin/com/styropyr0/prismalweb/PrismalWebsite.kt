package com.styropyr0.prismalweb

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.PrismalGlass
import com.styropyr0.prismal.components.LocalPrismalParentGlassLayer
import com.styropyr0.prismal.components.PrismalGlassButton
import com.styropyr0.prismal.components.PrismalGlassMenu
import com.styropyr0.prismal.components.PrismalGlassMenuDivider
import com.styropyr0.prismal.components.PrismalGlassMenuItem
import com.styropyr0.prismal.components.PrismalGlassProgressBar
import com.styropyr0.prismal.components.PrismalGlassSlider
import com.styropyr0.prismal.components.PrismalGlassStepper
import com.styropyr0.prismal.components.PrismalGlassToggle
import com.styropyr0.prismal.components.PrismalHorizontalSelector
import com.styropyr0.prismal.components.PrismalRangeSlider
import com.styropyr0.prismal.components.PrismalRulerSelector
import com.styropyr0.prismal.components.PrismalSegmentedControl
import com.styropyr0.prismal.components.PrismalTextMagnifierHost
import com.styropyr0.prismal.components.prismalMenuAnchor
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.shapes.PrismalCapsule
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import com.styropyr0.prismaltest.formatFixed
import com.styropyr0.prismaltest.rememberPlaygroundStore
import com.styropyr0.prismaltest.rememberPlaygroundWallpaper
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val RepositoryUrl = "https://github.com/styropyr0/PrismalAGSL"
private val ContentMaxWidth = 1180.dp
internal val GridGap = 20.dp

private enum class Section(val label: String) {
    Components("Components"),
    Magnifier("Magnifier"),
    Background("Background"),
    Playground("Playground"),
}

private const val WallpaperKey = "web.wallpaper"

private val NavigationTabs = listOf("Home") + Section.entries.map { it.label }

internal class WebPalette(val text: Color, val secondary: Color)

@Composable
internal fun rememberWebPalette(): WebPalette {
    val dark = isSystemInDarkTheme()
    return remember(dark) {
        if (dark) WebPalette(Color.White, Color.White.copy(alpha = 0.72f))
        else WebPalette(Color(0xFF111114), Color(0xFF111114).copy(alpha = 0.66f))
    }
}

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
    val scrim = if (dark) Color.Black else Color.White

    val pageLayer = rememberPrismalGlassLayer()
    val lensSettings = remember { LensSettings() }

    CompositionLocalProvider(LocalLensSettings provides lensSettings) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().prismalGlassLayer(pageLayer)) {
                Box(Modifier.fillMaxSize().prismalGlassLayer(backdrop)) {
                    Wallpaper(wallpaper, upload, Modifier.fillMaxSize())
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(scrim.copy(alpha = 0.55f), scrim.copy(alpha = 0.35f))))
                )

                Column(
                    Modifier.fillMaxSize().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth().padding(horizontal = 32.dp)
                    ) {
                        Spacer(Modifier.height(140.dp))
                        Hero(backdrop, onExplore = { selectTab(1) })
                        Spacer(Modifier.height(120.dp))
                        PageSection(Section.Components, "Every control, made of glass", "Live components rendered by Skia from the same shaders that run as AGSL on Android.", sectionOffsets) {
                            ComponentGrid(backdrop)
                        }
                        PageSection(Section.Magnifier, "Glass text magnifier", "Click into the text and drag to move the cursor or select. A liquid loupe follows the pointer.", sectionOffsets) {
                            MagnifierDemo(backdrop)
                        }
                        PageSection(Section.Background, "Pick a backdrop", "Glass reads its surroundings. Swap the wallpaper or drop in your own image and watch every surface adapt.", sectionOffsets) {
                            BackgroundPicker(backdrop, wallpaper, upload, selectWallpaper)
                        }
                        PageSection(Section.Playground, "Lens playground", "Drag the lens around and tune the refraction live. Every glass panel on the page follows along.", sectionOffsets) {
                            LensPlayground(backdrop)
                        }
                        Footer()
                    }
                }
            }

            NavigationBar(pageLayer, activeTab, onSelectTab = selectTab, modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}

@Composable
private fun NavigationBar(
    backdrop: PrismalBackdrop,
    activeTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = rememberWebPalette()
    val uriHandler = LocalUriHandler.current
    var menuOpen by remember { mutableStateOf(false) }
    var menuAnchor by remember { mutableStateOf(Rect.Zero) }
    val barLayer = rememberPrismalGlassLayer()
    val sceneEffects = sceneGlassEffects()

    CompositionLocalProvider(LocalPrismalParentGlassLayer provides barLayer) {
        Box(
            modifier
                .padding(top = 20.dp, start = 24.dp, end = 24.dp)
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .height(64.dp)
                .drawPrismalGlass(
                    backdrop = backdrop,
                    shape = { PrismalCapsule() },
                    effects = sceneEffects,
                    specular = sceneSpecular(),
                    depthShadow = sceneDepthShadow(),
                    nestedGlassSource = barLayer
                )
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Prismal",
                    color = palette.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectTab(0) }
                )
                Spacer(Modifier.weight(1f))
                PrismalSegmentedControl(
                    labels = NavigationTabs,
                    selectedIndex = activeTab,
                    onSelected = onSelectTab,
                    backdrop = backdrop,
                    textColor = palette.text,
                    trackColor = Color.Transparent,
                    height = 44.dp,
                    modifier = Modifier.width(590.dp)
                )
                Spacer(Modifier.width(20.dp))
                Text(
                    "More",
                    color = palette.secondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .prismalMenuAnchor { menuAnchor = it }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { menuOpen = true }
                )
            }
        }
    }

    PrismalGlassMenu(
        expanded = menuOpen,
        onDismissRequest = { menuOpen = false },
        anchorBounds = menuAnchor,
        backdrop = backdrop,
        width = 240.dp,
        effects = sceneEffects,
        specular = sceneSpecular()
    ) {
        PrismalGlassMenuItem("Pipeline: ${PrismalGlass.pipeline}", onClick = { menuOpen = false }, enabled = false)
        PrismalGlassMenuDivider()
        PrismalGlassMenuItem("View on GitHub", onClick = {
            menuOpen = false
            uriHandler.openUri(RepositoryUrl)
        })
        PrismalGlassMenuItem("Releases", onClick = {
            menuOpen = false
            uriHandler.openUri("$RepositoryUrl/releases")
        })
    }
}

@Composable
private fun Hero(backdrop: PrismalBackdrop, onExplore: () -> Unit) {
    val palette = rememberWebPalette()
    val uriHandler = LocalUriHandler.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Liquid glass for\nCompose Multiplatform",
            color = palette.text,
            fontSize = 64.sp,
            lineHeight = 70.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "Backdrop blur, edge refraction, specular light and interactive glass controls on Android, iOS, desktop and the web.",
            color = palette.secondary,
            fontSize = 20.sp,
            lineHeight = 30.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 640.dp)
        )
        Spacer(Modifier.height(36.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PrismalGlassButton(onClick = onExplore, backdrop = backdrop) {
                Text("Explore components", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp))
            }
            PrismalGlassButton(onClick = { uriHandler.openUri(RepositoryUrl) }, backdrop = backdrop) {
                Text("View on GitHub", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp))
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
                offsets[section] = (it.positionInParent().y - with(density) { 104.dp.toPx() }).roundToInt().coerceAtLeast(0)
            }
            .padding(bottom = 120.dp)
    ) {
        Text(title, color = palette.text, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(subtitle, color = palette.secondary, fontSize = 18.sp)
        Spacer(Modifier.height(36.dp))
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
                    shape = { PrismalRoundedRectangle(28.dp) },
                    effects = sceneGlassEffects(),
                    specular = sceneSpecular(),
                    depthShadow = sceneDepthShadow(),
                    nestedGlassSource = cardLayer
                )
                .padding(24.dp)
        ) {
            Text(title.uppercase(), color = palette.secondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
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
    var ruler by remember { mutableIntStateOf(25) }
    var clicks by remember { mutableIntStateOf(0) }
    val sceneEffects = sceneGlassEffects()
    val labelStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = (maxWidth / 340.dp).toInt().coerceIn(1, 3)
        val cardWidth = (maxWidth - GridGap * (columns - 1)) / columns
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
                    backdrop = backdrop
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
                    backdrop = backdrop
                )
                Spacer(Modifier.height(28.dp))
                PrismalGlassProgressBar(progress = { level }, backdrop = backdrop)
            }
            GlassCard(backdrop, "Range · $${range.start.roundToInt()} – $${range.endInclusive.roundToInt()}", card) {
                PrismalRangeSlider(
                    value = { range },
                    onValueChange = { range = it },
                    valueRange = 0f..1000f,
                    visibilityThreshold = 0.1f,
                    minDistance = 50f,
                    backdrop = backdrop
                )
            }
            GlassCard(backdrop, "Stepper", card) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    PrismalGlassStepper(value = stepper, onValueChange = { stepper = it }, backdrop = backdrop, valueRange = 0..10, effects = { sceneEffects() }, specular = sceneSpecular())
                    Text("$stepper", color = palette.text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
            }
            GlassCard(backdrop, "Button", card) {
                PrismalGlassButton(onClick = { clicks++ }, backdrop = backdrop) {
                    Text("Tap me", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("Pressed $clicks times", color = palette.secondary, fontSize = 15.sp)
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
            TabBarCard(backdrop, card)
            IconButtonsCard(backdrop, card)
            ChipsCard(backdrop, card)
            SearchFieldCard(backdrop, card)
            MenuCard(backdrop, card)
            ProgressCard(backdrop, card)
            MediaPlayerCard(backdrop, card)
            GlassCard(backdrop, "Ruler selector", card) {
                PrismalRulerSelector(
                    value = ruler,
                    onValueChange = { ruler = it },
                    valueRange = 0..100,
                    backdrop = backdrop,
                    valueLabel = { "${it}mm" },
                    textStyle = labelStyle,
                    textColor = palette.text
                )
            }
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
        Text(label, color = palette.text, fontSize = 17.sp, modifier = Modifier.weight(1f))
        PrismalGlassToggle(selected = { checked }, onSelect = onChange, backdrop = backdrop)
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
                textStyle = TextStyle(color = palette.text, fontSize = 22.sp, lineHeight = 34.sp),
                cursorBrush = SolidColor(palette.text),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LensPlayground(backdrop: PrismalBackdrop) {
    val palette = rememberWebPalette()
    val density = LocalDensity.current
    val settings = LocalLensSettings.current
    var lensOffset by remember { mutableStateOf(Offset(60f, 60f)) }
    val stageHeight = 440.dp
    val lensWidth = 300.dp
    val lensHeight = 200.dp

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stageWidth = maxWidth
        val columns = (maxWidth / 340.dp).toInt().coerceIn(1, 3)
        val cardWidth = (maxWidth - GridGap * (columns - 1)) / columns
        Column(verticalArrangement = Arrangement.spacedBy(GridGap)) {
            Box(Modifier.fillMaxWidth().height(stageHeight)) {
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
        Text(label, color = palette.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = palette.secondary, fontSize = 15.sp)
    }
    PrismalGlassSlider(
        value = { current },
        onValueChange = onChange,
        valueRange = range,
        visibilityThreshold = 0.01f,
        backdrop = backdrop,
        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
    )
}

@Composable
private fun Footer() {
    val palette = rememberWebPalette()
    Text(
        "Prismal · MIT License · Built with Compose Multiplatform and Kotlin/Wasm",
        color = palette.secondary,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp)
    )
}

private fun Modifier.pointerDrag(onDrag: (Offset) -> Unit): Modifier =
    pointerInput(Unit) {
        detectDragGestures { change, amount ->
            change.consume()
            onDrag(amount)
        }
    }
