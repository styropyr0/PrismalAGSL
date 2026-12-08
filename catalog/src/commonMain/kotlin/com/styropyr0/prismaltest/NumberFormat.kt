package com.styropyr0.prismaltest

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

fun Float.formatFixed(decimals: Int): String {
    val factor = 10.0.pow(decimals)
    val scaled = (abs(toDouble()) * factor).roundToLong()
    val sign = if (this < 0f && scaled != 0L) "-" else ""
    if (decimals == 0) return "$sign$scaled"
    val whole = scaled / factor.toLong()
    val fraction = (scaled % factor.toLong()).toString().padStart(decimals, '0')
    return "$sign$whole.$fraction"
}
