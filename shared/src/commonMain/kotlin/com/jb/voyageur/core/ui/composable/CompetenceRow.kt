package com.jb.voyageur.core.ui.composable

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.VoyageurHapticType
import com.jb.voyageur.core.ui.util.onDesktopHover
import com.jb.voyageur.core.ui.util.onDesktopScroll
import com.jb.voyageur.core.ui.util.rememberVoyageurHapticFeedback

@Composable
fun CompetenceRow(
    nom: String,
    niveauActuel: Int,
    niveauBase: Int,
    coutCumule: Int,
    borneInf: Int,
    borneSup: Int,
    onNiveauChange: (Int) -> Unit,
    onAideRequise: () -> Unit,
    onFermerAide: () -> Unit = {},
    onDragEnd: () -> Unit = {},
    onAtBorneChange: (Boolean) -> Unit = {},
    isForceRed: Boolean = false,
    isVerrouille: Boolean = false,
    isCustom: Boolean = false,
    onVerrouilleClick: () -> Unit = {},
    onCustomNameClick: () -> Unit = {},
    niveauArchetypeAtteint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val haptic = rememberVoyageurHapticFeedback()
    var atBorne by remember { mutableStateOf(false) }

    val currentValeur by rememberUpdatedState(niveauActuel)
    val currentBorneInf by rememberUpdatedState(borneInf)
    val currentBorneSup by rememberUpdatedState(borneSup)
    val currentOnNiveauChange by rememberUpdatedState(onNiveauChange)
    val currentOnAideRequise by rememberUpdatedState(onAideRequise)
    val currentOnFermerAide by rememberUpdatedState(onFermerAide)
    val currentOnAtBorneChange by rememberUpdatedState(onAtBorneChange)

    var showSaisieDialog by remember { mutableStateOf(false) }

    val aideHoverModifier = Modifier.onDesktopHover(
        onEnter = { currentOnAideRequise() },
        onExit = { 
            currentOnFermerAide() 
            atBorne = false
            currentOnAtBorneChange(false)
        }
    )

    val valueHoverModifier = aideHoverModifier.onDesktopScroll { delta ->
        if (!isVerrouille) {
            val increments = if (delta < 0f) 1 else -1
            val nouveau = (currentValeur + increments).coerceIn(currentBorneInf, currentBorneSup)
            
            if (nouveau != currentValeur) {
                haptic.performHapticFeedback(VoyageurHapticType.CHANGE)
                currentOnNiveauChange(nouveau)
                atBorne = false
                currentOnAtBorneChange(false)
            } else {
                haptic.performHapticFeedback(VoyageurHapticType.BLOCKED)
                atBorne = true
                currentOnAtBorneChange(true)
            }
        }
    }

    val signe = when { niveauActuel > 0 -> "+"; niveauActuel < 0 -> "-"; else -> "" }
    val nombre = kotlin.math.abs(niveauActuel).toString() + if (niveauArchetypeAtteint) "*" else ""
    val couleurNiveau = when {
        isVerrouille -> Color.DarkGray
        atBorne || isForceRed -> Color.Red
        niveauActuel == niveauBase -> Color.Black
        else -> VoyageurColors.ValeurCaracteristique
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.weight(0.10f))

        Box(modifier = Modifier.weight(0.50f)) {
            Text(
                text = nom,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = when {
                    isVerrouille -> VoyageurColors.CompetenceGrisee
                    atBorne || isForceRed -> Color.Red
                    else -> VoyageurColors.NomCaracteristique
                },
                modifier = Modifier
                    .wrapContentWidth()
                    .then(valueHoverModifier)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                if (isVerrouille) onVerrouilleClick()
                                else if (isCustom) onCustomNameClick()
                                else currentOnAideRequise()
                            }
                        )
                    }
            )
        }

        Box(modifier = Modifier.weight(0.15f), contentAlignment = Alignment.CenterStart) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .wrapContentWidth()
                    .then(valueHoverModifier)
                    .clickable { if (isVerrouille) onVerrouilleClick() else showSaisieDialog = true }
            ) {
                Text(
                    text = signe,
                    modifier = Modifier.width(12.dp),
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = couleurNiveau,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = nombre,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = couleurNiveau,
                    textAlign = TextAlign.Start
                )
            }
        }

        Text(
            text = if (coutCumule > 0) "$coutCumule" else "",
            fontFamily = FontFamily.Default,
            fontSize = 10.sp,
            color = Color.Gray,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.15f)
        )

        Spacer(Modifier.weight(0.10f))
    }

    if (showSaisieDialog) {
        SaisieNumerique(
            titre = nom,
            valeurInitiale = niveauActuel,
            min = borneInf,
            max = borneSup,
            autoriserSigne = true,
            onValider = { onNiveauChange(it); showSaisieDialog = false },
            onDismiss = { showSaisieDialog = false }
        )
    }
}
