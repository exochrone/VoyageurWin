package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.navigation.SequenceEcrans
import com.jb.voyageur.core.ui.theme.LocalVoyageurMargins
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.theme.VoyageurColors

@Composable
fun MainContentScaffold(
    titre: String,
    ecranCourant: EcranCreation,
    afficherSorts: Boolean,
    onNaviguerVers: (EcranCreation) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact

    val ecranPrecedent = if (isCompact) SequenceEcrans.precedent(ecranCourant, afficherSorts) else null
    val ecranSuivant = if (isCompact) SequenceEcrans.suivant(ecranCourant, afficherSorts) else null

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

    val imageUri = LocalBackgroundImageUri.current
    val margins = LocalVoyageurMargins.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (imageUri == null) Modifier.background(VoyageurColors.ParcheminBase)
                else Modifier
            )
            .padding(horizontal = margins.horizontal, vertical = margins.vertical)
            .then(draggableModifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCompact) Modifier.widthIn(max = 800.dp)
                    else Modifier.fillMaxWidth()
                )
                .align(Alignment.TopCenter)
        ) {
            BarreNavigationEcran(
                titre = titre,
                ecranCourant = ecranCourant,
                afficherSorts = afficherSorts,
                onNaviguerVers = onNaviguerVers
            )
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
        }
    }
}
