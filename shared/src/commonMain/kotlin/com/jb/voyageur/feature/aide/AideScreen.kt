package com.jb.voyageur.feature.aide

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.jb.voyageur.core.ui.composable.ParcheminBackground
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.getAideFileName
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownPadding
import voyageur.shared.generated.resources.Res

@Composable
fun AideScreen() {
    var markdownContent by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        markdownContent = try {
            val fileName = "files/${getAideFileName()}"
            Res.readBytes(fileName).decodeToString().replace("\r\n", "\n").trim()
        } catch (e: Exception) {
            "Erreur lors du chargement de l'aide."
        }
    }

    ParcheminBackground(modifier = Modifier.fillMaxSize(), scrollable = true) {
        if (markdownContent == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VoyageurColors.NomCaracteristique)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .padding(bottom = 32.dp)
            ) {
                    Markdown(
                        content = markdownContent!!,
                        colors = markdownColor(text = Color.Black),
                        typography = markdownTypography(
                            h1 = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif),
                            h2 = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Serif),
                            h3 = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                            paragraph = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Serif
                            )
                        ),
                        padding = markdownPadding(block = 8.dp)
                    )
            }
        }
    }
}
