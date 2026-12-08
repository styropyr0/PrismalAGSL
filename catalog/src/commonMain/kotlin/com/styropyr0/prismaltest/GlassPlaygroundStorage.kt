package com.styropyr0.prismaltest

object GlassPlaygroundStorage {

    private const val KEY_BLUR_RADIUS = "blur_radius"
    private const val KEY_REFRACTION_HEIGHT = "refraction_height"
    private const val KEY_REFRACTION_AMOUNT = "refraction_amount"
    private const val KEY_BRIGHTNESS = "brightness"
    private const val KEY_SATURATION = "saturation"
    private const val KEY_CHROMATIC_ABERRATION = "chromatic_aberration"
    private const val KEY_CORNER_RADIUS = "corner_radius"
    private const val KEY_DEPTH_EFFECT = "depth_effect"
    private const val KEY_ADAPTIVE_LUMINANCE = "adaptive_luminance"
    private const val KEY_ADAPTIVE_STYLE = "adaptive_style"
    private const val KEY_USE_VIBRANCY = "use_vibrancy"
    private const val KEY_SPECULAR_ENABLED = "specular_enabled"
    private const val KEY_SPECULAR_ALPHA = "specular_alpha"
    private const val KEY_SPECULAR_WIDTH = "specular_width"
    private const val KEY_SPECULAR_STYLE = "specular_style"
    private const val KEY_DEPTH_SHADOW_ENABLED = "depth_shadow_enabled"
    private const val KEY_DEPTH_SHADOW_RADIUS = "depth_shadow_radius"
    private const val KEY_DEPTH_SHADOW_ALPHA = "depth_shadow_alpha"
    private const val KEY_DEPTH_INSET_ENABLED = "depth_inset_enabled"
    private const val KEY_DEPTH_INSET_RADIUS = "depth_inset_radius"
    private const val KEY_DEPTH_INSET_ALPHA = "depth_inset_alpha"
    private const val KEY_SURFACE_TINT_ALPHA = "surface_tint_alpha"
    private const val KEY_TINT_ALPHA = "tint_alpha"
    private const val KEY_GRADIENT_BLUR_FADE_END = "gradient_blur_fade_end"
    private const val KEY_GRADIENT_BOTTOM_WEIGHT = "gradient_bottom_weight"

    fun load(prefs: PlaygroundStore, params: GlassPlaygroundParams) {
        if (!prefs.contains(KEY_BLUR_RADIUS)) return

        params.blurRadiusDp = prefs.getFloat(KEY_BLUR_RADIUS, params.blurRadiusDp)
        params.refractionHeightDp = prefs.getFloat(KEY_REFRACTION_HEIGHT, params.refractionHeightDp)
        params.refractionAmountDp = prefs.getFloat(KEY_REFRACTION_AMOUNT, params.refractionAmountDp)
        params.brightness = prefs.getFloat(KEY_BRIGHTNESS, params.brightness)
        params.saturation = prefs.getFloat(KEY_SATURATION, params.saturation)
        params.chromaticAberration = prefs.getFloat(KEY_CHROMATIC_ABERRATION, params.chromaticAberration)
        params.cornerRadiusDp = prefs.getFloat(KEY_CORNER_RADIUS, params.cornerRadiusDp)
        params.depthEffect = prefs.getBoolean(KEY_DEPTH_EFFECT, params.depthEffect)
        params.adaptiveLuminance = prefs.getBoolean(KEY_ADAPTIVE_LUMINANCE, params.adaptiveLuminance)
        params.adaptiveStyle = AdaptiveStyleOption.entries.getOrElse(
            prefs.getInt(KEY_ADAPTIVE_STYLE, AdaptiveStyleOption.Standard.ordinal)
        ) { AdaptiveStyleOption.Standard }
        params.useVibrancy = prefs.getBoolean(KEY_USE_VIBRANCY, params.useVibrancy)
        params.specularEnabled = prefs.getBoolean(KEY_SPECULAR_ENABLED, params.specularEnabled)
        params.specularAlpha = prefs.getFloat(KEY_SPECULAR_ALPHA, params.specularAlpha)
        params.specularWidthDp = prefs.getFloat(KEY_SPECULAR_WIDTH, params.specularWidthDp)
        params.specularStyle = SpecularStyleOption.entries.getOrElse(
            prefs.getInt(KEY_SPECULAR_STYLE, SpecularStyleOption.Default.ordinal)
        ) { SpecularStyleOption.Default }
        params.depthShadowEnabled = prefs.getBoolean(KEY_DEPTH_SHADOW_ENABLED, params.depthShadowEnabled)
        params.depthShadowRadiusDp = prefs.getFloat(KEY_DEPTH_SHADOW_RADIUS, params.depthShadowRadiusDp)
        params.depthShadowAlpha = prefs.getFloat(KEY_DEPTH_SHADOW_ALPHA, params.depthShadowAlpha)
        params.depthInsetEnabled = prefs.getBoolean(KEY_DEPTH_INSET_ENABLED, params.depthInsetEnabled)
        params.depthInsetRadiusDp = prefs.getFloat(KEY_DEPTH_INSET_RADIUS, params.depthInsetRadiusDp)
        params.depthInsetAlpha = prefs.getFloat(KEY_DEPTH_INSET_ALPHA, params.depthInsetAlpha)
        params.surfaceTintAlpha = prefs.getFloat(KEY_SURFACE_TINT_ALPHA, params.surfaceTintAlpha)
        params.tintAlpha = prefs.getFloat(KEY_TINT_ALPHA, params.tintAlpha)
        params.gradientBlurFadeEnd = prefs.getFloat(KEY_GRADIENT_BLUR_FADE_END, params.gradientBlurFadeEnd)
        params.gradientBottomWeight = prefs.getFloat(KEY_GRADIENT_BOTTOM_WEIGHT, params.gradientBottomWeight)
    }

