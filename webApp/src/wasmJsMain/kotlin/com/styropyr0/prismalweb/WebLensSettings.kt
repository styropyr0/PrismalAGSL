package com.styropyr0.prismalweb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.styropyr0.prismal.PrismalGlassEffectProvider
import com.styropyr0.prismal.effects.applyPrismalGlassEffects

@Stable
internal class LensSettings {
    var blur by mutableFloatStateOf(8f)
    var refractionHeight by mutableFloatStateOf(16f)
    var refractionAmount by mutableFloatStateOf(32f)
    var chromaticAberration by mutableFloatStateOf(0f)
    var cornerRadius by mutableFloatStateOf(48f)
}

internal val LocalLensSettings = staticCompositionLocalOf { LensSettings() }

@Composable
internal fun sceneGlassEffects(): PrismalGlassEffectProvider.() -> Unit {
    val settings = LocalLensSettings.current
    val density = LocalDensity.current
    return remember(settings, density) {
        {
            applyPrismalGlassEffects(
                density = density,
                adaptiveLuminance = false,
                luminance = 0.5f,
                blurRadiusPx = with(density) { settings.blur.dp.toPx() },
                refractionHeightPx = with(density) { settings.refractionHeight.dp.toPx() },
                refractionAmountPx = with(density) { settings.refractionAmount.dp.toPx() },
                chromaticAberration = settings.chromaticAberration,
            )
        }
    }
}
