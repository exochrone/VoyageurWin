package com.jb.voyageur.core.ui.util

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun Modifier.onDesktopHover(
    onEnter: () -> Unit,
    onExit: () -> Unit
): Modifier = this
    .onPointerEvent(PointerEventType.Enter) { onEnter() }
    .onPointerEvent(PointerEventType.Exit) { onExit() }

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
actual fun Modifier.onDesktopScroll(
    onScroll: (Float) -> Unit
): Modifier = this
    .onPointerEvent(PointerEventType.Scroll) { event ->
        val change = event.changes.firstOrNull()
        val delta = change?.scrollDelta?.y ?: 0f
        if (delta != 0f) {
            change?.consume()
            onScroll(delta)
        }
    }
