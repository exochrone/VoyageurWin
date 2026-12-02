package com.jb.voyageur.feature.caracteristiques

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jb.voyageur.core.domain.model.Fatigue
import com.jb.voyageur.core.domain.model.HeureNaissance
import com.jb.voyageur.core.domain.model.Lateralite
import com.jb.voyageur.core.domain.usecase.ChampCaracteristique
import com.jb.voyageur.core.domain.usecase.ChampDescription
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.helper.AideCaracteristiqueProvider
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.onDesktopHover
import com.jb.voyageur.feature.caracteristiques.composable.SectionDescription
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

@Composable
fun CaracteristiquesScreen(
    voyageurId: Long,
    onNaviguerVers: (EcranCreation) -> Unit,
    viewModel: CaracteristiquesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aideActive by viewModel.aideActive.collectAsStateWithLifecycle()
    val confirmationHautRevant by viewModel.confirmationHautRevant.collectAsStateWithLifecycle()
    val widthSizeClass = LocalWindowWidthSizeClass.current

    confirmationHautRevant?.let { conf ->
        val displayedName = when (val na = conf.nomAffichage) {
            is NomAffichage.Texte -> na.nom
            is NomAffichage.Ressource -> stringResource(na.res)
        }
        VoyageurAlertDialog(
            onDismissRequest = viewModel::annulerChangementHautRevant,
            title = { Text(stringResource(Res.string.vrai_revant_confirmation_titre)) },
            text = { Text(stringResource(Res.string.vrai_revant_confirmation_message, displayedName)) },
            confirmButton = {
                VoyageurTextButton(onClick = viewModel::confirmerChangementHautRevant) {
                    Text(stringResource(Res.string.oui))
                }
            },
            dismissButton = {
                VoyageurTextButton(onClick = viewModel::annulerChangementHautRevant) {
                    Text(stringResource(Res.string.non))
                }
            }
        )
    }

    MainContentScaffold(
        titre = stringResource(Res.string.menu_caracteristiques),
        ecranCourant = EcranCreation.CARACTERISTIQUES,
        afficherSorts = (uiState as? CaracteristiquesUiState.Success)?.aDesSortsAccessibles ?: false,
        onNaviguerVers = onNaviguerVers
    ) {
        when (val state = uiState) {
            CaracteristiquesUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VoyageurColors.NomCaracteristique)
                }
            }
            CaracteristiquesUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Erreur de chargement...", fontFamily = FontFamily.Serif)
                }
            }
            is CaracteristiquesUiState.Success -> {
                CaracteristiquesContent(
                    uiState = state,
                    aideActive = aideActive,
                    windowWidthSizeClass = widthSizeClass,
                    onNaviguerVers = onNaviguerVers,
                    provider = viewModel.aideCaracteristiqueProvider,
                    onCaracteristiqueChange = viewModel::onCaracteristiqueChange,
                    onBeauteChange = viewModel::onBeauteChange,
                    onDescriptionChange = viewModel::onDescriptionChange,
                    onPoidsSaisi = viewModel::onPoidsSaisi,
                    onTailleCmSaisie = viewModel::onTailleCmSaisie,
                    onHeureNaissanceChange = viewModel::onHeureNaissanceChange,
                    onLateraliteChange = viewModel::onLateraliteChange,
                    onDemanderAide = viewModel::onDemanderAide,
                    onFermerAide = viewModel::onFermerAide
                )
            }
        }
    }
}

