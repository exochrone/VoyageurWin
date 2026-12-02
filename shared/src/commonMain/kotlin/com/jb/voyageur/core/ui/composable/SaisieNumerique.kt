package com.jb.voyageur.core.ui.composable

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun SaisieNumerique(
    titre: String,
    valeurInitiale: Int,
    min: Int,
    max: Int,
    autoriserSigne: Boolean = false,
    onValider: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var textFieldValue by remember {
        val text = valeurInitiale.toString()
        mutableStateOf(TextFieldValue(text = text, selection = TextRange(0, text.length)))
    }
    val focusRequester = remember { FocusRequester() }

    val valider = {
        val valeurSaisie = textFieldValue.text.toIntOrNull()
        if (valeurSaisie != null) {
            onValider(valeurSaisie.coerceIn(min, max))
        } else {
            onValider(valeurInitiale)
        }
    }

    VoyageurAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titre) },
        text = {
            TextField(
                value = textFieldValue,
                onValueChange = { nouvelleValeur ->
                    val valide = if (autoriserSigne) {
                        nouvelleValeur.text.all { it.isDigit() || it == '+' || it == '-' }
                    } else {
                        nouvelleValeur.text.all { it.isDigit() }
                    }
                    if (valide) {
                        textFieldValue = nouvelleValeur
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { valider() }),
                colors = voyageurSimpleTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                            valider()
                            true
                        } else {
                            false
                        }
                    }
            )
        },
        confirmButton = {
            VoyageurTextButton(onClick = valider) {
                Text(stringResource(Res.string.valider))
            }
        },
        dismissButton = {
            VoyageurTextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.annuler))
            }
        }
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
