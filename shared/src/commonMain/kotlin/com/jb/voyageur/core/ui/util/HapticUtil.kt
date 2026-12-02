package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable

enum class VoyageurHapticType {
    START, CHANGE, BLOCKED
}

interface VoyageurHapticFeedback {
    fun performHapticFeedback(type: VoyageurHapticType)
}

@Composable
expect fun rememberVoyageurHapticFeedback(): VoyageurHapticFeedback
