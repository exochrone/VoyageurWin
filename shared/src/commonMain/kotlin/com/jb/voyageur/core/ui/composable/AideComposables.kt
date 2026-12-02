package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jb.voyageur.core.ui.theme.VoyageurColors

@Composable
fun InfoAideContent(
    titre: String,
    description: String,
    mentions: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp)) {
        Text(
            text = titre,
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        if (description.isNotEmpty()) {
            Spacer(Modifier.height(1.dp))
            Text(
                text = description,
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Color.Black
            )
        }
        mentions.forEach { mention ->
            Text(
                text = mention,
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AideBottomSheet(
    titre: String,
    description: String,
    mentions: List<String> = emptyList(),
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VoyageurColors.DialogBackground
    ) {
        InfoAideContent(titre = titre, description = description, mentions = mentions)
        Spacer(Modifier.height(32.dp))
    }
}
