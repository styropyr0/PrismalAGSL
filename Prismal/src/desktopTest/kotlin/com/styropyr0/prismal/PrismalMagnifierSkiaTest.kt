package com.styropyr0.prismal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.use
import com.styropyr0.prismal.components.LocalPrismalParentGlassLayer
import com.styropyr0.prismal.components.PrismalTextMagnifierHost
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse

@OptIn(ExperimentalComposeUiApi::class)
class PrismalMagnifierSkiaTest {

    @Test
    fun loupeStaysOverTextAndEscapesCardClip() {
        ImageComposeScene(width = 640, height = 360, density = Density(1f)) {
            val backdrop = rememberPrismalGlassLayer()
            var text by remember { mutableStateOf("Drag across this text to magnify it with the glass loupe.") }
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .prismalGlassLayer(backdrop)
                        .background(Brush.linearGradient(listOf(Color(0xFF1B1464), Color(0xFF0B4F6C))))
                )
                val cardLayer = rememberPrismalGlassLayer()
                CompositionLocalProvider(LocalPrismalParentGlassLayer provides cardLayer) {
                    Box(
                        Modifier
                            .padding(top = 190.dp, start = 20.dp, end = 20.dp)
                            .drawPrismalGlass(
                                backdrop = backdrop,
                                shape = { PrismalRoundedRectangle(20.dp) },
                                effects = prismalGlassEffects(LocalDensity.current),
                                nestedGlassSource = cardLayer
                            )
                            .padding(12.dp)
                    ) {
                        PrismalTextMagnifierHost(backdrop = backdrop) {
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it },
                                textStyle = TextStyle(color = Color.White, fontSize = 22.sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }.use { scene ->
            var time = 0L
            fun frames(count: Int) = repeat(count) { time += 16_000_000L; scene.render(time) }
            val start = Offset(60f, 216f)
            frames(5)
            scene.sendPointerEvent(PointerEventType.Press, start)
            scene.sendPointerEvent(PointerEventType.Release, start)
            frames(10)
            val idle = scene.render(time)
            scene.sendPointerEvent(PointerEventType.Press, start)
            for (step in 1..30) {
                scene.sendPointerEvent(PointerEventType.Move, start + Offset(step * 25f, step * 4f))
                frames(1)
            }
            frames(40)
            val dragging = scene.render(time)
            File("build/reports/prismal").apply { mkdirs() }.resolve("magnifier.png")
                .writeBytes(dragging.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            assertFalse(idle.encodeToData()!!.bytes.contentEquals(dragging.encodeToData()!!.bytes))
        }
    }
}
