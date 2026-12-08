package com.styropyr0.prismal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.styropyr0.prismal.components.PrismalGlassButton
import com.styropyr0.prismal.internal.PrismalAgslAssets
import com.styropyr0.prismal.internal.PrismalAgslSources
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.RuntimeEffect
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PrismalSkiaRenderTest {

    @Test
    fun bundledShadersCompileWithSkia() {
        val include = "rounded_rect_sdf.agsl"
        PrismalAgslSources.files.keys
            .filter { it != include }
            .forEach { name ->
                val source = PrismalAgslAssets.load(name, include)
                RuntimeEffect.makeForShader(source).close()
            }
    }

    @Test
    fun skiaPlatformsRunTheLiquidPipeline() {
        assertEquals(PrismalGlassPipeline.Liquid, PrismalGlass.pipeline)
        assertTrue(PrismalGlass.supportsRefraction)
    }

    @Test
    fun glassRendersOverBackdrop() {
        val plain = render(withGlass = false)
        val glass = render(withGlass = true)
        File("build/reports/prismal").apply { mkdirs() }.resolve("glass.png")
            .writeBytes(glass.encodeToData(EncodedImageFormat.PNG)!!.bytes)
        assertTrue(plain.encodeToData()!!.bytes.contentEquals(glass.encodeToData()!!.bytes).not())
    }

    private fun render(withGlass: Boolean): Image =
        ImageComposeScene(width = 480, height = 360, density = Density(2f)) {
            val backdrop = rememberPrismalGlassLayer()
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .prismalGlassLayer(backdrop)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFF5F6D), Color(0xFFFFC371), Color(0xFF2193B0), Color(0xFF6DD5ED))
                            )
                        )
                ) {
                    BasicText("PRISMAL", Modifier.align(Alignment.Center))
                }
                if (withGlass) {
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .size(180.dp, 110.dp)
                            .drawPrismalGlass(
                                backdrop = backdrop,
                                shape = { PrismalRoundedRectangle(28.dp) },
                                effects = prismalGlassEffects(LocalDensity.current)
                            )
                    )
                    PrismalGlassButton(
                        onClick = {},
                        backdrop = backdrop,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        BasicText("Button")
                    }
                }
            }
        }.use { it.render() }
}
