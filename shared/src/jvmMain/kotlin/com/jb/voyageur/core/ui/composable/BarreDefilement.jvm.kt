package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jb.voyageur.core.ui.theme.VoyageurColors

@Composable
actual fun BarreDefilement(state: LazyListState, modifier: Modifier) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(state),
        modifier = modifier,
        style = ScrollbarStyle(
            thickness = 8.dp,
            minimalHeight = 32.dp,
            shape = RoundedCornerShape(4.dp),
            hoverDurationMillis = 300,
            unhoverColor = VoyageurColors.NomCaracteristique.copy(alpha = 0.25f),
            hoverColor = VoyageurColors.NomCaracteristique.copy(alpha = 0.5f)
        )
    )
}

@Composable
actual fun BarreDefilement(state: ScrollState, modifier: Modifier) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(state),
        modifier = modifier,
        style = ScrollbarStyle(
            thickness = 8.dp,
            minimalHeight = 32.dp,
            shape = RoundedCornerShape(4.dp),
            hoverDurationMillis = 300,
            unhoverColor = VoyageurColors.NomCaracteristique.copy(alpha = 0.25f),
            hoverColor = VoyageurColors.NomCaracteristique.copy(alpha = 0.5f)
        )
    )
}
