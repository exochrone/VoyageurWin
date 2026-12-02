package com.jb.voyageur.feature.caracteristiques.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jb.voyageur.core.domain.model.HeureNaissance
import com.jb.voyageur.core.domain.model.Sexe
import com.jb.voyageur.core.domain.usecase.ChampDescription
import com.jb.voyageur.core.ui.composable.CaracteristiqueRow
import com.jb.voyageur.core.ui.composable.HeureNaissancePicker
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.FormatPhysique
import com.jb.voyageur.feature.caracteristiques.ChampAffichage
import com.jb.voyageur.feature.caracteristiques.CaracteristiquesUiState
import com.jb.voyageur.core.ui.composable.VoyageurAlertDialog
import com.jb.voyageur.core.ui.composable.VoyageurTextButton
import com.jb.voyageur.core.ui.composable.voyageurTextFieldColors
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.util.onDesktopHover
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun SectionDescription(
    uiState: CaracteristiquesUiState.Success,
    onDescriptionChange: (ChampDescription, String) -> Unit,
    onPoidsSaisi: (Int) -> Unit,
    onTailleCmSaisie: (Int) -> Unit,
    onBeauteChange: (Int) -> Unit,
    onHeureNaissanceChange: (HeureNaissance) -> Unit,
    onDemanderAide: (ChampAffichage) -> Unit,
    onFermerAide: () -> Unit = {},
    modifier: Modifier = Modifier,
    visible: Boolean = true
) {
    var editChamp by remember { mutableStateOf<Pair<ChampDescription, String>?>(null) }
    val spacing = 0.dp
    var isHeureHovered by remember { mutableStateOf(false) }
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isDesktop = widthSizeClass != WindowWidthSizeClass.Compact

    LaunchedEffect(uiState.heureNaissance, isHeureHovered) {
        if (isHeureHovered) {
            onDemanderAide(ChampAffichage.Heure(uiState.heureNaissance))
        }
    }

    AnimatedVisibility(visible = visible) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(0.80f),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(bottom = spacing)
                    ) {
                        Text(
                            text = stringResource(Res.string.vrai_revant),
                            fontFamily = FontFamily.Serif, fontSize = 14.sp,
                            fontWeight = if (!uiState.hautRevant) FontWeight.Bold else FontWeight.Normal,
                            color = if (!uiState.hautRevant) VoyageurColors.NomCaracteristique else Color.Gray,
                            modifier = Modifier.clickable { onDescriptionChange(ChampDescription.HAUT_REVANT, "false") }
                        )
                        Text(text = "/", color = Color.Gray, fontFamily = FontFamily.Serif, fontSize = 14.sp)
                        Text(
                            text = stringResource(Res.string.haut_revant),
                            fontFamily = FontFamily.Serif, fontSize = 14.sp,
                            fontWeight = if (uiState.hautRevant) FontWeight.Bold else FontWeight.Normal,
                            color = if (uiState.hautRevant) VoyageurColors.NomCaracteristique else Color.Gray,
                            modifier = Modifier.clickable { onDescriptionChange(ChampDescription.HAUT_REVANT, "true") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = spacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = if (isDesktop) Modifier.wrapContentWidth() else Modifier.weight(0.70f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.homme),
                                fontFamily = FontFamily.Serif, fontSize = 14.sp,
                                fontWeight = if (uiState.sexe == Sexe.HOMME) FontWeight.Bold else FontWeight.Normal,
                                color = if (uiState.sexe == Sexe.HOMME) VoyageurColors.NomCaracteristique else Color.Gray,
                                modifier = Modifier.clickable { onDescriptionChange(ChampDescription.SEXE, Sexe.HOMME.name) }
                            )
                            Text(text = "/", color = Color.Gray, fontFamily = FontFamily.Serif, fontSize = 14.sp)
                            Text(
                                text = stringResource(Res.string.femme),
                                fontFamily = FontFamily.Serif, fontSize = 14.sp,
                                fontWeight = if (uiState.sexe == Sexe.FEMME) FontWeight.Bold else FontWeight.Normal,
                                color = if (uiState.sexe == Sexe.FEMME) VoyageurColors.NomCaracteristique else Color.Gray,
                                modifier = Modifier.clickable { onDescriptionChange(ChampDescription.SEXE, Sexe.FEMME.name) }
                            )
                        }
                        if (isDesktop) Spacer(Modifier.width(48.dp).weight(1f))
                        Box(modifier = if (isDesktop) Modifier.wrapContentWidth() else Modifier.weight(0.30f)) {
                            DescriptionLabel(
                                label = stringResource(Res.string.description_age),
                                valeur = uiState.age?.toString() ?: "",
                                valueColor = Color.Black,
                                verticalPadding = 0.dp
                            ) { editChamp = ChampDescription.AGE to (uiState.age?.toString() ?: "") }
                        }
                        if (isDesktop) Spacer(Modifier.weight(3f))
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = spacing)) {
                        Box(modifier = if (isDesktop) Modifier.wrapContentWidth() else Modifier.weight(0.5f)) {
                            DescriptionLabel(
                                label = stringResource(Res.string.description_taille),
                                valeur = uiState.tailleCm?.let { FormatPhysique.formatTailleCm(it) } ?: "—",
                                valueColor = Color.Black,
                                verticalPadding = 0.dp
                            ) { editChamp = ChampDescription.TAILLE_CM to (uiState.tailleCm?.toString() ?: "") }
                        }
                        if (isDesktop) Spacer(Modifier.width(48.dp).weight(1f))
                        Box(modifier = if (isDesktop) Modifier.wrapContentWidth() else Modifier.weight(0.5f)) {
                            DescriptionLabel(
                                label = stringResource(Res.string.description_poids),
                                valeur = uiState.poidsKg?.let { FormatPhysique.formatPoids(it) } ?: "—",
                                valueColor = Color.Black,
                                verticalPadding = 0.dp
                            ) { editChamp = ChampDescription.POIDS_KG to (uiState.poidsKg?.toString() ?: "") }
                        }
                        if (isDesktop) Spacer(Modifier.weight(3f))
                    }
                }

                Box(
                    modifier = Modifier.weight(0.20f)
                        .onDesktopHover(onEnter = { isHeureHovered = true }, onExit = { isHeureHovered = false; onFermerAide() }),
                    contentAlignment = Alignment.Center
                ) {
                    HeureNaissancePicker(
                        heureCourante = uiState.heureNaissance,
                        onHeureChange = onHeureNaissanceChange,
                        onAideRequise = { onDemanderAide(ChampAffichage.Heure(uiState.heureNaissance)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = spacing)) {
                Box(modifier = if (isDesktop) Modifier.wrapContentWidth() else Modifier.weight(0.5f)) {
                    DescriptionLabel(
                        label = stringResource(Res.string.description_cheveux),
                        valeur = uiState.cheveux,
                        valueColor = Color.Black,
                        verticalPadding = 0.dp
                    ) { editChamp = ChampDescription.CHEVEUX to uiState.cheveux }
                }
                if (isDesktop) Spacer(Modifier.width(48.dp).weight(1f))
                Box(modifier = if (isDesktop) Modifier.wrapContentWidth() else Modifier.weight(0.5f)) {
                    DescriptionLabel(
                        label = stringResource(Res.string.description_yeux),
                        valeur = uiState.yeux,
                        valueColor = Color.Black,
                        verticalPadding = 0.dp
                    ) { editChamp = ChampDescription.YEUX to uiState.yeux }
                }
                if (isDesktop) Spacer(Modifier.weight(3f))
            }

            Column(modifier = Modifier.fillMaxWidth().clickable { editChamp = ChampDescription.SIGNE_PARTICULIER to uiState.signeParticulier }.padding(bottom = spacing)) {
                Text(text = stringResource(Res.string.description_signes_particuliers), color = VoyageurColors.NomCaracteristique, fontFamily = FontFamily.Serif, fontSize = 14.sp)
                if (uiState.signeParticulier.isNotBlank()) {
                    Text(text = uiState.signeParticulier, color = Color.Black, fontWeight = FontWeight.Normal, fontFamily = FontFamily.Serif, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
                }
            }

            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(bottom = spacing), verticalAlignment = Alignment.CenterVertically) {
                val maxBeaute = 10 + (uiState.beaute - 10).coerceAtLeast(0) + uiState.pointsRestants
                CaracteristiqueRow(
                    nom = stringResource(Res.string.aide_beaute_titre),
                    valeur = uiState.beaute,
                    min = 3, max = minOf(16, maxBeaute),
                    valeurDisplay = uiState.beaute.toString(),
                    labelFontFamily = FontFamily.Serif, valueFontFamily = FontFamily.Serif,
                    spacerEnabled = false,
                    onValeurChange = onBeauteChange,
                    onAideRequise = { onDemanderAide(ChampAffichage.Beaute) },
                    onFermerAide = onFermerAide,
                    modifier = Modifier.wrapContentWidth()
                )
                Text(text = when (uiState.beaute) {
                    3 -> stringResource(Res.string.beaute_3)
                    4 -> stringResource(Res.string.beaute_4)
                    5 -> stringResource(Res.string.beaute_5)
                    6 -> stringResource(Res.string.beaute_6)
                    7 -> stringResource(Res.string.beaute_7)
                    8 -> stringResource(Res.string.beaute_8)
                    9 -> stringResource(Res.string.beaute_9)
                    10 -> stringResource(Res.string.beaute_10)
                    11 -> stringResource(Res.string.beaute_11)
                    12 -> stringResource(Res.string.beaute_12)
                    13 -> stringResource(Res.string.beaute_13)
                    14 -> stringResource(Res.string.beaute_14)
                    15 -> stringResource(Res.string.beaute_15)
                    16 -> stringResource(Res.string.beaute_16)
                    else -> ""
                }, fontFamily = FontFamily.Serif, fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Color.Black, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 8.dp))
            }
            HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.1f))
        }
    }

    editChamp?.let { (champ, valeur) ->
        var tempValeur by remember { mutableStateOf(TextFieldValue(text = valeur, selection = TextRange(0, valeur.length))) }
        val focusRequester = remember { FocusRequester() }
        val isNumeric = champ in listOf(ChampDescription.AGE, ChampDescription.TAILLE_CM, ChampDescription.POIDS_KG)
        val dialogTitle = when(champ) {
            ChampDescription.TAILLE_CM -> stringResource(Res.string.description_taille) + " " + FormatPhysique.formatFourchetteTaille(uiState.caracteristiques.taille, uiState.sexe)
            ChampDescription.POIDS_KG -> stringResource(Res.string.description_poids) + " " + FormatPhysique.formatFourchettePoids(uiState.caracteristiques.taille)
            ChampDescription.CHEVEUX -> stringResource(Res.string.description_couleur_cheveux)
            ChampDescription.YEUX -> stringResource(Res.string.description_couleur_yeux)
            else -> stringResource(getLabelRes(champ))
        }
        val valider = {
            val text = tempValeur.text
            when (champ) {
                ChampDescription.TAILLE_CM -> text.toIntOrNull()?.let { onTailleCmSaisie(it) }
                ChampDescription.POIDS_KG -> text.toIntOrNull()?.let { onPoidsSaisi(it) }
                else -> onDescriptionChange(champ, text)
            }
            editChamp = null
        }
        VoyageurAlertDialog(
            onDismissRequest = { editChamp = null },
            title = { Text(stringResource(Res.string.dialog_edit_title, dialogTitle)) },
            text = {
                OutlinedTextField(
                    value = tempValeur,
                    onValueChange = { nouvelleValeur ->
                        if (!isNumeric || nouvelleValeur.text.all { it.isDigit() }) {
                            tempValeur = nouvelleValeur
                        }
                    },
                    singleLine = true,
                    keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done) else KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { valider() }),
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
                        },
                    colors = voyageurTextFieldColors()
                )
            },
            confirmButton = {
                VoyageurTextButton(onClick = valider) { Text(stringResource(Res.string.valider)) }
            },
            dismissButton = { VoyageurTextButton(onClick = { editChamp = null }) { Text(stringResource(Res.string.annuler)) } }
        )
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    }
}

