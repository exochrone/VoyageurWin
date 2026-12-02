package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jb.voyageur.core.domain.model.HeureNaissance
import com.jb.voyageur.core.ui.theme.getHeuresDraconiquesFontFamily
import com.jb.voyageur.core.ui.util.VoyageurHapticType
import com.jb.voyageur.core.ui.util.onDesktopScroll
import com.jb.voyageur.core.ui.util.rememberVoyageurHapticFeedback
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun HeureNaissancePicker(
    heureCourante: HeureNaissance,
    onHeureChange: (HeureNaissance) -> Unit,
    onAideRequise: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberVoyageurHapticFeedback()
    val currentHeure by rememberUpdatedState(heureCourante)
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    val dragThresholdPx = with(LocalDensity.current) { 20.dp.toPx() }

    Column(
        modifier = modifier
            .onDesktopScroll { delta ->
                if (delta < 0f) {
                    onHeureChange(currentHeure.next())
                } else {
                    onHeureChange(currentHeure.previous())
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onAideRequise() }
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    dragAccumulator = 0f
                    var longPressTriggered = false

                    while (true) {
                        val elapsed = System.currentTimeMillis() - downTime
                        val event = withTimeoutOrNull((200 - elapsed).coerceAtLeast(0)) {
                            awaitPointerEvent()
                        }

                        if (event == null) {
                            longPressTriggered = true
                            haptic.performHapticFeedback(VoyageurHapticType.START)
                            break
                        }

                        val pointer = event.changes.firstOrNull() ?: break
                        if (!pointer.pressed) {
                            break
                        }

                        val drag = pointer.position - pointer.previousPosition
                        if (drag.getDistance() > 8.dp.toPx()) break
                    }

                    if (longPressTriggered) {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) break
                            change.consume()

                            val dragAmount = change.position.x - change.previousPosition.x
                            dragAccumulator += dragAmount
                            
                            while (dragAccumulator < -dragThresholdPx) {
                                haptic.performHapticFeedback(VoyageurHapticType.CHANGE)
                                onHeureChange(currentHeure.next())
                                dragAccumulator += dragThresholdPx
                            }
                            while (dragAccumulator > dragThresholdPx) {
                                haptic.performHapticFeedback(VoyageurHapticType.CHANGE)
                                onHeureChange(currentHeure.previous())
                                dragAccumulator -= dragThresholdPx
                            }
                        }
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = heureCourante.symbole.toString(),
            fontFamily = getHeuresDraconiquesFontFamily(),
            fontSize = 64.sp,
            color = androidx.compose.ui.graphics.Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )
    }
}
