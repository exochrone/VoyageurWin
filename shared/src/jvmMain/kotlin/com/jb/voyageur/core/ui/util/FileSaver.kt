package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberFileSaver(mimeType: String, onDataRequested: suspend () -> ByteArray?): (String) -> Unit {
    val scope = rememberCoroutineScope()
    return { fileName ->
        val dialog = FileDialog(null as Frame?, "Enregistrer sous", FileDialog.SAVE)
        dialog.file = fileName
        dialog.isVisible = true
        if (dialog.file != null) {
            val file = File(dialog.directory, dialog.file)
            scope.launch {
                val data = onDataRequested()
                if (data != null) {
                    file.writeBytes(data)
                }
            }
        }
    }
}