@Composable
fun DescriptionLabel(
    label: String, valeur: String, modifier: Modifier = Modifier, verticalPadding: androidx.compose.ui.unit.Dp = 1.dp,
    valueColor: Color = VoyageurColors.ValeurCaracteristique, onClick: () -> Unit
) {
    Row(modifier = modifier.clickable { onClick() }.padding(vertical = verticalPadding), verticalAlignment = Alignment.CenterVertically) {
        Text(text = "$label ", color = VoyageurColors.NomCaracteristique, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 14.sp)
        Text(text = valeur.ifBlank { "—" }, color = valueColor, fontWeight = FontWeight.Normal, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 14.sp)
    }
}

private fun getLabelRes(champ: ChampDescription): StringResource = when (champ) {
    ChampDescription.NOM -> Res.string.description_nom
    ChampDescription.CHEVEUX -> Res.string.description_cheveux
    ChampDescription.YEUX -> Res.string.description_yeux
    ChampDescription.SIGNE_PARTICULIER -> Res.string.description_signes_particuliers
    ChampDescription.AGE -> Res.string.description_age
    ChampDescription.TAILLE_CM -> Res.string.description_taille
    ChampDescription.POIDS_KG -> Res.string.description_poids
    ChampDescription.SEXE -> Res.string.homme
    ChampDescription.HAUT_REVANT -> Res.string.haut_revant
}
