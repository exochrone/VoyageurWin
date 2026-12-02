package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

class JvmHapticFeedback : VoyageurHapticFeedback {
    override fun performHapticFeedback(type: VoyageurHapticType) {
        // Non supporté sur Desktop
    }
}

@Composable
actual fun rememberVoyageurHapticFeedback(): VoyageurHapticFeedback {
    return remember { JvmHapticFeedback() }
}
