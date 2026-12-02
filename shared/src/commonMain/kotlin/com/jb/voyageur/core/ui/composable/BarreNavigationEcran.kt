package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.navigation.SequenceEcrans
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily

@Composable
fun BarreNavigationEcran(
    titre: String,
    ecranCourant: EcranCreation,
    afficherSorts: Boolean,
    onNaviguerVers: (EcranCreation) -> Unit,
    modifier: Modifier = Modifier
) {
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact
    
    val ecranPrecedent = if (isCompact) SequenceEcrans.precedent(ecranCourant, afficherSorts) else null
    val ecranSuivant   = if (isCompact) SequenceEcrans.suivant(ecranCourant, afficherSorts) else null

    val draggableModifier = if (isCompact) {
        Modifier.draggable(
            state = rememberDraggableState { },
            orientation = Orientation.Horizontal,
            onDragStopped = { velocity ->
                if (velocity < -500f && ecranSuivant != null) {
                    onNaviguerVers(ecranSuivant)
                } else if (velocity > 500f && ecranPrecedent != null) {
                    onNaviguerVers(ecranPrecedent)
                }
            }
        )
    } else Modifier

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .then(draggableModifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(0.10f),
            contentAlignment = Alignment.Center
        ) {
            if (isCompact && ecranPrecedent != null) {
                IconButton(
                    onClick = { onNaviguerVers(ecranPrecedent) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = VoyageurColors.NomCaracteristique,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        Text(
            text       = titre,
            fontFamily = getLuminariFontFamily(),
            fontSize   = 30.sp,
            fontWeight = FontWeight.Bold,
            color      = VoyageurColors.NomCaracteristique,
            textAlign  = TextAlign.Center,
            modifier   = Modifier.weight(0.80f)
        )

        Box(
            modifier = Modifier.weight(0.10f),
            contentAlignment = Alignment.Center
        ) {
            if (isCompact && ecranSuivant != null) {
                IconButton(
                    onClick = { onNaviguerVers(ecranSuivant) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = VoyageurColors.NomCaracteristique,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}
