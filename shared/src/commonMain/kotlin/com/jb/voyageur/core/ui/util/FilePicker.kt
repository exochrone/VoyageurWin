package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable

@Composable
expect fun rememberFilePicker(onFilePicked: (String) -> Unit): () -> Unit
