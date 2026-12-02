package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.onDesktopHover
import com.jb.voyageur.core.ui.util.onDesktopScroll

@Composable
fun CaracteristiqueRow(
    nom: String,
    valeur: Int,
    min: Int = 6,
    max: Int = 15,
    valeurDisplay: String = valeur.toString(),
    labelFontFamily: FontFamily = FontFamily.Serif,
    valueFontFamily: FontFamily = FontFamily.Serif,
    labelPaddingStart: Dp = 0.dp,
    valuePaddingEnd: Dp = 0.dp,
    spacerEnabled: Boolean = true,
    isForceRed: Boolean = false,
    onValeurChange: (Int) -> Unit,
    onAtBorneChange: (Int) -> Unit = {},
    onAideRequise: () -> Unit,
    onFermerAide: () -> Unit = {},
    dragEnabled: Boolean = min < max,
    modifier: Modifier = Modifier
) {
    var atBorneDir by remember { mutableIntStateOf(0) }
    var showSaisieDialog by remember { mutableStateOf(false) }
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isDesktop = widthSizeClass != WindowWidthSizeClass.Compact

    val currentValeur by rememberUpdatedState(valeur)
    val currentMin by rememberUpdatedState(min)
    val currentMax by rememberUpdatedState(max)

    val aideHoverModifier = Modifier.onDesktopHover(
        onEnter = { onAideRequise() },
        onExit = { onFermerAide(); atBorneDir = 0; onAtBorneChange(0) }
    )

    val valueHoverModifier = aideHoverModifier.onDesktopScroll { delta ->
        val increments = if (delta < 0f) 1 else -1
        val nouvelleValeur = (currentValeur + increments).coerceIn(currentMin, currentMax)
        if (nouvelleValeur != currentValeur) {
            onValeurChange(nouvelleValeur)
            atBorneDir = 0
            onAtBorneChange(0)
        } else {
            atBorneDir = if (increments > 0) 1 else -1
            onAtBorneChange(atBorneDir)
        }
    }

    Row(
        modifier = modifier
            .then(if (spacerEnabled) Modifier.fillMaxWidth() else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = nom,
            fontFamily = labelFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = if (isDesktop && (atBorneDir != 0 || isForceRed)) Color.Red else VoyageurColors.NomCaracteristique,
            modifier = Modifier
                .then(if (isDesktop) Modifier.width(140.dp) else Modifier.wrapContentWidth())
                .padding(start = labelPaddingStart)
                .then(valueHoverModifier)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onAideRequise() })
                }
        )
        
        if (spacerEnabled) {
            Spacer(Modifier.weight(1f))
        }

        Text(
            text = valeurDisplay,
            fontFamily = valueFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (atBorneDir != 0 || isForceRed) Color.Red else VoyageurColors.ValeurCaracteristique,
            modifier = Modifier
                .padding(start = 8.dp, end = valuePaddingEnd)
                .then(valueHoverModifier)
                .clickable { if (currentMin != currentMax) showSaisieDialog = true }
        )
    }

    if (showSaisieDialog) {
        SaisieNumerique(
            titre = nom,
            valeurInitiale = valeur,
            min = min,
            max = max,
            onValider = { onValeurChange(it); showSaisieDialog = false },
            onDismiss = { showSaisieDialog = false }
        )
    }
}
