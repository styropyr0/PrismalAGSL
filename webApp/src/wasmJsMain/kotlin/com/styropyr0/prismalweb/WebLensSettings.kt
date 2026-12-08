package com.styropyr0.prismalweb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.styropyr0.prismal.PrismalGlass
import com.styropyr0.prismal.PrismalGlassEffectProvider
import com.styropyr0.prismal.depth.PrismalDepthShadow
import com.styropyr0.prismal.effects.colorControls
import com.styropyr0.prismal.effects.prismalBlur
import com.styropyr0.prismal.effects.prismalLens
import com.styropyr0.prismal.specular.PrismalSpecular

internal enum class EdgeStyle(val label: String) {
    Directional("Light"),
    Ambient("Ambient"),
    Plain("Plain"),
    Off("Off"),
}

@Stable
internal class LensSettings {
    var blur by mutableFloatStateOf(DefaultBlur)
    var refractionHeight by mutableFloatStateOf(DefaultRefractionHeight)
    var refractionAmount by mutableFloatStateOf(DefaultRefractionAmount)
    var chromaticAberration by mutableFloatStateOf(0f)
    var depthEffect by mutableStateOf(false)
    var saturation by mutableFloatStateOf(DefaultSaturation)
    var brightness by mutableFloatStateOf(0f)
    var contrast by mutableFloatStateOf(1f)
    var edgeStyle by mutableStateOf(EdgeStyle.Directional)
    var edgeWidth by mutableFloatStateOf(DefaultEdgeWidth)
    var shadow by mutableFloatStateOf(1f)
    var cornerRadius by mutableFloatStateOf(DefaultCornerRadius)

    fun reset() {
        blur = DefaultBlur
        refractionHeight = DefaultRefractionHeight
        refractionAmount = DefaultRefractionAmount
        chromaticAberration = 0f
        depthEffect = false
        saturation = DefaultSaturation
        brightness = 0f
        contrast = 1f
        edgeStyle = EdgeStyle.Directional
        edgeWidth = DefaultEdgeWidth
        shadow = 1f
        cornerRadius = DefaultCornerRadius
    }

    fun specular(): PrismalSpecular? {
        val base = when (edgeStyle) {
            EdgeStyle.Directional -> PrismalSpecular.Default
            EdgeStyle.Ambient -> PrismalSpecular.Ambient
            EdgeStyle.Plain -> PrismalSpecular.Plain
            EdgeStyle.Off -> return null
        }
        if (edgeWidth <= 0f) return null
        return base.copy(width = edgeWidth.dp, blurRadius = (edgeWidth / 2f).dp)
    }

    fun depthShadow(): PrismalDepthShadow? =
        if (shadow <= 0f) null else PrismalDepthShadow(alpha = shadow)

    fun PrismalGlassEffectProvider.applyMaterial() {
        colorControls(brightness = brightness, contrast = contrast, saturation = saturation)
        if (blur > 0f) prismalBlur(blur.dp.toPx())
        if (PrismalGlass.supportsRefraction) {
            prismalLens(
                refractionHeight = refractionHeight.dp.toPx(),
                refractionAmount = refractionAmount.dp.toPx(),
                depthEffect = depthEffect,
                chromaticAberration = chromaticAberration
            )
        }
    }

    private companion object {
        const val DefaultBlur = 8f
        const val DefaultRefractionHeight = 16f
        const val DefaultRefractionAmount = 32f
        const val DefaultSaturation = 1.5f
        const val DefaultEdgeWidth = 0.5f
        const val DefaultCornerRadius = 48f
    }
}

internal val LocalLensSettings = staticCompositionLocalOf { LensSettings() }

@Composable
internal fun sceneGlassEffects(): PrismalGlassEffectProvider.() -> Unit {
    val settings = LocalLensSettings.current
    return remember(settings) { { with(settings) { applyMaterial() } } }
}

@Composable
internal fun sceneSpecular(): () -> PrismalSpecular? {
    val settings = LocalLensSettings.current
    return remember(settings) { { settings.specular() } }
}

@Composable
internal fun sceneDepthShadow(): () -> PrismalDepthShadow? {
    val settings = LocalLensSettings.current
    return remember(settings) { { settings.depthShadow() } }
}
