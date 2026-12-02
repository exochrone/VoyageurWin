package com.jb.voyageur.core.ui.util

import androidx.compose.ui.Modifier

/**
 * Modificateur pour gérer le survol (Enter/Exit) sur Desktop.
 * Ne fait rien sur Android.
 */
expect fun Modifier.onDesktopHover(
    onEnter: () -> Unit,
    onExit: () -> Unit
): Modifier

/**
 * Modificateur pour gérer la molette de la souris sur Desktop.
 * Bloque automatiquement la propagation (consume) si un scroll est détecté.
 * Ne fait rien sur Android.
 */
expect fun Modifier.onDesktopScroll(
    onScroll: (Float) -> Unit
): Modifier
