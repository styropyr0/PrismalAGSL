package com.styropyr0.prismal.internal

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asSkiaColorFilter
import androidx.compose.ui.graphics.skiaImageFilter
import androidx.compose.ui.graphics.skiaPaint
import com.styropyr0.prismal.PrismalShader
import com.styropyr0.prismal.asComposeShader
import com.styropyr0.prismal.asRuntimeShaderBuilder
import org.jetbrains.skia.FilterBlurMode
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.MaskFilter

internal actual fun RenderEffect?.chain(other: RenderEffect): RenderEffect {
    return if (this != null) {
        ImageFilter.makeCompose(
            other.skiaImageFilter,
            this.skiaImageFilter
        ).asComposeRenderEffect()
    } else {
        other
    }
}

internal actual fun PrismalShaderEffect(
    runtimeShader: PrismalShader,
    uniformShaderName: String
): RenderEffect {
    return ImageFilter.makeRuntimeShader(
        runtimeShaderBuilder = runtimeShader.asRuntimeShaderBuilder(),
        shaderName = uniformShaderName,
        input = null
    ).asComposeRenderEffect()
}

internal actual fun ColorFilterEffect(
    renderEffect: RenderEffect?,
    colorFilter: ColorFilter
): RenderEffect {
    return ImageFilter.makeColorFilter(
        colorFilter.asSkiaColorFilter(),
        renderEffect?.skiaImageFilter,
        null
    ).asComposeRenderEffect()
}

internal actual fun Paint.blur(radius: Float) {
    skiaPaint.maskFilter =
        if (radius > 0f) MaskFilter.makeBlur(FilterBlurMode.NORMAL, radiusToSigma(radius))
        else null
}

internal actual fun Paint.setAGSLShader(runtimeShader: PrismalShader?) {
    this.shader = runtimeShader?.asComposeShader()
}

private fun radiusToSigma(radius: Float): Float = radius * 0.57735f + 0.5f
