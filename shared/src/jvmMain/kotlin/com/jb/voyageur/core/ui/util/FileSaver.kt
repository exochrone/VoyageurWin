package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.prefs.Preferences
import javax.swing.JFileChooser
import javax.swing.JOptionPane

@Composable
actual fun rememberFileSaver(mimeType: String, onDataRequested: suspend () -> ByteArray?): (String) -> Unit {
    val scope = rememberCoroutineScope()
    return { fileName ->
        val prefs = Preferences.userRoot().node("com/jb/voyageur/files")
        val lastDirStr = prefs.get("last_dir", System.getProperty("user.home"))
        val lastDir = File(lastDirStr)
        val initialDir = if (lastDir.exists() && lastDir.isDirectory) lastDir else File(System.getProperty("user.home"))

        val isLinux = System.getProperty("os.name").lowercase().contains("linux")

        if (isLinux) {
            val chooser = JFileChooser(initialDir)
            chooser.dialogTitle = "Enregistrer sous"
            chooser.selectedFile = File(initialDir, fileName)
            val result = chooser.showSaveDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) {
                var file = chooser.selectedFile
                val extension = fileName.substringAfterLast('.', "")
                if (extension.isNotEmpty() && !file.name.endsWith(".$extension", ignoreCase = true)) {
                    file = File(file.parentFile, "${file.name}.$extension")
                }
                val proceed = if (file.exists()) {
                    val confirm = JOptionPane.showConfirmDialog(
                        null,
                        "Le fichier ${file.name} existe déjà. Voulez-vous l'écraser ?",
                        "Confirmer l'écrasement",
                        JOptionPane.YES_NO_OPTION
                    )
                    confirm == JOptionPane.YES_OPTION
                } else {
                    true
                }

                if (proceed) {
                    prefs.put("last_dir", file.parent ?: initialDir.absolutePath)
                    scope.launch {
                        try {
                            val data = withContext(Dispatchers.IO) {
                                onDataRequested()
                            }
                            if (data != null) {
                                withContext(Dispatchers.IO) {
                                    file.writeBytes(data)
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    JOptionPane.showMessageDialog(
                                        null,
                                        "Aucune donnée à enregistrer",
                                        "Information",
                                        JOptionPane.INFORMATION_MESSAGE
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                JOptionPane.showMessageDialog(
                                    null,
                                    "Erreur lors de l'enregistrement : ${e.message}",
                                    "Erreur",
                                    JOptionPane.ERROR_MESSAGE
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val dialog = FileDialog(null as Frame?, "Enregistrer sous", FileDialog.SAVE)
            dialog.directory = initialDir.absolutePath
            dialog.file = fileName
            dialog.isVisible = true
            if (dialog.file != null) {
                val dir = dialog.directory ?: initialDir.absolutePath
                val file = File(dir, dialog.file)
                prefs.put("last_dir", dir)
                scope.launch {
                    try {
                        val data = withContext(Dispatchers.IO) {
                            onDataRequested()
                        }
                        if (data != null) {
                            withContext(Dispatchers.IO) {
                                file.writeBytes(data)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                JOptionPane.showMessageDialog(
                                    null,
                                    "Aucune donnée à enregistrer",
                                    "Information",
                                    JOptionPane.INFORMATION_MESSAGE
                                )
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            JOptionPane.showMessageDialog(
                                null,
                                "Erreur lors de l'enregistrement : ${e.message}",
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE
                            )
                        }
                    }
                }
            }
        }
    }
}
