package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable

@Composable
expect fun rememberFileSaver(mimeType: String, onDataRequested: suspend () -> ByteArray?): (fileName: String) -> Unit
