package com.jb.voyageur.ui.desktop

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.navigation.NavItem
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.onDesktopHover
import com.jb.voyageur.feature.main.*
import com.jb.voyageur.feature.caracteristiques.CaracteristiquesScreen
import com.jb.voyageur.feature.competences.CompetencesScreen
import com.jb.voyageur.feature.equipement.EquipementScreen
import com.jb.voyageur.feature.sorts.SortsScreen
import com.jb.voyageur.feature.archetype.ArchetypeScreen
import com.jb.voyageur.feature.aide.AideScreen
import com.jb.voyageur.feature.sauvegarde.SauvegardeScreen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import voyageur.shared.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopMainScreen(
    voyageurId: Long,
    onBackToAccueil: () -> Unit,
    viewModel: MainViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val scope = rememberCoroutineScope()
    val voyageurNom by viewModel.voyageurNom.collectAsStateWithLifecycle()
    val isVoyageurValide by viewModel.isVoyageurValide.collectAsStateWithLifecycle()
    val isSpellMenuEnabled by viewModel.isSpellMenuEnabled.collectAsStateWithLifecycle()
    val pdfExportState by viewModel.pdfExportState.collectAsStateWithLifecycle()

    val pdfSaver = com.jb.voyageur.core.ui.util.rememberFileSaver(mimeType = "application/pdf") {
        (viewModel.pdfExportState.value as? PdfExportState.Success)?.data
    }

    LaunchedEffect(pdfExportState) {
        val state = pdfExportState
        if (state is PdfExportState.Success) {
            pdfSaver(state.fileName)
        }
    }

    if (pdfExportState is PdfExportState.Error) {
        VoyageurAlertDialog(
            onDismissRequest = viewModel::onPdfExportConsumed,
            title = { Text(stringResource(Res.string.pdf_export_erreur_titre)) },
            text = { Text((pdfExportState as PdfExportState.Error).message) },
            confirmButton = {
                VoyageurTextButton(onClick = viewModel::onPdfExportConsumed) {
                    Text(stringResource(Res.string.ok))
                }
            }
        )
    }

    val drawerWidth = 175.dp
    var hoveredItem by remember { mutableStateOf<String?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showRetourConfirmation by remember { mutableStateOf(false) }

    val characterSheets = listOf(
        NavItem.Caracteristiques,
        NavItem.Competences,
        NavItem.Sorts,
        NavItem.Equipement,
        NavItem.Archetype
    )

    Row(modifier = Modifier.fillMaxSize()) {
        // MENU LATERAL FIXE
        Surface(
            modifier = Modifier.width(drawerWidth).fillMaxHeight(),
            color = Color(0x80E6E0D6)
        ) {
            Column(modifier = Modifier.padding(start = 0.dp, top = 16.dp, end = 0.dp, bottom = 16.dp)) {
                Text(
                    text = stringResource(Res.string.app_name),
                    color = Color.Black,
                    fontFamily = getLuminariFontFamily(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                )

                characterSheets.forEach { item ->
                    val isEnabled = item != NavItem.Sorts || isSpellMenuEnabled
                    val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    val isHovered = hoveredItem == item.route && isEnabled
                    
                    NavigationDrawerItem(
                        label = { 
                            Text(
                                text = stringResource(item.labelRes), 
                                fontFamily = FontFamily.Serif, 
                                fontSize = 18.sp,
                                fontWeight = if (isSelected || isHovered) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF800000) else if (!isEnabled) Color.Gray else Color.Black,
                                modifier = Modifier.offset(x = (-8).dp)
                            ) 
                        },
                        selected = isSelected,
                        onClick = {
                            if (isEnabled && !isSelected) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Color.Transparent,
                            unselectedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .onDesktopHover(
                                onEnter = { if (isEnabled) hoveredItem = item.route },
                                onExit = { hoveredItem = null }
                            )
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.Black.copy(alpha = 0.12f))

                // Sauvegarde
                val isSauvegardeSelected = currentRoute == NavItem.Sauvegarde.route
                val isSauvegardeHovered = hoveredItem == NavItem.Sauvegarde.route
                NavigationDrawerItem(
                    label = { 
                        Text(
                            text = stringResource(NavItem.Sauvegarde.labelRes), 
                            fontFamily = FontFamily.Serif, 
                            fontSize = 18.sp,
                            fontWeight = if (isSauvegardeSelected || isSauvegardeHovered) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSauvegardeSelected) Color(0xFF800000) else Color.Black,
                            modifier = Modifier.offset(x = (-8).dp)
                        ) 
                    },
                    selected = isSauvegardeSelected,
                    onClick = {
                        if (!isSauvegardeSelected) {
                            navController.navigate(NavItem.Sauvegarde.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color.Transparent,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(vertical = 4.dp)
                        .onDesktopHover(onEnter = { hoveredItem = NavItem.Sauvegarde.route }, onExit = { hoveredItem = null })
                )

                Spacer(modifier = Modifier.weight(1f))

                // Aide
                val isAideSelected = currentRoute == NavItem.Aide.route
                val isAideHovered = hoveredItem == NavItem.Aide.route
                NavigationDrawerItem(
                    label = { 
                        Text(
                            text = stringResource(NavItem.Aide.labelRes), 
                            fontFamily = FontFamily.Serif, 
                            fontSize = 18.sp,
                            fontWeight = if (isAideSelected || isAideHovered) FontWeight.Bold else FontWeight.Normal,
                            color = if (isAideSelected) Color(0xFF800000) else Color.Black,
                            modifier = Modifier.offset(x = (-8).dp)
                        ) 
                    },
                    selected = isAideSelected,
                    onClick = {
                        if (!isAideSelected) {
                            navController.navigate(NavItem.Aide.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color.Transparent,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(vertical = 4.dp)
                        .onDesktopHover(onEnter = { hoveredItem = NavItem.Aide.route }, onExit = { hoveredItem = null })
                )

                NavigationDrawerItem(
                    label = { 
                        Text(
                            text = stringResource(Res.string.menu_retour), 
                            fontFamily = FontFamily.Serif, 
                            fontSize = 18.sp,
                            fontWeight = if (hoveredItem == "RETOUR") FontWeight.Bold else FontWeight.Normal,
                            color = Color.Black,
                            modifier = Modifier.offset(x = (-8).dp)
                        ) 
                    },
                    selected = false,
                    onClick = { showRetourConfirmation = true },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color.Transparent,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(vertical = 4.dp)
                        .onDesktopHover(onEnter = { hoveredItem = "RETOUR" }, onExit = { hoveredItem = null })
                )
            }
        }

        // CONTENU DE LA FICHE
        Box(modifier = Modifier.fillMaxHeight().weight(1f)) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    val isSpecialScreen = currentRoute == NavItem.Aide.route || 
                                        currentRoute == NavItem.Sauvegarde.route
                    val titleText = if (currentRoute == NavItem.Aide.route) stringResource(Res.string.menu_aide)
                                   else if (currentRoute == NavItem.Sauvegarde.route) stringResource(Res.string.menu_sauvegarde)
                                   else voyageurNom.ifBlank { stringResource(Res.string.app_name) }

                    CenterAlignedTopAppBar(
                        modifier = Modifier.statusBarsPadding().height(48.dp),
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        title = { 
                            Text(
                                text = titleText, 
                                fontFamily = FontFamily.Serif, 
                                fontSize = 26.sp,
                                modifier = Modifier.clickable(enabled = !isSpecialScreen) { 
                                    showRenameDialog = true 
                                }
                            ) 
                        }
                    )
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = NavItem.Caracteristiques.route,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(NavItem.Caracteristiques.route) {
                        CaracteristiquesScreen(
                            voyageurId = voyageurId,
                            onNaviguerVers = { ecran -> navController.navigate(ecran.toRoute()) },
                            viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                        )
                    }
                    composable(NavItem.Competences.route) {
                        CompetencesScreen(
                            voyageurId = voyageurId,
                            onNaviguerVers = { ecran -> navController.navigate(ecran.toRoute()) },
                            viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                        )
                    }
                    composable(NavItem.Sorts.route) {
                        SortsScreen(
                            voyageurId = voyageurId,
                            onNaviguerVers = { ecran -> navController.navigate(ecran.toRoute()) },
                            viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                        )
                    }
                    composable(NavItem.Equipement.route) {
                        EquipementScreen(
                            voyageurId = voyageurId,
                            onNaviguerVers = { ecran -> navController.navigate(ecran.toRoute()) },
                            viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                        )
                    }
                    composable(NavItem.Archetype.route) {
                        ArchetypeScreen(
                            voyageurId = voyageurId,
                            onNaviguerVers = { ecran -> navController.navigate(ecran.toRoute()) },
                            viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                        )
                    }
                    composable(NavItem.Aide.route) { AideScreen() }
                    composable(NavItem.Sauvegarde.route) { SauvegardeScreen(viewModel = viewModel) }
                }
            }
        }
    }

    if (showRenameDialog) {
        val focusRequester = remember { FocusRequester() }
        var tempName by remember {
            mutableStateOf(TextFieldValue(text = voyageurNom, selection = TextRange(0, voyageurNom.length)))
        }
        VoyageurAlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(stringResource(Res.string.description_nom_voyageur)) },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                    colors = voyageurTextFieldColors(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            },
            confirmButton = {
                VoyageurTextButton(onClick = {
                    viewModel.onRename(tempName.text)
                    showRenameDialog = false
                }) { Text(stringResource(Res.string.valider)) }
            },
            dismissButton = {
                VoyageurTextButton(onClick = { showRenameDialog = false }) { Text(stringResource(Res.string.annuler)) }
            }
        )
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    if (showRetourConfirmation) {
        VoyageurAlertDialog(
            onDismissRequest = { showRetourConfirmation = false },
            title = { Text(stringResource(Res.string.retour_confirmation_titre)) },
            text = { Text(stringResource(Res.string.retour_confirmation_message)) },
            confirmButton = {
                VoyageurTextButton(onClick = {
                    showRetourConfirmation = false
                    onBackToAccueil()
                }) {
                    Text(stringResource(Res.string.confirmer))
                }
            },
            dismissButton = {
                VoyageurTextButton(onClick = { showRetourConfirmation = false }) {
                    Text(stringResource(Res.string.annuler))
                }
            }
        )
    }
}
