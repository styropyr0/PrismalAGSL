package com.styropyr0.prismalweb

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.ComposeViewport
import com.styropyr0.prismal.interactive.LocalPrismalHapticFeedback
import com.styropyr0.prismaltest.PlaygroundHapticsSettings
import com.styropyr0.prismaltest.PrismalTestTheme
import com.styropyr0.prismaltest.resources.Res
import com.styropyr0.prismaltest.resources.inter_bold
import com.styropyr0.prismaltest.resources.inter_medium
import com.styropyr0.prismaltest.resources.inter_regular
import com.styropyr0.prismaltest.resources.inter_semibold
import kotlinx.browser.document
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

@OptIn(ExperimentalComposeUiApi::class, ExperimentalResourceApi::class)
fun main() {
    ComposeViewport {
        val regular = preloadFont(Res.font.inter_regular, FontWeight.Normal).value
        val medium = preloadFont(Res.font.inter_medium, FontWeight.Medium).value
        val semibold = preloadFont(Res.font.inter_semibold, FontWeight.SemiBold).value
        val bold = preloadFont(Res.font.inter_bold, FontWeight.Bold).value
        if (regular != null && medium != null && semibold != null && bold != null) {
            val inter = remember { FontFamily(regular, medium, semibold, bold) }
            LaunchedEffect(Unit) { document.getElementById("loading")?.remove() }
            PrismalTestTheme {
                CompositionLocalProvider(
                    LocalWebFont provides inter,
                    LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = inter),
                    LocalPrismalHapticFeedback provides PlaygroundHapticsSettings.enabled
                ) {
                    PrismalWebsite()
                }
            }
        }
    }
}
