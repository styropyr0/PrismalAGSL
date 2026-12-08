package com.styropyr0.prismal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Active rendering tier selected automatically from the platform. Desktop, iOS and web always run
 * [Liquid]; on Android the tier follows the API level.
 */
enum class PrismalGlassPipeline {
    /** Android API 25–30: sampled backdrop with a frosted surface treatment. */
    Legacy,
    /** Android API 31–32: backdrop blur and color filters via [androidx.compose.ui.graphics.RenderEffect]. */
    Standard,
    /** Android API 33+, desktop, iOS and web: full liquid glass with runtime shader refraction. */
    Liquid
}

internal expect val platformPipeline: PrismalGlassPipeline

internal expect fun isPlatformSupported(): Boolean

private var pipelineOverrideState by mutableStateOf<PrismalGlassPipeline?>(null)

private fun allowsPipeline(tier: PrismalGlassPipeline): Boolean {
    val override = pipelineOverrideState ?: return true
    return override.ordinal >= tier.ordinal
}

/**
 * Returns `true` when [androidx.compose.ui.graphics.RenderEffect] is available (Android API 31+,
 * always elsewhere) and not disabled by [PrismalGlass.pipelineOverride].
 */
fun isRenderEffectSupported(): Boolean =
    platformPipeline >= PrismalGlassPipeline.Standard && allowsPipeline(PrismalGlassPipeline.Standard)

/**
 * Returns `true` when runtime shaders are available (Android API 33+, always elsewhere) and not
 * disabled by [PrismalGlass.pipelineOverride].
 */
fun isAGSLShaderSupported(): Boolean =
    platformPipeline >= PrismalGlassPipeline.Liquid && allowsPipeline(PrismalGlassPipeline.Liquid)

/**
 * Whether the platform can clip a layer to an arbitrary path outline natively (Android API 33+).
 *
 * Below that, Compose falls back to `canvas.clipPath` for path outlines, which is slower and not
 * antialiased. Depends on the real platform, so it ignores [PrismalGlass.pipelineOverride].
 */
internal expect fun canClipToPathOutline(): Boolean

/**
 * Whether glass surfaces must re-record when a [com.styropyr0.prismal.sources.PrismalGlassLayer]
 * they sample is re-recorded, because the renderer may otherwise keep showing a stale copy.
 * Depends on the real renderer, so it ignores [PrismalGlass.pipelineOverride].
 */
internal expect fun needsGlassLayerRefresh(): Boolean

/** Platform capability checks and pipeline selection for the Prismal glass stack. */
object PrismalGlass {

    /** Minimum supported Android SDK for the library (Android 7.0). */
    const val MIN_SDK = 25

    /** Highest pipeline tier this platform supports, ignoring [pipelineOverride]. */
    val devicePipeline: PrismalGlassPipeline
        get() = platformPipeline

    /** Pipeline tiers that can run on this device, lowest first. */
    val availablePipelines: List<PrismalGlassPipeline>
        get() = PrismalGlassPipeline.entries.filter { it.ordinal <= devicePipeline.ordinal }

    /**
     * Forces a lower pipeline tier than the device supports, e.g. to preview how glass
     * degrades on older Android versions. `null` (default) uses [devicePipeline].
     *
     * The override can only lower the tier: requesting a tier above [devicePipeline] has
     * no effect beyond it. Some components build shader objects once, so recreate the glass
     * UI after changing this (for example by wrapping it in `key(PrismalGlass.pipeline)`).
     */
    var pipelineOverride: PrismalGlassPipeline?
        get() = pipelineOverrideState
        set(value) {
            pipelineOverrideState = value
        }

    /**
     * Returns the pipeline tier in use on this device, after [pipelineOverride].
     *
     * Callers do not need to branch on this for normal glass usage; effect helpers skip
     * unsupported features automatically.
     */
    val pipeline: PrismalGlassPipeline
        get() = when {
            isAGSLShaderSupported() -> PrismalGlassPipeline.Liquid
            isRenderEffectSupported() -> PrismalGlassPipeline.Standard
            else -> PrismalGlassPipeline.Legacy
        }

    /** Glass rendering is available on Android API [MIN_SDK]+ and on every other platform. */
    fun isSupported(): Boolean = isPlatformSupported()

    /** Backdrop blur via RenderEffect (Android API 31+, always elsewhere). */
    val supportsBackdropBlur: Boolean
        get() = pipeline != PrismalGlassPipeline.Legacy

    /** Edge lens refraction and dispersion shaders (Android API 33+, always elsewhere). */
    val supportsRefraction: Boolean
        get() = pipeline == PrismalGlassPipeline.Liquid

    /** Custom runtime shader effects such as gradient glass (Android API 33+, always elsewhere). */
    val supportsAgslEffects: Boolean
        get() = pipeline == PrismalGlassPipeline.Liquid
}
