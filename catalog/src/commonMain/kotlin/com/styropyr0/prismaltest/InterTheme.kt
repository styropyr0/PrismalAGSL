package com.styropyr0.prismaltest

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.styropyr0.prismaltest.resources.Res
import com.styropyr0.prismaltest.resources.inter_bold
import com.styropyr0.prismaltest.resources.inter_medium
import com.styropyr0.prismaltest.resources.inter_regular
import com.styropyr0.prismaltest.resources.inter_semibold
import org.jetbrains.compose.resources.Font

val InterFontFamily: FontFamily
    @Composable get() = FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
        Font(Res.font.inter_bold, FontWeight.Bold)
    )
