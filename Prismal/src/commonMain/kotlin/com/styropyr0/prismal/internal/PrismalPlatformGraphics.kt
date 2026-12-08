package com.styropyr0.prismal.internal

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RenderEffect
import com.styropyr0.prismal.PrismalShader

internal expect fun RenderEffect?.chain(other: RenderEffect): RenderEffect

internal expect fun PrismalShaderEffect(
    runtimeShader: PrismalShader,
    uniformShaderName: String
): RenderEffect

internal expect fun ColorFilterEffect(
    renderEffect: RenderEffect?,
    colorFilter: ColorFilter
): RenderEffect

internal expect fun Paint.blur(radius: Float)

internal expect fun Paint.setAGSLShader(runtimeShader: PrismalShader?)
