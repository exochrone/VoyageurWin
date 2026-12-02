package com.jb.voyageur.feature.archetype

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun ArchetypeScreen(
    voyageurId: Long,
    onNaviguerVers: (EcranCreation) -> Unit,
    viewModel: ArchetypeViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorDialog by viewModel.errorDialog.collectAsStateWithLifecycle()

    MainContentScaffold(
        titre = stringResource(Res.string.menu_archetype),
        ecranCourant = EcranCreation.ARCHETYPE,
        afficherSorts = (uiState as? ArchetypeUiState.Success)?.aDesSortsAccessibles ?: false,
        onNaviguerVers = onNaviguerVers
    ) {
        when (val state = uiState) {
            ArchetypeUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VoyageurColors.NomCaracteristique)
                }
            }
            ArchetypeUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Erreur de chargement...", fontFamily = FontFamily.Serif)
                }
            }
            is ArchetypeUiState.Success -> {
                ArchetypeContent(
                    uiState             = state,
                    onNiveauSelectionne = viewModel::onNiveauSelectionne,
                    onCompetenceTappee  = viewModel::onCompetenceTappee
                )
            }
        }
    }

    errorDialog?.let { message ->
        VoyageurAlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text(stringResource(Res.string.archetype_choix_impossible), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            text = { Text(message, fontFamily = FontFamily.Serif) },
            confirmButton = {
                VoyageurTextButton(onClick = viewModel::dismissError) {
                    Text(stringResource(Res.string.valider))
                }
            }
        )
    }
}

@Composable
fun ArchetypeContent(
    uiState: ArchetypeUiState.Success,
    onNiveauSelectionne: (Int) -> Unit,
    onCompetenceTappee: (String) -> Unit
) {
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact
    val etatListe = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            // --- Colonne gauche (Niveaux) ---
            Column(
                modifier = Modifier
                    .width(140.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp, start = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text       = stringResource(Res.string.archetype_niveau),
                        fontFamily = FontFamily.Serif,
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines   = 1,
                        softWrap   = false,
                        color      = if (uiState.estComplet) VoyageurColors.NomCaracteristique.copy(alpha = 0.3f) else VoyageurColors.NomCaracteristique
                    )
                    Text(
                        text       = "Nombre",
                        fontFamily = FontFamily.Serif,
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines   = 1,
                        softWrap   = false,
                        color      = if (uiState.estComplet) VoyageurColors.NomCaracteristique.copy(alpha = 0.3f) else VoyageurColors.NomCaracteristique
                    )
                }
                HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.3f))

                uiState.colonneGauche.forEach { item ->
                    NiveauArchetypeRow(
                        item = item,
                        estComplet = uiState.estComplet,
                    ) {
                        if (!uiState.estComplet && (item.restant > 0)) onNiveauSelectionne(item.niveau)
                    }
                }
            }

            VerticalDivider(
                color = VoyageurColors.NomCaracteristique.copy(alpha = 0.2f),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )

            // --- Colonne droite (Compétences) ---
            LazyColumn(
                state = etatListe,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(start = 0.dp, end = 12.dp, top = 8.dp, bottom = 16.dp)
            ) {
                uiState.colonneDroite.forEach { categorie ->
                    item(key = "titre_${categorie.titre}") {
                        Text(
                            text = stringResource(categorie.titre),
                            fontFamily = getLuminariFontFamily(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = VoyageurColors.NomCaracteristique,
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp)
                        )
                        HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.2f))
                    }

                    items(categorie.competences, key = { it.key }) { comp ->
                        CompetenceArchetypeRow(
                            comp = comp,
                            estComplet = uiState.estComplet,
                            onClick = { onCompetenceTappee(comp.key) }
                        )
                    }
                }
            }
        }
        BarreDefilement(etatListe, Modifier.align(Alignment.TopEnd).fillMaxHeight())
    }
}

@Composable
fun NiveauArchetypeRow(
    item: NiveauItem,
    estComplet: Boolean,
    onSelectionne: () -> Unit
) {
    val epuise = item.restant == 0 || estComplet
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !epuise, onClick = onSelectionne)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildString {
                if (item.selectionne) append("▶ ")
                append("+${item.niveau}")
            },
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            fontWeight = if (item.selectionne) FontWeight.Bold else FontWeight.Normal,
            color = when {
                item.selectionne -> Color.Red
                epuise -> VoyageurColors.NomCaracteristique.copy(alpha = 0.3f)
                else -> VoyageurColors.NomCaracteristique
            }
        )
        Text(
            text = item.restant.toString(),
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            fontWeight = if (item.selectionne) FontWeight.Bold else FontWeight.Normal,
            color = when {
                item.selectionne -> Color.Red
                epuise -> VoyageurColors.NomCaracteristique.copy(alpha = 0.3f)
                else -> VoyageurColors.NomCaracteristique
            },
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}

@Composable
fun CompetenceArchetypeRow(comp: CompetenceArchetype, estComplet: Boolean, onClick: () -> Unit) {
    val niveauStr = when (comp.niveau) {
        null -> "-"
        0 -> "0"
        else -> "+${comp.niveau}"
    }

    val aUnNiveau = comp.niveau != null
    val isClickable = !comp.estGrise && comp.niveau != 0 && (aUnNiveau || !estComplet)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isClickable) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = comp.nom,
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            fontWeight = if (aUnNiveau) FontWeight.Bold else FontWeight.Normal,
            color = when {
                comp.estGrise -> VoyageurColors.CompetenceGrisee
                aUnNiveau -> Color.Black
                else -> VoyageurColors.NomCaracteristique
            },
            modifier = Modifier.weight(1f)
        )
        Text(
            text = niveauStr,
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            fontWeight = if (aUnNiveau) FontWeight.Bold else FontWeight.Normal,
            color = when {
                comp.estGrise -> VoyageurColors.CompetenceGrisee
                comp.niveau == null -> VoyageurColors.NomCaracteristique
                else -> VoyageurColors.ValeurCaracteristique
            },
            modifier = Modifier.padding(start = 8.dp, end = 32.dp)
        )
    }
}
