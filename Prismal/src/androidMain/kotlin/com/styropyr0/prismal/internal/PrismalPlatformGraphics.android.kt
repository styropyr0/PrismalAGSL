package com.styropyr0.prismal.internal

import android.annotation.SuppressLint
import android.graphics.BlurMaskFilter
import android.graphics.RenderEffect.createChainEffect
import android.graphics.RenderEffect.createColorFilterEffect
import android.graphics.RenderEffect.createRuntimeShaderEffect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asAndroidColorFilter
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.nativePaint
import com.styropyr0.prismal.PrismalShader
import com.styropyr0.prismal.asPrismalShaderHost

@SuppressLint("NewApi")
internal actual fun RenderEffect?.chain(other: RenderEffect): RenderEffect {
    return if (this != null) {
        createChainEffect(
            other.asAndroidRenderEffect(),
            this.asAndroidRenderEffect()
        ).asComposeRenderEffect()
    } else {
        other
    }
}

@SuppressLint("NewApi")
internal actual fun PrismalShaderEffect(
    runtimeShader: PrismalShader,
    uniformShaderName: String
): RenderEffect {
    return createRuntimeShaderEffect(
        runtimeShader.asPrismalShaderHost(),
        uniformShaderName
    ).asComposeRenderEffect()
}

@SuppressLint("NewApi")
internal actual fun ColorFilterEffect(
    renderEffect: RenderEffect?,
    colorFilter: ColorFilter
): RenderEffect {
    return if (renderEffect != null) {
        createColorFilterEffect(
            colorFilter.asAndroidColorFilter(),
            renderEffect.asAndroidRenderEffect()
        ).asComposeRenderEffect()
    } else {
        createColorFilterEffect(
            colorFilter.asAndroidColorFilter(),
        ).asComposeRenderEffect()
    }
}

internal actual fun Paint.blur(radius: Float) {
    nativePaint.maskFilter =
        if (radius > 0f) BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL)
        else null
}

internal actual fun Paint.setAGSLShader(runtimeShader: PrismalShader?) {
    nativePaint.shader = runtimeShader?.asPrismalShaderHost()
}
