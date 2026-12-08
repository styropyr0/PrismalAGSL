package com.styropyr0.prismal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

actual fun PrismalShader(shaderString: String): PrismalShader =
    PrismalSkiaShader(RuntimeShaderBuilder(RuntimeEffect.makeForShader(shaderString)))

actual fun PrismalShader.asComposeShader(): Shader = asRuntimeShaderBuilder().makeShader().asComposeShader()

/** Returns the underlying Skia [RuntimeShaderBuilder]. */
fun PrismalShader.asRuntimeShaderBuilder(): RuntimeShaderBuilder = (this as PrismalSkiaShader).builder

internal class PrismalSkiaShader(val builder: RuntimeShaderBuilder) : PrismalShader {
    override fun setFloatUniform(name: String, value: Float) {
        builder.uniform(name, value)
    }

    override fun setFloatUniform(name: String, value1: Float, value2: Float) {
        builder.uniform(name, value1, value2)
    }

    override fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float) {
        builder.uniform(name, value1, value2, value3)
    }

    override fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float, value4: Float) {
        builder.uniform(name, value1, value2, value3, value4)
    }

    override fun setFloatUniform(name: String, values: FloatArray) {
        builder.uniform(name, values)
    }

    override fun setIntUniform(name: String, value: Int) {
        builder.uniform(name, value)
    }

    override fun setIntUniform(name: String, value1: Int, value2: Int) {
        builder.uniform(name, value1, value2)
    }

    override fun setIntUniform(name: String, value1: Int, value2: Int, value3: Int) {
        builder.uniform(name, value1, value2, value3)
    }

    override fun setIntUniform(name: String, value1: Int, value2: Int, value3: Int, value4: Int) {
        builder.uniform(name, value1, value2, value3, value4)
    }

    override fun setIntUniform(name: String, values: IntArray) {
        when (values.size) {
            1 -> builder.uniform(name, values[0])
            2 -> builder.uniform(name, values[0], values[1])
            3 -> builder.uniform(name, values[0], values[1], values[2])
            4 -> builder.uniform(name, values[0], values[1], values[2], values[3])
            else -> throw IllegalArgumentException("Int uniform arrays must have 1 to 4 values, got ${values.size}")
        }
    }

    override fun setColorUniform(name: String, color: Color) {
        val srgb = color.convert(ColorSpaces.Srgb)
        val alpha = srgb.alpha
        builder.uniform(name, srgb.red * alpha, srgb.green * alpha, srgb.blue * alpha, alpha)
    }
}
