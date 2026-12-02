package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jb.voyageur.core.ui.theme.LargeurMaxContenu

@Composable
fun AvecMargeContenu(modifier: Modifier = Modifier, content: @Composable BoxScope.(marge: Dp) -> Unit) {
    BoxWithConstraints(modifier) {
        val marge = ((maxWidth - LargeurMaxContenu) / 2).coerceAtLeast(0.dp)
        content(marge)
    }
}
