package com.jb.voyageur.core.ui.util

import androidx.compose.runtime.Composable
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.prefs.Preferences
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter

@Composable
actual fun rememberFilePicker(onFilePicked: (String) -> Unit): () -> Unit {
    return {
        val prefs = Preferences.userRoot().node("com/jb/voyageur/files")
        val lastDirStr = prefs.get("last_dir", System.getProperty("user.home"))
        val lastDir = File(lastDirStr)
        val initialDir = if (lastDir.exists() && lastDir.isDirectory) lastDir else File(System.getProperty("user.home"))

        val isLinux = System.getProperty("os.name").lowercase().contains("linux")

        if (isLinux) {
            val chooser = JFileChooser(initialDir)
            chooser.dialogTitle = "Choisir une fiche"
            chooser.fileFilter = FileNameExtensionFilter("Fiche Voyageur (*.rdd)", "rdd")
            val result = chooser.showOpenDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) {
                val file = chooser.selectedFile
                if (file != null && file.exists()) {
                    prefs.put("last_dir", file.parent ?: initialDir.absolutePath)
                    try {
                        val content = file.readText()
                        onFilePicked(content)
                    } catch (e: Exception) {
                        JOptionPane.showMessageDialog(
                            null,
                            "Erreur lors de la lecture du fichier : ${e.message}",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE
                        )
                    }
                }
            }
        } else {
            val dialog = FileDialog(null as Frame?, "Choisir une fiche", FileDialog.LOAD)
            dialog.directory = initialDir.absolutePath
            dialog.isVisible = true
            if (dialog.file != null) {
                val dir = dialog.directory ?: initialDir.absolutePath
                val file = File(dir, dialog.file)
                prefs.put("last_dir", dir)
                try {
                    val content = file.readText()
                    onFilePicked(content)
                } catch (e: Exception) {
                    JOptionPane.showMessageDialog(
                        null,
                        "Erreur lors de la lecture du fichier : ${e.message}",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                    )
                }
            }
        }
    }
}
