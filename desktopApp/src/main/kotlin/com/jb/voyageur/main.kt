package com.jb.voyageur

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.DpSize
import com.jb.voyageur.core.di.initKoin
import java.util.prefs.Preferences
import kotlinx.coroutines.flow.distinctUntilChanged

fun main() {
    val prefs = Preferences.userRoot().node("com/jb/voyageur/window")
    val savedWidth = maxOf(600, prefs.getInt("width", 800))
    val savedHeight = maxOf(768, prefs.getInt("height", 800))

    initKoin()
    application {
        val windowState = rememberWindowState(size = DpSize(savedWidth.dp, savedHeight.dp))
        
        Window(
            onCloseRequest = ::exitApplication,
            title = "Voyageur",
            state = windowState,
            icon = painterResource("icon.png")
        ) {
            App()

            LaunchedEffect(Unit) {
                window.minimumSize = java.awt.Dimension(600, 768)
            }

            // Mémorisation de la taille lors du redimensionnement
            LaunchedEffect(windowState) {
                snapshotFlow { windowState.size }
                    .distinctUntilChanged()
                    .collect { size ->
                        if (size.width.value > 0 && size.height.value > 0) {
                            prefs.putInt("width", size.width.value.toInt())
                            prefs.putInt("height", size.height.value.toInt())
                        }
                    }
            }
        }
    }
}