@Composable
fun CaracteristiquesContent(
    uiState: CaracteristiquesUiState.Success,
    aideActive: ChampAffichage?,
    windowWidthSizeClass: WindowWidthSizeClass,
    onNaviguerVers: (EcranCreation) -> Unit,
    modifier: Modifier = Modifier,
    provider: AideCaracteristiqueProvider,
    onCaracteristiqueChange: (ChampCaracteristique, Int) -> Unit,
    onBeauteChange: (Int) -> Unit,
    onDescriptionChange: (ChampDescription, String) -> Unit,
    onPoidsSaisi: (Int) -> Unit,
    onTailleCmSaisie: (Int) -> Unit,
    onHeureNaissanceChange: (HeureNaissance) -> Unit,
    onLateraliteChange: (Lateralite) -> Unit,
    onDemanderAide: (ChampAffichage) -> Unit,
    onFermerAide: () -> Unit
) {
    AvecMargeContenu(
        modifier = modifier.fillMaxSize()
    ) { marge ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            CaracteristiquesListe(
                uiState = uiState,
                aideActive = aideActive,
                provider = provider,
                windowWidthSizeClass = windowWidthSizeClass,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = marge),
                onCaracteristiqueChange = onCaracteristiqueChange,
                onBeauteChange = onBeauteChange,
                onDescriptionChange = onDescriptionChange,
                onPoidsSaisi = onPoidsSaisi,
                onTailleCmSaisie = onTailleCmSaisie,
                onHeureNaissanceChange = onHeureNaissanceChange,
                onLateraliteChange = onLateraliteChange,
                onDemanderAide = onDemanderAide,
                onFermerAide = onFermerAide
            )

            if (windowWidthSizeClass == WindowWidthSizeClass.Compact) {
                aideActive?.let { champ ->
                    AideBottomSheet(
                        champAide = champ,
                        provider = provider,
                        onDismiss = onFermerAide
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CaracteristiquesListe(
    uiState: CaracteristiquesUiState.Success,
    aideActive: ChampAffichage?,
    provider: AideCaracteristiqueProvider,
    windowWidthSizeClass: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onCaracteristiqueChange: (ChampCaracteristique, Int) -> Unit,
    onBeauteChange: (Int) -> Unit,
    onDescriptionChange: (ChampDescription, String) -> Unit,
    onPoidsSaisi: (Int) -> Unit,
    onTailleCmSaisie: (Int) -> Unit,
    onHeureNaissanceChange: (HeureNaissance) -> Unit,
    onLateraliteChange: (Lateralite) -> Unit,
    onDemanderAide: (ChampAffichage) -> Unit,
    onFermerAide: () -> Unit
) {
    var highlightedChamps by remember { mutableStateOf(setOf<ChampAffichage>()) }
    var highlightPointsRestants by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding
    ) {
        item {
            SectionDescription(
                uiState = uiState,
                onDescriptionChange = onDescriptionChange,
                onPoidsSaisi = onPoidsSaisi,
                onTailleCmSaisie = onTailleCmSaisie,
                onBeauteChange = onBeauteChange,
                onHeureNaissanceChange = onHeureNaissanceChange,
                onDemanderAide = onDemanderAide,
                onFermerAide = onFermerAide,
                visible = true
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Colonne 1
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val col1 = listOf(
                        ChampAffichage.Principale.TAILLE,
                        ChampAffichage.Principale.APPARENCE,
                        ChampAffichage.Principale.CONSTITUTION,
                        ChampAffichage.Principale.FORCE,
                        ChampAffichage.Principale.AGILITE,
                        ChampAffichage.Principale.DEXTERITE,
                        ChampAffichage.Principale.VUE,
                        ChampAffichage.Principale.OUIE,
                        ChampAffichage.Principale.ODO_GOUT
                    )
                    col1.forEach { champ ->
                        CaracteristiqueItem(
                            champ = champ,
                            uiState = uiState,
                            labelPaddingStart = 6.dp, 
                            valuePaddingEnd = 8.dp,
                            isForceRed = champ in highlightedChamps,
                            onAtBorneChange = { direction ->
                                if (direction == 1) { // Blocage en montant
                                    if (champ == ChampAffichage.Principale.FORCE && 
                                        uiState.caracteristiques.force == uiState.forceMax &&
                                        uiState.forceMax < 15) {
                                        highlightedChamps = setOf(ChampAffichage.Principale.TAILLE)
                                    } else if (uiState.pointsRestants == 0 && champ is ChampAffichage.Principale) {
                                        highlightPointsRestants = true
                                    }
                                } else if (direction == -1) { // Blocage en descendant
                                    if (champ == ChampAffichage.Principale.TAILLE && 
                                        uiState.caracteristiques.taille == uiState.caracteristiques.force - 4 &&
                                        uiState.caracteristiques.taille > 6) {
                                        highlightedChamps = setOf(ChampAffichage.Principale.FORCE)
                                    }
                                } else {
                                    highlightedChamps = emptySet()
                                    highlightPointsRestants = false
                                }
                            },
                            onCaracteristiqueChange = onCaracteristiqueChange,
                            onDemanderAide = onDemanderAide,
                            onFermerAide = onFermerAide
                        )
                    }
                }

                // Colonne 2
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val col2 = listOf(
                        ChampAffichage.Principale.VOLONTE,
                        ChampAffichage.Principale.INTELLECT,
                        ChampAffichage.Principale.EMPATHIE,
                        ChampAffichage.Principale.REVE,
                        ChampAffichage.Principale.CHANCE,
                        ChampAffichage.Derivee.MELEE,
                        ChampAffichage.Derivee.TIR,
                        ChampAffichage.Derivee.LANCER,
                        ChampAffichage.Derivee.DEROBEE
                    )
                    col2.forEach { champ ->
                        CaracteristiqueItem(
                            champ = champ,
                            uiState = uiState,
                            valuePaddingEnd = 20.dp,
                            isForceRed = champ in highlightedChamps,
                            onAtBorneChange = { direction ->
                                if (direction == 1) { // Blocage en montant
                                    if (champ == ChampAffichage.Principale.FORCE && 
                                        uiState.caracteristiques.force == uiState.forceMax &&
                                        uiState.forceMax < 15) {
                                        highlightedChamps = setOf(ChampAffichage.Principale.TAILLE)
                                    } else if (uiState.pointsRestants == 0 && champ is ChampAffichage.Principale) {
                                        highlightPointsRestants = true
                                    }
                                } else if (direction == -1) { // Blocage en descendant
                                    if (champ == ChampAffichage.Principale.TAILLE && 
                                        uiState.caracteristiques.taille == uiState.caracteristiques.force - 4 &&
                                        uiState.caracteristiques.taille > 6) {
                                        highlightedChamps = setOf(ChampAffichage.Principale.FORCE)
                                    }
                                } else {
                                    highlightedChamps = emptySet()
                                    highlightPointsRestants = false
                                }
                            },
                            onCaracteristiqueChange = onCaracteristiqueChange,
                            onDemanderAide = onDemanderAide,
                            onFermerAide = onFermerAide
                        )
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp, end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                val fullText = stringResource(Res.string.points_restants, uiState.pointsRestants)
                val valueStr = uiState.pointsRestants.toString()
                val startIndex = fullText.indexOf(valueStr)
                
                val annotatedString = buildAnnotatedString {
                    append(fullText)
                    if (startIndex != -1) {
                        addStyle(
                            style = SpanStyle(
                                color = if (highlightPointsRestants) Color.Red
                                        else if (uiState.pointsRestants < 0) VoyageurColors.ValeurCaracteristique 
                                        else Color.Black,
                                fontWeight = FontWeight.Bold
                            ),
                            start = startIndex,
                            end = startIndex + valueStr.length
                        )
                    }
                }

                Text(
                    text = annotatedString,
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    color = VoyageurColors.NomCaracteristique,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        item {
            val columns = if (windowWidthSizeClass == WindowWidthSizeClass.Compact) 2 else 3
            val seuils = listOf(
                ChampAffichage.Seuil.VIE to uiState.vie.toString(),
                ChampAffichage.Seuil.ENDURANCE to uiState.endurance.toString(),
                ChampAffichage.Seuil.SC to uiState.sc.toString(),
                ChampAffichage.Seuil.SUST to uiState.sust.toString(),
                ChampAffichage.Seuil.BONUS_DOM to (if (uiState.bonusDom > 0) "+${uiState.bonusDom}" else uiState.bonusDom.toString()),
                ChampAffichage.Seuil.ENCOMBREMENT to uiState.encombrement.toString()
            )
            
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                seuils.chunked(columns).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth()) {
                        rowItems.forEach { (champ, valeur) ->
                            Box(Modifier.weight(1f)) { 
                                ThresholdItem(champ, valeur, onDemanderAide, onFermerAide) 
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                FatigueItem(uiState.fatigue, onDemanderAide, onFermerAide)
            }
        }

        item {
            if (aideActive != null) {
                val aide = provider.pour(aideActive)
                InfoAideContent(titre = aide.titre, description = aide.description)
            } else {
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun CaracteristiqueItem(
    champ: ChampAffichage,
    uiState: CaracteristiquesUiState.Success,
    labelPaddingStart: androidx.compose.ui.unit.Dp = 0.dp,
    valuePaddingEnd: androidx.compose.ui.unit.Dp = 0.dp,
    isForceRed: Boolean = false,
    onAtBorneChange: (Int) -> Unit = {},
    onCaracteristiqueChange: (ChampCaracteristique, Int) -> Unit,
    onDemanderAide: (ChampAffichage) -> Unit,
    onFermerAide: () -> Unit
) {
    val valeur = when (champ) {
        is ChampAffichage.Principale -> when (champ) {
            ChampAffichage.Principale.TAILLE -> uiState.caracteristiques.taille
            ChampAffichage.Principale.APPARENCE -> uiState.caracteristiques.apparence
            ChampAffichage.Principale.CONSTITUTION -> uiState.caracteristiques.constitution
            ChampAffichage.Principale.FORCE -> uiState.caracteristiques.force
            ChampAffichage.Principale.AGILITE -> uiState.caracteristiques.agilite
            ChampAffichage.Principale.DEXTERITE -> uiState.caracteristiques.dexterite
            ChampAffichage.Principale.VUE -> uiState.caracteristiques.vue
            ChampAffichage.Principale.OUIE -> uiState.caracteristiques.ouie
            ChampAffichage.Principale.ODO_GOUT -> uiState.caracteristiques.odoGout
            ChampAffichage.Principale.VOLONTE -> uiState.caracteristiques.volonte
            ChampAffichage.Principale.INTELLECT -> uiState.caracteristiques.intellect
            ChampAffichage.Principale.EMPATHIE -> uiState.caracteristiques.empathie
            ChampAffichage.Principale.REVE -> uiState.caracteristiques.reve
            ChampAffichage.Principale.CHANCE -> uiState.caracteristiques.chance
        }
        is ChampAffichage.Derivee -> when (champ) {
            ChampAffichage.Derivee.MELEE -> uiState.melee
            ChampAffichage.Derivee.TIR -> uiState.tir
            ChampAffichage.Derivee.LANCER -> uiState.lancer
            ChampAffichage.Derivee.DEROBEE -> uiState.derobee
        }
        else -> 0
    }

    val labelRes = when (champ) {
        is ChampAffichage.Principale -> when(champ) {
            ChampAffichage.Principale.TAILLE -> Res.string.carac_taille
            ChampAffichage.Principale.APPARENCE -> Res.string.carac_apparence
            ChampAffichage.Principale.CONSTITUTION -> Res.string.carac_constitution
            ChampAffichage.Principale.FORCE -> Res.string.carac_force
            ChampAffichage.Principale.AGILITE -> Res.string.carac_agilite
            ChampAffichage.Principale.DEXTERITE -> Res.string.carac_dexterite
            ChampAffichage.Principale.VUE -> Res.string.carac_vue
            ChampAffichage.Principale.OUIE -> Res.string.carac_ouie
            ChampAffichage.Principale.ODO_GOUT -> Res.string.carac_odogout
            ChampAffichage.Principale.VOLONTE -> Res.string.carac_volonte
            ChampAffichage.Principale.INTELLECT -> Res.string.carac_intellect
            ChampAffichage.Principale.EMPATHIE -> Res.string.carac_empathie
            ChampAffichage.Principale.REVE -> Res.string.carac_reve
            ChampAffichage.Principale.CHANCE -> Res.string.carac_chance
        }
        is ChampAffichage.Derivee -> when(champ) {
            ChampAffichage.Derivee.MELEE -> Res.string.derivee_melee
            ChampAffichage.Derivee.TIR -> Res.string.derivee_tir
            ChampAffichage.Derivee.LANCER -> Res.string.derivee_lancer
            ChampAffichage.Derivee.DEROBEE -> Res.string.derivee_derobee
        }
        else -> Res.string.app_name
    }

    val max = if (champ is ChampAffichage.Principale) {
        val baseMax = if (champ == ChampAffichage.Principale.FORCE) uiState.forceMax else 15
        minOf(baseMax, valeur + uiState.pointsRestants)
    } else {
        valeur
    }
    val min = when (champ) {
        ChampAffichage.Principale.TAILLE -> maxOf(6, uiState.caracteristiques.force - 4)
        is ChampAffichage.Derivee -> valeur
        else -> 6
    }

    CaracteristiqueRow(
        nom = stringResource(labelRes),
        valeur = valeur,
        min = min,
        max = max,
        labelPaddingStart = labelPaddingStart,
        valuePaddingEnd = valuePaddingEnd,
        isForceRed = isForceRed,
        onValeurChange = { if (champ is ChampAffichage.Principale) onCaracteristiqueChange(champ.domain, it) },
        onAtBorneChange = onAtBorneChange,
        onAideRequise = { onDemanderAide(champ) },
        onFermerAide = onFermerAide
    )
}

@Composable
private fun ThresholdItem(
    champ: ChampAffichage.Seuil,
    valeur: Any,
    onDemanderAide: (ChampAffichage) -> Unit,
    onFermerAide: () -> Unit
) {
    val labelRes = when(champ) {
        ChampAffichage.Seuil.VIE -> Res.string.seuil_vie
        ChampAffichage.Seuil.ENDURANCE -> Res.string.seuil_endurance
        ChampAffichage.Seuil.SC -> Res.string.seuil_sc
        ChampAffichage.Seuil.SUST -> Res.string.seuil_sust
        ChampAffichage.Seuil.BONUS_DOM -> Res.string.seuil_bonus_dom
        ChampAffichage.Seuil.ENCOMBREMENT -> Res.string.seuil_encombrement
        ChampAffichage.Seuil.FATIGUE -> Res.string.seuil_fatigue
    }

    Row(
        Modifier
            .fillMaxWidth()
            .onDesktopHover(
                onEnter = { onDemanderAide(champ) },
                onExit = { onFermerAide() }
            )
            .clickable { onDemanderAide(champ) }
            .padding(vertical = 4.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(labelRes),
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            color = VoyageurColors.NomCaracteristique,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valeur.toString(),
            fontFamily = FontFamily.Serif,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = VoyageurColors.ValeurCaracteristique,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 40.dp)
        )
    }
}

@Composable
private fun FatigueItem(
    fatigue: Fatigue,
    onDemanderAide: (ChampAffichage) -> Unit,
    onFermerAide: () -> Unit
) {
    val annotatedString = buildAnnotatedString {
        withStyle(style = SpanStyle(color = VoyageurColors.NomCaracteristique)) {
            append(stringResource(Res.string.seuil_fatigue))
            append("    ")
        }
        withStyle(style = SpanStyle(color = VoyageurColors.ValeurCaracteristique)) {
            append(fatigue.pos1.toString())
        }
        withStyle(style = SpanStyle(color = VoyageurColors.NomCaracteristique)) {
            append("/")
        }
        withStyle(style = SpanStyle(color = VoyageurColors.ValeurCaracteristique)) {
            append(fatigue.pos2.toString())
        }
        withStyle(style = SpanStyle(color = VoyageurColors.NomCaracteristique)) {
            append("/")
        }
        withStyle(style = SpanStyle(color = VoyageurColors.ValeurCaracteristique)) {
            append(fatigue.pos3.toString())
            append(" ")
            append(fatigue.pos4.toString())
        }
        withStyle(style = SpanStyle(color = VoyageurColors.NomCaracteristique)) {
            append("/")
        }
        withStyle(style = SpanStyle(color = VoyageurColors.ValeurCaracteristique)) {
            append(fatigue.pos5.toString())
        }
        withStyle(style = SpanStyle(color = VoyageurColors.NomCaracteristique)) {
            append("/")
        }
        withStyle(style = SpanStyle(color = VoyageurColors.ValeurCaracteristique)) {
            append(fatigue.pos6.toString())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onDesktopHover(
                onEnter = { onDemanderAide(ChampAffichage.Seuil.FATIGUE) },
                onExit = { onFermerAide() }
            )
            .clickable { onDemanderAide(ChampAffichage.Seuil.FATIGUE) }
            .padding(vertical = 2.dp, horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = annotatedString,
            fontFamily = FontFamily.Serif,
            fontSize = 17.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
fun ZoneAide(
    champAide: ChampAffichage?,
    provider: AideCaracteristiqueProvider,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (champAide != null) {
            val aide = provider.pour(champAide)
            Text(text = aide.titre, fontFamily = FontFamily.Serif, fontSize = 24.sp)
            if (aide.description.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(text = aide.description, fontFamily = FontFamily.SansSerif, fontSize = 16.sp)
            }
        } else {
            Text(text = stringResource(Res.string.aide_invitation))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AideBottomSheet(
    champAide: ChampAffichage,
    provider: AideCaracteristiqueProvider,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VoyageurColors.DialogBackground
    ) {
        ZoneAide(champAide = champAide, provider = provider)
        Spacer(Modifier.height(24.dp))
    }
}
