package com.jb.voyageur.core.ui.util

import androidx.compose.ui.Modifier

actual fun Modifier.onDesktopHover(
    onEnter: () -> Unit,
    onExit: () -> Unit
): Modifier = this

actual fun Modifier.onDesktopScroll(
    onScroll: (Float) -> Unit
): Modifier = this
