package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable

@Composable
expect fun VoyageurBackHandler(enabled: Boolean = true, onBack: () -> Unit)
