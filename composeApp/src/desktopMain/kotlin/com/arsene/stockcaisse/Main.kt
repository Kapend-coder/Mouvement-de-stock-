package com.arsene.stockcaisse

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Dimension

fun main() = application {
    val windowState = rememberWindowState(width = 1120.dp, height = 760.dp)
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "${BuildConfig.APP_NAME} — v${BuildConfig.VERSION_NAME} (Hors-Ligne)"
    ) {
        window.minimumSize = Dimension(860, 620)
        App()
    }
}
