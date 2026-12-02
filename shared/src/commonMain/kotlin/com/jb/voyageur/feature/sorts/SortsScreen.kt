package com.jb.voyageur.feature.sorts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jb.voyageur.core.domain.model.Sort
import com.jb.voyageur.core.domain.model.VoieDraconic
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.util.onDesktopScroll
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun SortsScreen(
    voyageurId: Long,
    onNaviguerVers: (EcranCreation) -> Unit,
    viewModel: SortsViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val messageErreur by viewModel.messageErreur.collectAsStateWithLifecycle()

    MainContentScaffold(
        titre = stringResource(Res.string.menu_sorts),
        ecranCourant = EcranCreation.SORTS,
        afficherSorts = true,
        onNaviguerVers = onNaviguerVers
    ) {
        when (val state = uiState) {
            SortsUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VoyageurColors.NomCaracteristique)
                }
            }
            SortsUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Erreur de chargement...", fontFamily = FontFamily.Serif)
                }
            }
            is SortsUiState.Success -> {
                SortsContent(
                    state = state,
                    onAcheterSort = viewModel::acheterSort,
                    onRembourserSort = viewModel::rembourserSort
                )
            }
        }
    }

    messageErreur?.let { msg ->
        VoyageurAlertDialog(
            onDismissRequest = viewModel::effacerErreur,
            title = { Text(stringResource(Res.string.sorts_achat_impossible_titre)) },
            text = { Text(stringResource(msg)) },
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
fun SortsContent(
    state: SortsUiState.Success,
    onAcheterSort: (Sort, Int) -> Unit,
    onRembourserSort: (Sort) -> Unit
) {
    val colonnesAffichees = remember(state.colonnes) {
        state.colonnes.filter { !it.isConnu || it.sorts.isNotEmpty() }
    }
    val etatsListes = remember { mutableMapOf<String, LazyListState>() }
    fun etatPour(cle: String) = etatsListes.getOrPut(cle) { LazyListState() }

    val aDesSorts = state.colonnes.any { it.isConnu && it.sorts.isNotEmpty() }
    
    val pagerState = rememberPagerState { colonnesAffichees.size }
    val scope = rememberCoroutineScope()
    var sortSelectionne by remember { mutableStateOf<Sort?>(null) }

    var avaitDesSorts by remember { mutableStateOf(aDesSorts) }
    LaunchedEffect(aDesSorts) {
        if (aDesSorts && !avaitDesSorts) {
            pagerState.scrollToPage(pagerState.currentPage + 1)
        } else if (!aDesSorts && avaitDesSorts) {
            pagerState.scrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
        avaitDesSorts = aDesSorts
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                modifier = Modifier.onDesktopScroll { delta ->
                    val nextIndex = if (delta > 0f) {
                        (pagerState.currentPage + 1).coerceAtMost(colonnesAffichees.size - 1)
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
                            color = if (colonnesAffichees[pagerState.currentPage].isConnu) Color.Black else VoyageurColors.NomCaracteristique
                        )
                    }
                }
            ) {
                colonnesAffichees.forEachIndexed { index, col ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = {
                            Text(
                                text = if (col.isConnu) stringResource(Res.string.sorts_connu_titre) else col.titre,
                                fontFamily = getLuminariFontFamily(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (col.isConnu) Color.Black else VoyageurColors.NomCaracteristique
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
                        modifier = Modifier.weight(1f).clipToBounds().padding(top = 16.dp),
                        verticalAlignment = Alignment.Top
                    ) { page ->
                        val col = colonnesAffichees[page]
                        val cle = if (col.isConnu) "connu" else (col.voie?.name ?: col.titre)
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = etatPour(cle),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = marge, end = marge + 12.dp)
                            ) {
                                if (col.isConnu) {
                                    val grouped = col.sorts.groupBy { it.voie }
                                    grouped.forEach { (voie, sortsDansVoie) ->
                                        item(key = "header_${voie.name}") {
                                            Surface(
                                                color = VoyageurColors.NomCaracteristique.copy(alpha = 0.05f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = voie.name.lowercase().replaceFirstChar { it.uppercase() },
                                                        fontFamily = getLuminariFontFamily(),
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    )
                                                    val points = state.pointsParVoie[voie] ?: 0
                                                    Text(
                                                        text = "($points)",
                                                        fontFamily = FontFamily.Serif,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    )
                                                }
                                            }
                                        }
                                        items(sortsDansVoie, key = { it.nom + it.voie.name }) { sort ->
                                            SpellRow(
                                                sort = sort,
                                                estAchete = true,
                                                niveauDraconic = state.niveauxDraconic[sort.voie] ?: -11,
                                                isConnuColumn = true,
                                                onClick = { sortSelectionne = sort }
                                            )
                                            HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.06f))
                                        }
                                    }
                                } else {
                                    items(col.sorts, key = { it.nom + it.voie.name }) { sort ->
                                        val estAchete = (sort.nom to sort.voie) in state.sortsAchetes
                                        val niveauDraconic = state.niveauxDraconic[sort.voie] ?: -11
                                        
                                        SpellRow(
                                            sort = sort,
                                            estAchete = estAchete,
                                            niveauDraconic = niveauDraconic,
                                            isConnuColumn = false,
                                            onClick = { sortSelectionne = sort }
                                        )
                                        HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.06f))
                                    }
                                }
                            }
                            BarreDefilement(
                                state = etatPour(cle),
                                modifier = Modifier.align(Alignment.TopEnd).fillMaxHeight()
                            )
                        }
                    }

                    Surface(
                        color = VoyageurColors.ParcheminBase.copy(alpha = 0.3f),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp + marge, vertical = 12.dp).padding(end = 12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = stringResource(Res.string.sorts_points_sorts, state.pointsSortsUtilises),
                                fontFamily = FontFamily.Serif,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = VoyageurColors.NomCaracteristique,
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = stringResource(Res.string.sorts_points_restants, state.pointsRestantsGlobal),
                                fontFamily = FontFamily.Serif,
                                fontSize = 14.sp,
                                color = if (state.pointsRestantsGlobal < 0) VoyageurColors.ValeurCaracteristique else Color.Black,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
    }

    sortSelectionne?.let { sort ->
        val niveau = state.niveauxDraconic[sort.voie] ?: -11
        val estConnu = (sort.nom to sort.voie) in state.sortsAchetes
        
        AchatSortDialog(
            sort = sort,
            niveauDraconic = niveau,
            estConnu = estConnu,
            onDismiss = { sortSelectionne = null },
            onAcheter = { onAcheterSort(sort, it); sortSelectionne = null },
            onRembourser = { onRembourserSort(sort); sortSelectionne = null }
        )
    }
}

