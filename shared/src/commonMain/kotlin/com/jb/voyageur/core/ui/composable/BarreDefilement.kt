package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun BarreDefilement(state: LazyListState, modifier: Modifier = Modifier)

@Composable
expect fun BarreDefilement(state: ScrollState, modifier: Modifier = Modifier)
