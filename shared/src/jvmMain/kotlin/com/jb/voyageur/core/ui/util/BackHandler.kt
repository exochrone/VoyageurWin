package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable

@Composable
actual fun VoyageurBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Le bouton "Back" n'existe pas de façon standard sur Desktop.
}
