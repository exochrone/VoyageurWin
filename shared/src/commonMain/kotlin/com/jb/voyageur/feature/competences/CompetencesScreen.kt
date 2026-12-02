package com.jb.voyageur.feature.competences

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import com.jb.voyageur.core.ui.util.onDesktopScroll
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jb.voyageur.core.domain.model.*
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.util.onDesktopScroll
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun CompetencesScreen(
    voyageurId: Long,
    onNaviguerVers: (EcranCreation) -> Unit,
    viewModel: CompetencesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aideActive by viewModel.aideActive.collectAsStateWithLifecycle()
    val isXPBlocked by viewModel.isXPBlocked.collectAsStateWithLifecycle()
    val archetypeCompletAlerte by viewModel.archetypeCompletAlerte.collectAsStateWithLifecycle()
    val messageDraconicBloque by viewModel.messageDraconicBloque.collectAsStateWithLifecycle()
    val widthSizeClass = LocalWindowWidthSizeClass.current
    var highlightedSkills by remember { mutableStateOf(setOf<String>()) }
    
    var showAddCustomDialog by remember { mutableStateOf<Pair<FamilleCompetence, Int>?>(null) }
    var showManageCustomDialog by remember { mutableStateOf<CompetenceUiItem.Individuelle?>(null) }

    MainContentScaffold(
        titre = stringResource(Res.string.menu_competences),
        ecranCourant = EcranCreation.COMPETENCES,
        afficherSorts = (uiState as? CompetencesUiState.Success)?.aDesSortsAccessibles ?: false,
        onNaviguerVers = onNaviguerVers
    ) {
        when (val state = uiState) {
            CompetencesUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VoyageurColors.NomCaracteristique)
                }
            }
            CompetencesUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Erreur de chargement...", fontFamily = FontFamily.Serif)
                }
            }
            is CompetencesUiState.Success -> {
                CompetencesContent(
                    uiState = state,
                    isXPBlocked = isXPBlocked,
                    highlightedSkills = highlightedSkills,
                    aideActive = aideActive,
                    viewModel = viewModel,
                    onNaviguerVers = onNaviguerVers,
                    onAideRequise = viewModel::onDemanderAide,
                    onFermerAide = viewModel::onFermerAide,
                    onCompetenceChange = viewModel::onCompetenceChange,
                    onTroncChange = viewModel::onTroncChange,
                    onDraconicChange = viewModel::onDraconicChange,
                    onDragEnd = {
                        viewModel.resetXPBlocked()
                        highlightedSkills = emptySet()
                    },
                    onAtBorneChange = { item, isAtBorne ->
                        if (isAtBorne) {
                            when {
                                item.competence.nom in CatalogueCompetences.SURVIES_SPECIFIQUES && 
                                    item.niveauActuel < 0 && 
                                    item.niveauActuel == item.borneSup -> {
                                    highlightedSkills = setOf("Survie en extérieur")
                                }
                                item.competence.nom == "Survie en extérieur" && 
                                    item.niveauActuel == item.borneInf &&
                                    item.borneInf > -8 -> { 
                                    val specificItems = state.colonnes
                                        .flatMap { it.items }
                                        .filterIsInstance<CompetenceUiItem.Individuelle>()
                                        .filter { it.competence.nom in CatalogueCompetences.SURVIES_SPECIFIQUES }
                                    
                                    val maxLevel = specificItems.maxOfOrNull { it.niveauActuel } ?: -8
                                    
                                    val blockers = specificItems
                                        .filter { it.niveauActuel == maxLevel }
                                        .map { it.competence.nom }
                                        
                                    highlightedSkills = blockers.toSet()
                                }
                                item.appartientAuTronc != null && item.niveauActuel == 0 && item.borneInf == 0 -> {
                                    val troncItems = state.colonnes
                                        .flatMap { it.items }
                                        .filterIsInstance<CompetenceUiItem.Individuelle>()
                                        .filter { it.appartientAuTronc == item.appartientAuTronc }
                                    
                                    val maxLevel = troncItems.maxOfOrNull { it.niveauActuel } ?: 0
                                    val blockers = troncItems
                                        .filter { it.niveauActuel == maxLevel && it.competence.nom != item.competence.nom }
                                        .map { it.competence.nom }
                                    
                                    highlightedSkills = blockers.toSet()
                                }
                            }
                        } else {
                            highlightedSkills = emptySet()
                        }
                    },
                    onAddCustom = { famille, index -> 
                        if (state.archetypeEstComplet) {
                            viewModel.onTaperPlaceholder()
                        } else {
                            showAddCustomDialog = famille to index 
                        }
                    },
                    onManageCustom = { item -> showManageCustomDialog = item }
                )
                
                if (widthSizeClass == WindowWidthSizeClass.Compact) {
                    aideActive?.let { nom ->
                        val aide = viewModel.aideCompetenceProvider.pour(nom)
                        val niveauArchetype = state.niveauxArchetype[nom]
                        val item = state.colonnes.flatMap { it.items }
                            .filterIsInstance<CompetenceUiItem.Individuelle>()
                            .find { (it.customKey ?: it.competence.nom) == nom }
                            
                        val mentions = mutableListOf<String>()
                        if (item != null && niveauArchetype != null && item.niveauActuel == niveauArchetype) {
                            mentions.add("* Niveau d'archétype atteint")
                        }
                        if (item?.estVerrouilleParSorts == true && item?.competence?.famille == FamilleCompetence.DRACONIC) {
                            mentions.add(stringResource(Res.string.sorts_voie_verrouillee))
                        }

                        AideBottomSheet(
                            titre = aide.titre,
                            description = aide.description,
                            mentions = mentions,
                            onDismiss = viewModel::onFermerAide
                        )
                    }
                }
            }
        }
    }

    if (archetypeCompletAlerte) {
        VoyageurAlertDialog(
            onDismissRequest = viewModel::effacerAlerteArchetype,
            title = { Text(stringResource(Res.string.competences_creer_impossible_titre)) },
            text = { Text(stringResource(Res.string.competences_creer_impossible_msg)) },
            confirmButton = {
                VoyageurTextButton(onClick = viewModel::effacerAlerteArchetype) {
                    Text(stringResource(Res.string.valider))
                }
            }
        )
    }

    showAddCustomDialog?.let { (famille, index) ->
        val focusRequester = remember { FocusRequester() }
        var nameValue by remember { mutableStateOf(TextFieldValue("")) }
        val valider = {
            if (nameValue.text.isNotBlank()) {
                viewModel.ajouterCompetenceCustom(famille, index, nameValue.text)
                showAddCustomDialog = null
            }
        }
        VoyageurAlertDialog(
            onDismissRequest = { showAddCustomDialog = null },
            title = { Text(stringResource(Res.string.competences_custom_nouvelle)) },
            text = {
                OutlinedTextField(
                    value = nameValue,
                    onValueChange = { nameValue = it },
                    label = { Text(stringResource(Res.string.competences_custom_nom)) },
                    singleLine = true,
                    colors = voyageurTextFieldColors(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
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
                        }
                )
            },
            confirmButton = {
                VoyageurTextButton(
                    onClick = valider,
                    enabled = nameValue.text.isNotBlank()
                ) { Text(stringResource(Res.string.valider)) }
            },
            dismissButton = {
                VoyageurTextButton(onClick = { showAddCustomDialog = null }) { Text(stringResource(Res.string.annuler)) }
            }
        )
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    showManageCustomDialog?.let { item ->
        val focusRequester = remember { FocusRequester() }
        var nameValue by remember { 
            val text = item.competence.nom
            mutableStateOf(TextFieldValue(text = text, selection = TextRange(0, text.length))) 
        }
        val valider = {
            if (nameValue.text.isNotBlank() && nameValue.text != item.competence.nom) {
                item.customKey?.let { viewModel.renommerCompetenceCustom(it, nameValue.text) }
                showManageCustomDialog = null
            }
        }
        VoyageurAlertDialog(
            onDismissRequest = { showManageCustomDialog = null },
            title = { Text(stringResource(Res.string.competences_custom_gerer)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameValue,
                        onValueChange = { nameValue = it },
                        label = { Text(stringResource(Res.string.competences_custom_renommer)) },
                        singleLine = true,
                        colors = voyageurTextFieldColors(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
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
                            }
                    )
                }
            },
            confirmButton = {
                Row {
                    VoyageurTextButton(
                        onClick = {
                            item.customKey?.let { viewModel.supprimerCompetenceCustom(it) }
                            showManageCustomDialog = null
                        }, 
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF800000))
                    ) { 
                        Text(
                            text = stringResource(Res.string.competences_custom_supprimer),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    VoyageurTextButton(
                        onClick = valider,
                        enabled = nameValue.text.isNotBlank()
                    ) { Text(stringResource(Res.string.valider)) }
                }
            },
            dismissButton = {
                VoyageurTextButton(onClick = { showManageCustomDialog = null }) { Text(stringResource(Res.string.annuler)) }
            }
        )
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    messageDraconicBloque?.let { msg ->
        VoyageurAlertDialog(
            onDismissRequest = viewModel::effacerMessageDraconic,
            title = { Text(stringResource(Res.string.competences_modif_impossible_titre)) },
            text = { Text(msg) },
            confirmButton = {
                VoyageurTextButton(onClick = viewModel::effacerMessageDraconic) {
                    Text(stringResource(Res.string.valider))
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CompetencesContent(
    uiState: CompetencesUiState.Success,
    isXPBlocked: Boolean,
    highlightedSkills: Set<String>,
    aideActive: String?,
    viewModel: CompetencesViewModel,
    onNaviguerVers: (EcranCreation) -> Unit,
    onAideRequise: (String) -> Unit,
    onFermerAide: () -> Unit,
    onCompetenceChange: (String, Int, Int) -> Unit,
    onTroncChange: (String, String, Int) -> Unit,
    onDraconicChange: (VoieDraconic, Int) -> Unit,
    onDragEnd: () -> Unit,
    onAtBorneChange: (CompetenceUiItem.Individuelle, Boolean) -> Unit,
    onAddCustom: (FamilleCompetence, Int) -> Unit,
    onManageCustom: (CompetenceUiItem.Individuelle) -> Unit
) {
    val etatsListes = remember { mutableMapOf<String, LazyListState>() }
    fun etatPour(cle: String) = etatsListes.getOrPut(cle) { LazyListState() }
    val pagerState = rememberPagerState { uiState.colonnes.size }
    val scope = rememberCoroutineScope()
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                modifier = Modifier.onDesktopScroll { delta ->
                    val nextIndex = if (delta > 0f) {
                        (pagerState.currentPage + 1).coerceAtMost(uiState.colonnes.size - 1)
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
                uiState.colonnes.forEachIndexed { index, colonne ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = {
                            Text(
                                text = stringResource(getTitreColonneRes(colonne.famille)),
                                fontFamily = getLuminariFontFamily(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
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
                        modifier = Modifier
                            .weight(1f)
                            .clipToBounds()
                            .padding(top = 0.dp),
                        verticalAlignment = Alignment.Top
                    ) { page ->
                        val colonne = uiState.colonnes[page]
                        val etatAide = rememberScrollState()
                        val scope = rememberCoroutineScope()
                        val pasMolette = with(LocalDensity.current) { 48.dp.toPx() }

                        LaunchedEffect(aideActive) {
                            etatAide.scrollTo(0)
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                LazyColumn(
                                    state = etatPour(colonne.famille.name),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(start = marge, end = marge + 12.dp, top = 12.dp, bottom = 8.dp)
                                ) {
                                    items(colonne.items, key = { 
                                        when(it) {
                                            is CompetenceUiItem.Individuelle -> it.customKey ?: it.competence.nom
                                            is CompetenceUiItem.Placeholder -> "placeholder_${it.famille.name}_${it.index}"
                                        }
                                    }) { item ->
                                        when(item) {
                                            is CompetenceUiItem.Individuelle -> {
                                                CompetenceRow(
                                                    nom = item.competence.nom,
                                                    niveauActuel = item.niveauActuel,
                                                    niveauBase = item.competence.niveauBase,
                                                    coutCumule = item.coutCumule,
                                                    borneInf = item.borneInf,
                                                    borneSup = item.borneSup,
                                                    onNiveauChange = { nouveau ->
                                                        when {
                                                            item.appartientAuTronc != null ->
                                                                onTroncChange(item.appartientAuTronc, item.competence.nom, nouveau)
                                                            item.competence.famille == FamilleCompetence.DRACONIC -> {
                                                                val voie = VoieDraconic.entries.firstOrNull {
                                                                    it.name.lowercase().replaceFirstChar { c -> c.uppercase() } == item.competence.nom
                                                                }
                                                                if (voie != null) onDraconicChange(voie, nouveau)
                                                            }
                                                            else ->
                                                                onCompetenceChange(item.customKey ?: item.competence.nom, item.competence.niveauBase, nouveau)
                                                        }
                                                    },
                                                    onAideRequise = { onAideRequise(item.competence.nom) },
                                                    onFermerAide = onFermerAide,
                                                    onDragEnd = onDragEnd,
                                                    onAtBorneChange = { isAtBorne -> onAtBorneChange(item, isAtBorne) },
                                                    isForceRed = item.competence.nom in highlightedSkills,
                                                    isVerrouille = item.estVerrouilleParSorts,
                                                    isCustom = item.isCustom,
                                                    onCustomNameClick = { onManageCustom(item) },
                                                    onVerrouilleClick = {
                                                        val voie = VoieDraconic.entries.firstOrNull {
                                                            it.name.lowercase().replaceFirstChar { c -> c.uppercase() } == item.competence.nom
                                                        }
                                                        if (voie != null) onDraconicChange(voie, item.niveauActuel)
                                                    },
                                                    niveauArchetypeAtteint = uiState.niveauxArchetype[item.customKey ?: item.competence.nom]?.let { it == item.niveauActuel } == true,
                                                    modifier = Modifier.padding(vertical = 2.dp)
                                                )
                                            }
                                            is CompetenceUiItem.Placeholder -> {
                                                PlaceholderRow(
                                                    onClick = { onAddCustom(item.famille, item.index) },
                                                    modifier = Modifier.padding(vertical = 2.dp)
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = VoyageurColors.NomCaracteristique.copy(alpha = 0.06f))
                                    }
                                }

                                // Zone d'aide fixe en bas de l'onglet
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(125.dp)
                                        .onDesktopScroll { delta ->
                                            val distance = delta * pasMolette
                                            scope.launch {
                                                val aidePeutDefiler = (distance > 0 && etatAide.value < etatAide.maxValue) || (distance < 0 && etatAide.value > 0)
                                                if (aidePeutDefiler) etatAide.scrollBy(distance)
                                                else etatPour(colonne.famille.name).scrollBy(distance)
                                            }
                                        }
                                        .verticalScroll(etatAide, enabled = false)
                                        .padding(start = marge, end = marge + 12.dp)
                                ) {
                                    if (aideActive != null) {
                                        val estDansCetteColonne = colonne.items.any {
                                            when(it) {
                                                is CompetenceUiItem.Individuelle -> (it.customKey ?: it.competence.nom) == aideActive
                                                else -> false
                                            }
                                        }
                                        if (estDansCetteColonne) {
                                            val aide = viewModel.aideCompetenceProvider.pour(aideActive)
                                            val item = uiState.colonnes.flatMap { it.items }
                                                .filterIsInstance<CompetenceUiItem.Individuelle>()
                                                .find { (it.customKey ?: it.competence.nom) == aideActive }
                                            val niveauArchetype = uiState.niveauxArchetype[aideActive]
                                                
                                            val mentions = mutableListOf<String>()
                                            if (item != null && niveauArchetype != null && item.niveauActuel == niveauArchetype) {
                                                mentions.add("* Niveau d'archétype atteint")
                                            }
                                            if (item?.estVerrouilleParSorts == true && item?.competence?.famille == FamilleCompetence.DRACONIC) {
                                                mentions.add(stringResource(Res.string.sorts_voie_verrouillee))
                                            }

                                            InfoAideContent(titre = aide.titre, description = aide.description, mentions = mentions)
                                        }
                                    }
                                }
                            }
                            BarreDefilement(
                                state = etatPour(colonne.famille.name),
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp + marge, vertical = 12.dp)
                                .padding(end = 12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            if (uiState.hautRevant) {
                                Text(
                                    text = stringResource(Res.string.sorts_points_sorts, uiState.pointsSortsUtilises),
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VoyageurColors.NomCaracteristique,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            val fullText = stringResource(Res.string.xp_restants, uiState.pointsRestants)
                            val valueStr = uiState.pointsRestants.toString()
                            val startIndex = fullText.indexOf(valueStr)
                            
                            val annotatedText = buildAnnotatedString {
                                append(fullText)
                                if (startIndex != -1) {
                                    addStyle(
                                        style = SpanStyle(
                                            color = if (isXPBlocked)
                                                Color(0xFFFF0000)
                                            else if (uiState.pointsRestants < 0)
                                                VoyageurColors.ValeurCaracteristique
                                            else
                                                Color.Black,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        start = startIndex,
                                        end = startIndex + valueStr.length
                                    )
                                }
                            }

                            Text(
                                text = annotatedText,
                                fontFamily = FontFamily.Serif,
                                fontSize = 16.sp,
                                color = VoyageurColors.NomCaracteristique,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun PlaceholderRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.weight(0.10f))
        Text(
            text = ".........................",
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            color = VoyageurColors.NomCaracteristique.copy(alpha = 0.5f),
            modifier = Modifier.weight(0.50f)
        )
        Spacer(Modifier.weight(0.15f))
        Spacer(Modifier.weight(0.15f))
        Spacer(Modifier.weight(0.10f))
    }
}

private fun getTitreColonneRes(famille: FamilleCompetence): StringResource = when(famille) {
    FamilleCompetence.GENERALE -> Res.string.col_generales
    FamilleCompetence.PARTICULIERE -> Res.string.col_particulieres
    FamilleCompetence.COMBAT_MELEE -> Res.string.col_combat
    FamilleCompetence.TIR_LANCER -> Res.string.col_tir
    FamilleCompetence.SPECIALISEE -> Res.string.col_specialisees
    FamilleCompetence.CONNAISSANCE -> Res.string.col_connaissances
    FamilleCompetence.DRACONIC -> Res.string.col_draconic
}
