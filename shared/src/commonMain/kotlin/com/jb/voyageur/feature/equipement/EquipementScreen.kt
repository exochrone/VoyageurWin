package com.jb.voyageur.feature.equipement

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jb.voyageur.core.domain.model.*
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.onDesktopScroll
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun EquipementScreen(
    voyageurId: Long,
    onNaviguerVers: (EcranCreation) -> Unit,
    viewModel: EquipementViewModel
) {
    val uiState     by viewModel.uiState.collectAsStateWithLifecycle()
    val messageErreur by viewModel.messageErreur.collectAsStateWithLifecycle()

    MainContentScaffold(
        titre = stringResource(Res.string.menu_equipement),
        ecranCourant = EcranCreation.EQUIPEMENT,
        afficherSorts = (uiState as? EquipementUiState.Success)?.aDesSortsAccessibles ?: false,
        onNaviguerVers = onNaviguerVers
    ) {
        when (val state = uiState) {
            EquipementUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VoyageurColors.NomCaracteristique)
                }
            }
            EquipementUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Erreur de chargement...", fontFamily = FontFamily.Serif)
                }
            }
            is EquipementUiState.Success -> {
                EquipementContent(
                    uiState        = state,
                    onNaviguerVers = onNaviguerVers,
                    onAcheter      = viewModel::onAcheter,
                    onRembourser   = viewModel::onRembourser
                )
            }
        }
    }

    messageErreur?.let { msgRes ->
        VoyageurAlertDialog(
            onDismissRequest = viewModel::effacerErreur,
            title = { Text(stringResource(Res.string.equipement_achat_impossible_titre)) },
            text = { Text(stringResource(msgRes)) },
            confirmButton = {
                VoyageurTextButton(onClick = viewModel::effacerErreur) {
                    Text(stringResource(Res.string.valider))
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EquipementContent(
    uiState: EquipementUiState.Success,
    onNaviguerVers: (EcranCreation) -> Unit,
    onAcheter: (ObjetEquipement) -> Unit,
    onRembourser: (String) -> Unit
) {
    val aDesPossedes = uiState.colonnePossedes.groupes.isNotEmpty()
    val nbColonnes = (if (aDesPossedes) 1 else 0) + uiState.colonnesCatalogue.size
    val etatsListes = remember { mutableMapOf<String, LazyListState>() }
    fun etatPour(cle: String) = etatsListes.getOrPut(cle) { LazyListState() }
    val pagerState = rememberPagerState { nbColonnes }
    val scope = rememberCoroutineScope()

    var avaitDesPossedes by remember { mutableStateOf(aDesPossedes) }
    LaunchedEffect(aDesPossedes) {
        if (aDesPossedes && !avaitDesPossedes) {
            // L'onglet "Possédés" apparaît à l'index 0, on décale pour rester sur le catalogue actuel
            pagerState.scrollToPage(pagerState.currentPage + 1)
        } else if (!aDesPossedes && avaitDesPossedes) {
            // L'onglet "Possédés" disparaît, on décale vers la gauche
            pagerState.scrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
        avaitDesPossedes = aDesPossedes
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                modifier = Modifier.onDesktopScroll { delta ->
                    val nextIndex = if (delta > 0f) {
                        (pagerState.currentPage + 1).coerceAtMost(nbColonnes - 1)
                    } else {
                        (pagerState.currentPage - 1).coerceAtLeast(0)
                    }
                    if (nextIndex != pagerState.currentPage) {
                        scope.launch { pagerState.animateScrollToPage(nextIndex) }
                    }
                },
                containerColor = Color.Transparent,
                contentColor = VoyageurColors.NomCaracteristique,
                edgePadding = 8.dp,
                divider = {},
                indicator = { tabPositions ->
                    if (pagerState.currentPage < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            color = VoyageurColors.NomCaracteristique
                        )
                    }
                }
            ) {
                if (aDesPossedes) {
                    Tab(
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        text = {
                            Text(
                                text = stringResource(Res.string.equipement_possede_titre),
                                fontFamily = getLuminariFontFamily(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    )
                }
                uiState.colonnesCatalogue.forEachIndexed { index, col ->
                    val tabIndex = if (aDesPossedes) index + 1 else index
                    Tab(
                        selected = pagerState.currentPage == tabIndex,
                        onClick = { scope.launch { pagerState.animateScrollToPage(tabIndex) } },
                        text = {
                            Text(
                                text = col.categorie.nom,
                                fontFamily = getLuminariFontFamily(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = VoyageurColors.NomCaracteristique
                            )
                        }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AvecMargeContenu(Modifier.fillMaxSize()) { marge ->
                    Column(modifier = Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.weight(1f).clipToBounds().padding(top = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) { page ->
                            if (aDesPossedes && page == 0) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    ColonnePossedes(
                                        colonne = uiState.colonnePossedes,
                                        onAcheter = onAcheter,
                                        onRembourser = onRembourser,
                                        fortune = uiState.fortune,
                                        state = etatPour("possedes"),
                                        contentPadding = PaddingValues(start = marge, end = marge + 12.dp)
                                    )
                                    BarreDefilement(
                                        state = etatPour("possedes"),
                                        modifier = Modifier.align(Alignment.TopEnd).fillMaxHeight()
                                    )
                                }
                            } else {
                                val catalogueIndex = if (aDesPossedes) page - 1 else page
                                val colCat = uiState.colonnesCatalogue[catalogueIndex]
                                Box(modifier = Modifier.fillMaxSize()) {
                                    ColonneCatalogue(
                                        colonne = colCat,
                                        onAcheter = onAcheter,
                                        onRembourser = onRembourser,
                                        fortune = uiState.fortune,
                                        state = etatPour(colCat.categorie.nom),
                                        contentPadding = PaddingValues(start = marge, end = marge + 12.dp)
                                    )
                                    BarreDefilement(
                                        state = etatPour(colCat.categorie.nom),
                                        modifier = Modifier.align(Alignment.TopEnd).fillMaxHeight()
                                    )
                                }
                            }
                        }

                        // Pied de page : Fortune et Encombrement
                        Surface(
                            color = VoyageurColors.ParcheminBase.copy(alpha = 0.3f),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp + marge, vertical = 12.dp).padding(end = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(Res.string.equipement_fortune, uiState.fortune),
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.fortune < 0) VoyageurColors.ValeurCaracteristique else VoyageurColors.NomCaracteristique
                                )

                                val encTotalStr = formatEnc(uiState.colonnePossedes.encTotal)
                                val encMaxStr = formatEnc(uiState.encMax)
                                Text(
                                    text = "Encombrement total : $encTotalStr / $encMaxStr",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.colonnePossedes.encTotal > uiState.encMax) VoyageurColors.ValeurCaracteristique else VoyageurColors.NomCaracteristique
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatEnc(value: Float): String {
    val rounded = (kotlin.math.round(value * 10f) / 10f)
    return if (rounded % 1.0f == 0.0f) {
        rounded.toInt().toString()
    } else {
        rounded.toString().replace('.', ',')
    }
}

@Composable
fun ColonnePossedes(
    colonne: ColonneEquipement.Possedes,
    onAcheter: (ObjetEquipement) -> Unit,
    onRembourser: (String) -> Unit,
    fortune: Int,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(end = 12.dp)
) {
    if (colonne.groupes.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.equipement_aucun_objet),
                fontFamily = FontFamily.Serif,
                color = VoyageurColors.NomCaracteristique.copy(alpha = 0.5f)
            )
        }
        return
    }

    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding
    ) {
        colonne.groupes.forEach { (categorie, objets) ->
            item(key = "header_$categorie") {
                Surface(
                    color = VoyageurColors.NomCaracteristique.copy(alpha = 0.05f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = categorie,
                        fontFamily = getLuminariFontFamily(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
            items(objets, key = { it.nom }) { objet ->
                ObjetPossedeRow(
                    objet = objet,
                    onAcheter = { onAcheter(ObjetEquipement(objet.nom, objet.encombrementUnitaire, objet.prixUnitaire)) },
                    onRembourser = { onRembourser(objet.nom) },
                    canAfford = fortune >= objet.prixUnitaire
                )
                HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.06f))
            }
        }
    }
}

@Composable
fun ObjetPossedeRow(
    objet: ObjetPossede,
    onAcheter: () -> Unit,
    onRembourser: () -> Unit,
    canAfford: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = objet.nom,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            val encStr = formatEnc(objet.encombrementTotal)
            Text(
                text = "Enc : $encStr - Prix : ${objet.prixTotal}d",
                fontFamily = FontFamily.Serif,
                fontSize = 14.sp,
                color = VoyageurColors.NomCaracteristique.copy(alpha = 0.8f)
            )
        }
        Text(
            text = "x${objet.quantite}",
            fontFamily = FontFamily.Serif,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        BoutonsAchatRemboursement(
            onAcheter = onAcheter,
            onRembourser = onRembourser,
            acheterEnabled = canAfford
        )
    }
}

@Composable
fun ColonneCatalogue(
    colonne: ColonneEquipement.Catalogue,
    onAcheter: (ObjetEquipement) -> Unit,
    onRembourser: (String) -> Unit,
    fortune: Int,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(end = 12.dp)
) {
    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding
    ) {
        items(colonne.categorie.objets, key = { it.nom }) { objet ->
            val quantite = colonne.quantitesAchetees[objet.nom] ?: 0
            ObjetCatalogueRow(
                objet = objet,
                quantite = quantite,
                onAcheter = { onAcheter(objet) },
                onRembourser = { onRembourser(objet.nom) },
                canAfford = fortune >= objet.prix
            )
            HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.06f))
        }
    }
}

@Composable
fun ObjetCatalogueRow(
    objet: ObjetEquipement,
    quantite: Int,
    onAcheter: () -> Unit,
    onRembourser: () -> Unit,
    canAfford: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = objet.nom,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            val encStr = formatEnc(objet.encombrement)
            Text(
                text = "Enc : $encStr - Prix : ${objet.prix}d",
                fontFamily = FontFamily.Serif,
                fontSize = 14.sp,
                color = VoyageurColors.NomCaracteristique.copy(alpha = 0.8f)
            )
        }
        if (quantite > 0) {
            Text(
                text = "x$quantite",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        BoutonsAchatRemboursement(
            onAcheter = onAcheter,
            onRembourser = onRembourser,
            rembourserEnabled = quantite > 0,
            acheterEnabled = canAfford
        )
    }
}

@Composable
fun BoutonsAchatRemboursement(
    onAcheter: () -> Unit,
    onRembourser: () -> Unit,
    modifier: Modifier = Modifier,
    rembourserEnabled: Boolean = true,
    acheterEnabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            onClick = onAcheter,
            enabled = acheterEnabled,
            modifier = Modifier.size(32.dp),
            shape = MaterialTheme.shapes.extraSmall,
            color = if (acheterEnabled) VoyageurColors.NomCaracteristique.copy(alpha = 0.15f)
                    else Color.Gray.copy(alpha = 0.1f),
            contentColor = if (acheterEnabled) VoyageurColors.NomCaracteristique
                          else Color.Gray
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("+", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
        Surface(
            onClick = onRembourser,
            enabled = rembourserEnabled,
            modifier = Modifier.size(32.dp),
            shape = MaterialTheme.shapes.extraSmall,
            color = if (rembourserEnabled) VoyageurColors.ValeurCaracteristique.copy(alpha = 0.15f) 
                    else Color.Gray.copy(alpha = 0.1f),
            contentColor = if (rembourserEnabled) VoyageurColors.ValeurCaracteristique 
                          else Color.Gray
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("-", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
    }
}
