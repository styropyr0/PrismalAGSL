package com.styropyr0.prismalweb

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import com.styropyr0.prismal.interactive.LocalPrismalHapticFeedback
import com.styropyr0.prismaltest.PlaygroundHapticsSettings
import com.styropyr0.prismaltest.PrismalTestTheme

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    document.getElementById("loading")?.remove()
    ComposeViewport {
        PrismalTestTheme {
            CompositionLocalProvider(LocalPrismalHapticFeedback provides PlaygroundHapticsSettings.enabled) {
                PrismalWebsite()
            }
        }
    }
}
