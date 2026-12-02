package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberFilePicker(onFilePicked: (String) -> Unit): () -> Unit {
    return {
        val dialog = FileDialog(null as Frame?, "Choisir une fiche", FileDialog.LOAD)
        dialog.isVisible = true
        if (dialog.file != null) {
            val file = File(dialog.directory, dialog.file)
            onFilePicked(file.readText())
        }
    }
}
