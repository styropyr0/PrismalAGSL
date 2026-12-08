package com.styropyr0.prismal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader

/**
 * Platform runtime shader (AGSL on Android, SkSL on desktop, iOS and web) with Compose-friendly
 * uniform setters.
 *
 * Create instances with [PrismalShader] when [isAGSLShaderSupported] is true. Convert to a Compose
 * [Shader] via [asComposeShader] for custom drawing.
 */
interface PrismalShader {
    fun setFloatUniform(name: String, value: Float)
    fun setFloatUniform(name: String, value1: Float, value2: Float)
    fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float)
    fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float, value4: Float)
    fun setFloatUniform(name: String, values: FloatArray)

    fun setIntUniform(name: String, value: Int)
    fun setIntUniform(name: String, value1: Int, value2: Int)
    fun setIntUniform(name: String, value1: Int, value2: Int, value3: Int)
    fun setIntUniform(name: String, value1: Int, value2: Int, value3: Int, value4: Int)
    fun setIntUniform(name: String, values: IntArray)

    fun setColorUniform(name: String, color: Color)
}

/** Compiles a runtime shader string into a [PrismalShader]. On Android this requires API 33+. */
expect fun PrismalShader(shaderString: String): PrismalShader

/** Converts this shader to a Compose [Shader] with its current uniforms, for use in a Paint or Brush. */
expect fun PrismalShader.asComposeShader(): Shader