@Composable
fun SpellRow(
    sort: Sort,
    estAchete: Boolean,
    niveauDraconic: Int,
    isConnuColumn: Boolean,
    onClick: () -> Unit
) {
    val accessible = sort.estAccessible(niveauDraconic)
    Text(
        text = sort.description,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 12.dp),
        fontFamily = FontFamily.Serif,
        fontSize = 16.sp,
        color = if (isConnuColumn || estAchete) VoyageurColors.NomCaracteristique else if (!accessible) VoyageurColors.ValeurCaracteristique else Color.Black
    )
}

@Composable
fun AchatSortDialog(
    sort: Sort,
    niveauDraconic: Int,
    estConnu: Boolean,
    onDismiss: () -> Unit,
    onAcheter: (Int) -> Unit,
    onRembourser: () -> Unit
) {
    val accessible = sort.estAccessible(niveauDraconic)
    val coutBase = sort.calculerCoutDeBase()
    val supplement = sort.calculerSupplement(niveauDraconic)
    val coutTotal = coutBase + supplement

    VoyageurAlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = sort.nomPur, 
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            ) 
        },
        text = {
            Column {
                if (estConnu) {
                    Text(stringResource(Res.string.sorts_deja_connu), fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(Modifier.height(8.dp))
                }

                Text(text = "Difficulté : ${sort.diffFull}", fontFamily = FontFamily.Serif)
                
                Spacer(Modifier.height(8.dp))

                if (!estConnu && !accessible) {
                    val voieNom = sort.voie.name.lowercase().replaceFirstChar { it.uppercase() }
                    Text(
                        text = stringResource(Res.string.sorts_inaccessible_niveau, voieNom),
                        color = Color(0xFF800000), // Maroon explicite
                        fontFamily = FontFamily.Serif
                    )
                } else {
                    Text(stringResource(Res.string.sorts_cout, coutBase), fontFamily = FontFamily.Serif)
                    if (supplement > 0) {
                        Text(stringResource(Res.string.sorts_supplement, supplement), fontFamily = FontFamily.Serif)
                    }
                    
                    val finalTotal = if (estConnu) coutBase + supplement else coutTotal
                    if (finalTotal != coutBase) {
                        Text(
                            text = stringResource(Res.string.sorts_total, finalTotal),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (estConnu) {
                VoyageurTextButton(onClick = onRembourser) { Text(stringResource(Res.string.sorts_rembourser)) }
            } else if (accessible) {
                VoyageurTextButton(onClick = { onAcheter(coutTotal) }) { Text(stringResource(Res.string.sorts_acheter)) }
            } else {
                VoyageurTextButton(onClick = onDismiss) { Text(stringResource(Res.string.valider)) }
            }
        },
        dismissButton = {
            if (estConnu || accessible) {
                VoyageurTextButton(onClick = onDismiss) { Text(stringResource(Res.string.annuler)) }
            }
        }
    )
}
