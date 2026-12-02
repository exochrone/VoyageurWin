package com.jb.voyageur.feature.sauvegarde

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jb.voyageur.core.ui.composable.ParcheminBackground
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.rememberFileSaver
import com.jb.voyageur.feature.main.MainViewModel
import com.jb.voyageur.feature.main.PdfExportState
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun SauvegardeScreen(
    viewModel: MainViewModel
) {
    val voyageurNom by viewModel.voyageurNom.collectAsStateWithLifecycle()
    val pdfExportState by viewModel.pdfExportState.collectAsStateWithLifecycle()

    val jsonSaver = rememberFileSaver(mimeType = "application/octet-stream") {
        viewModel.getSerializedVoyageur()?.encodeToByteArray()
    }

    val txtSaver = rememberFileSaver(mimeType = "text/plain") {
        viewModel.getExportTxt()?.encodeToByteArray()
    }

    ParcheminBackground(modifier = Modifier.fillMaxSize(), scrollable = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = { 
                    val fileName = if (voyageurNom.isBlank()) "voyageur.rdd" else "$voyageurNom.rdd"
                    jsonSaver(fileName)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoyageurColors.DialogText
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = stringResource(Res.string.sauvegarde_bouton_json),
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { 
                    viewModel.onExportPdf()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoyageurColors.DialogText
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = stringResource(Res.string.sauvegarde_bouton_pdf),
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { 
                    val fileName = if (voyageurNom.isBlank()) "voyageur.txt" else "$voyageurNom.txt"
                    txtSaver(fileName)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoyageurColors.DialogText
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = stringResource(Res.string.sauvegarde_bouton_txt),
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (pdfExportState is PdfExportState.Loading) {
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(color = Color.Black)
            }
        }
    }
}
