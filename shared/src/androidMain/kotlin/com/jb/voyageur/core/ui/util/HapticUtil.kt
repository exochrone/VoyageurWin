package com.jb.voyageur.core.ui.util

import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

class AndroidHapticFeedback(private val view: android.view.View) : VoyageurHapticFeedback {
    override fun performHapticFeedback(type: VoyageurHapticType) {
        when (type) {
            VoyageurHapticType.START -> view.performHapticFeedback(HapticFeedbackConstants.GESTURE_START)
            VoyageurHapticType.CHANGE -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            VoyageurHapticType.BLOCKED -> view.performHapticFeedback(HapticFeedbackConstants.REJECT)
        }
    }
}

@Composable
actual fun rememberVoyageurHapticFeedback(): VoyageurHapticFeedback {
    val view = LocalView.current
    return remember(view) { AndroidHapticFeedback(view) }
}
