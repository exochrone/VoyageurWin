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
    val savedWidthPref = prefs.getInt("width", -1)
    val savedHeightPref = prefs.getInt("height", -1)

    val hauteurEcran = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds.height

    val largeur: Int
    val hauteur: Int

    if (savedWidthPref == -1 || savedHeightPref == -1) {
        largeur = 600
        hauteur = minOf(915, hauteurEcran).coerceAtLeast(768)
    } else {
        largeur = maxOf(600, savedWidthPref)
        hauteur = minOf(savedHeightPref, hauteurEcran).coerceAtLeast(768)
    }

    initKoin()
    application {
        val windowState = rememberWindowState(size = DpSize(largeur.dp, hauteur.dp))
        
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