    fun save(prefs: PlaygroundStore, params: GlassPlaygroundParams) {
        prefs.putFloat(KEY_BLUR_RADIUS, params.blurRadiusDp)
        prefs.putFloat(KEY_REFRACTION_HEIGHT, params.refractionHeightDp)
        prefs.putFloat(KEY_REFRACTION_AMOUNT, params.refractionAmountDp)
        prefs.putFloat(KEY_BRIGHTNESS, params.brightness)
        prefs.putFloat(KEY_SATURATION, params.saturation)
        prefs.putFloat(KEY_CHROMATIC_ABERRATION, params.chromaticAberration)
        prefs.putFloat(KEY_CORNER_RADIUS, params.cornerRadiusDp)
        prefs.putBoolean(KEY_DEPTH_EFFECT, params.depthEffect)
        prefs.putBoolean(KEY_ADAPTIVE_LUMINANCE, params.adaptiveLuminance)
        prefs.putInt(KEY_ADAPTIVE_STYLE, params.adaptiveStyle.ordinal)
        prefs.putBoolean(KEY_USE_VIBRANCY, params.useVibrancy)
        prefs.putBoolean(KEY_SPECULAR_ENABLED, params.specularEnabled)
        prefs.putFloat(KEY_SPECULAR_ALPHA, params.specularAlpha)
        prefs.putFloat(KEY_SPECULAR_WIDTH, params.specularWidthDp)
        prefs.putInt(KEY_SPECULAR_STYLE, params.specularStyle.ordinal)
        prefs.putBoolean(KEY_DEPTH_SHADOW_ENABLED, params.depthShadowEnabled)
        prefs.putFloat(KEY_DEPTH_SHADOW_RADIUS, params.depthShadowRadiusDp)
        prefs.putFloat(KEY_DEPTH_SHADOW_ALPHA, params.depthShadowAlpha)
        prefs.putBoolean(KEY_DEPTH_INSET_ENABLED, params.depthInsetEnabled)
        prefs.putFloat(KEY_DEPTH_INSET_RADIUS, params.depthInsetRadiusDp)
        prefs.putFloat(KEY_DEPTH_INSET_ALPHA, params.depthInsetAlpha)
        prefs.putFloat(KEY_SURFACE_TINT_ALPHA, params.surfaceTintAlpha)
        prefs.putFloat(KEY_TINT_ALPHA, params.tintAlpha)
        prefs.putFloat(KEY_GRADIENT_BLUR_FADE_END, params.gradientBlurFadeEnd)
        prefs.putFloat(KEY_GRADIENT_BOTTOM_WEIGHT, params.gradientBottomWeight)
        prefs.apply()
    }
}
