package com.jb.voyageur.feature.main

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.jb.voyageur.core.ui.composable.*
import com.jb.voyageur.core.ui.navigation.EcranCreation
import com.jb.voyageur.core.ui.util.VoyageurBackHandler
import com.jb.voyageur.core.ui.navigation.NavItem
import com.jb.voyageur.core.ui.theme.LocalWindowWidthSizeClass
import com.jb.voyageur.core.ui.theme.getLuminariFontFamily
import com.jb.voyageur.core.ui.theme.VoyageurColors
import com.jb.voyageur.core.ui.util.onDesktopHover
import com.jb.voyageur.feature.caracteristiques.CaracteristiquesScreen
import com.jb.voyageur.feature.competences.CompetencesScreen
import com.jb.voyageur.feature.equipement.EquipementScreen
import com.jb.voyageur.feature.sorts.SortsScreen
import com.jb.voyageur.feature.archetype.ArchetypeScreen
import com.jb.voyageur.feature.aide.AideScreen
import com.jb.voyageur.feature.sauvegarde.SauvegardeScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import voyageur.shared.generated.resources.*

fun EcranCreation.toRoute(): String = when (this) {
    EcranCreation.CARACTERISTIQUES -> NavItem.Caracteristiques.route
    EcranCreation.COMPETENCES      -> NavItem.Competences.route
    EcranCreation.SORTS            -> NavItem.Sorts.route
    EcranCreation.EQUIPEMENT       -> NavItem.Equipement.route
    EcranCreation.ARCHETYPE        -> NavItem.Archetype.route
}

fun String.toEcranCreation(): EcranCreation? = when (this) {
    NavItem.Caracteristiques.route -> EcranCreation.CARACTERISTIQUES
    NavItem.Competences.route      -> EcranCreation.COMPETENCES
    NavItem.Sorts.route            -> EcranCreation.SORTS
    NavItem.Equipement.route       -> EcranCreation.EQUIPEMENT
    NavItem.Archetype.route        -> EcranCreation.ARCHETYPE
    else                           -> null
}

private fun isNavigationForward(from: EcranCreation, to: EcranCreation): Boolean {
    val fromIdx = from.ordinal
    val toIdx = to.ordinal
    return when {
        fromIdx == EcranCreation.entries.lastIndex && toIdx == 0 -> true
        fromIdx == 0 && toIdx == EcranCreation.entries.lastIndex -> false
        else -> toIdx > fromIdx
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    voyageurId: Long,
    onBackToAccueil: () -> Unit,
    viewModel: MainViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val voyageurNom by viewModel.voyageurNom.collectAsStateWithLifecycle()
    val isVoyageurValide by viewModel.isVoyageurValide.collectAsStateWithLifecycle()
    val isSpellMenuEnabled by viewModel.isSpellMenuEnabled.collectAsStateWithLifecycle()
    val pdfExportState by viewModel.pdfExportState.collectAsStateWithLifecycle()
    val widthSizeClass = LocalWindowWidthSizeClass.current
    val isDesktop = widthSizeClass != WindowWidthSizeClass.Compact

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

    val drawerWidth = when (widthSizeClass) {
        WindowWidthSizeClass.Expanded -> 175.dp
        else -> 240.dp
    }

    LaunchedEffect(isVoyageurValide) {
        if (isVoyageurValide == false) {
            onBackToAccueil()
        }
    }

    var showRetourConfirmation by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var hoveredItem by remember { mutableStateOf<String?>(null) }

    val characterSheets = listOf(
        NavItem.Caracteristiques,
        NavItem.Competences,
        NavItem.Sorts,
        NavItem.Equipement,
        NavItem.Archetype
    )

    val isPermanentDrawer = isDesktop

    @Composable
    fun DrawerContent() {
        val endPadding = if (isDesktop) 0.dp else 16.dp
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 0.dp, top = 16.dp, end = endPadding, bottom = 16.dp)
        ) {
            Text(
                text = stringResource(Res.string.app_name),
                color = Color.Black,
                fontFamily = getLuminariFontFamily(),
                fontSize = if (isDesktop) 32.sp else 40.sp,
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
                            fontWeight = if ((isDesktop && (isSelected || isHovered)) || isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                isSelected && isDesktop -> Color(0xFF800000)
                                isSelected && !isDesktop -> Color.Black
                                !isEnabled -> Color.Gray
                                else -> Color.Black
                            },
                            modifier = if (isDesktop) Modifier.offset(x = (-8).dp) else Modifier
                        ) 
                    },
                    selected = isSelected,
                    onClick = {
                        if (isEnabled && !isSelected) {
                            if (!isPermanentDrawer) scope.launch { drawerState.close() }
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    colors = if (isDesktop) NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color.Transparent,
                        unselectedContainerColor = Color.Transparent
                    ) else NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Color(0xFF99958E)
                    ),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .onDesktopHover(
                            onEnter = { if (isEnabled) hoveredItem = item.route },
                            onExit = { hoveredItem = null }
                        )
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color.Black.copy(alpha = 0.12f)
            )

            val isSauvegardeSelected = currentRoute == NavItem.Sauvegarde.route
            val isSauvegardeHovered = hoveredItem == NavItem.Sauvegarde.route
            NavigationDrawerItem(
                label = { 
                    Text(
                        text = stringResource(NavItem.Sauvegarde.labelRes), 
                        fontFamily = FontFamily.Serif, 
                        fontSize = 18.sp,
                        fontWeight = if ((isDesktop && (isSauvegardeSelected || isSauvegardeHovered)) || isSauvegardeSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSauvegardeSelected && isDesktop) Color(0xFF800000) else Color.Black,
                        modifier = if (isDesktop) Modifier.offset(x = (-8).dp) else Modifier
                    ) 
                },
                selected = isSauvegardeSelected,
                onClick = {
                    if (!isSauvegardeSelected) {
                        if (!isPermanentDrawer) scope.launch { drawerState.close() }
                        navController.navigate(NavItem.Sauvegarde.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = if (isDesktop) NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = Color.Transparent,
                    unselectedContainerColor = Color.Transparent
                ) else NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = Color(0xFF99958E)
                ),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .onDesktopHover(
                        onEnter = { hoveredItem = NavItem.Sauvegarde.route },
                        onExit = { hoveredItem = null }
                    )
            )

            Spacer(modifier = Modifier.weight(1f))

            val isAideSelected = currentRoute == NavItem.Aide.route
            val isAideHovered = hoveredItem == NavItem.Aide.route
            NavigationDrawerItem(
                label = { 
                    Text(
                        text = stringResource(NavItem.Aide.labelRes), 
                        fontFamily = FontFamily.Serif, 
                        fontSize = 18.sp,
                        fontWeight = if ((isDesktop && (isAideSelected || isAideHovered)) || isAideSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isAideSelected && isDesktop) Color(0xFF800000) else Color.Black,
                        modifier = if (isDesktop) Modifier.offset(x = (-8).dp) else Modifier
                    ) 
                },
                selected = isAideSelected,
                onClick = {
                    if (!isAideSelected) {
                        if (!isPermanentDrawer) scope.launch { drawerState.close() }
                        navController.navigate(NavItem.Aide.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = if (isDesktop) NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = Color.Transparent,
                    unselectedContainerColor = Color.Transparent
                ) else NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = Color(0xFF99958E)
                ),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .onDesktopHover(
                        onEnter = { hoveredItem = NavItem.Aide.route },
                        onExit = { hoveredItem = null }
                    )
            )

            val isRetourHovered = hoveredItem == "RETOUR"
            NavigationDrawerItem(
                label = { 
                    Text(
                        text = stringResource(Res.string.menu_retour), 
                        fontFamily = FontFamily.Serif, 
                        fontSize = 18.sp,
                        fontWeight = if (isRetourHovered && isDesktop) FontWeight.Bold else FontWeight.Normal,
                        color = Color.Black,
                        modifier = if (isDesktop) Modifier.offset(x = (-8).dp) else Modifier
                    ) 
                },
                selected = false,
                onClick = {
                    if (!isPermanentDrawer) scope.launch { drawerState.close() }
                    showRetourConfirmation = true
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = Color.Transparent,
                    unselectedContainerColor = Color.Transparent
                ),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .onDesktopHover(
                        onEnter = { if (isDesktop) hoveredItem = "RETOUR" },
                        onExit = { hoveredItem = null }
                    )
            )
        }
    }

    val content = @Composable {
        Scaffold(
            topBar = {
                val isSpecialScreen = currentRoute == NavItem.Aide.route || 
                                    currentRoute == NavItem.Options.route || 
                                    currentRoute == NavItem.Sauvegarde.route
                val titleText = if (isSpecialScreen) {
                    when (currentRoute) {
                        NavItem.Aide.route -> stringResource(Res.string.menu_aide)
                        NavItem.Options.route -> stringResource(Res.string.menu_options)
                        NavItem.Sauvegarde.route -> stringResource(Res.string.menu_sauvegarde)
                        else -> ""
                    }
                } else {
                    voyageurNom.ifBlank { stringResource(Res.string.app_name) }
                }

                CenterAlignedTopAppBar(
                    modifier = Modifier.statusBarsPadding().height(48.dp),
                    windowInsets = WindowInsets(0),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    navigationIcon = {
                        if (!isPermanentDrawer) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = null)
                            }
                        }
                    },
                    title = {
                        Text(
                            text = titleText,
                            fontFamily = FontFamily.Serif,
                            fontSize = 26.sp,
                            modifier = Modifier.clickable(enabled = !isSpecialScreen) { showRenameDialog = true }
                        )
                    }
                )
            }
        ) { innerPadding ->
            val screensRequiringConfirmation = listOf(
                NavItem.Caracteristiques.route,
                NavItem.Competences.route,
                NavItem.Sorts.route,
                NavItem.Equipement.route,
                NavItem.Archetype.route
            )

            VoyageurBackHandler(enabled = (currentRoute in screensRequiringConfirmation) && !isDesktop) {
                if (drawerState.isOpen) {
                    scope.launch { drawerState.close() }
                } else {
                    showRetourConfirmation = true
                }
            }

            NavHost(
                navController = navController,
                startDestination = NavItem.Caracteristiques.route,
                modifier = Modifier.padding(innerPadding),
                enterTransition = {
                    val from = initialState.destination.route?.toEcranCreation()
                    val to = targetState.destination.route?.toEcranCreation()
                    if (from != null && to != null) {
                        val dir = if (isNavigationForward(from, to))
                            AnimatedContentTransitionScope.SlideDirection.Left
                        else
                            AnimatedContentTransitionScope.SlideDirection.Right
                        slideIntoContainer(dir, animationSpec = tween(400))
                    } else fadeIn(animationSpec = tween(400))
                },
                exitTransition = {
                    val from = initialState.destination.route?.toEcranCreation()
                    val to = targetState.destination.route?.toEcranCreation()
                    if (from != null && to != null) {
                        val dir = if (isNavigationForward(from, to))
                            AnimatedContentTransitionScope.SlideDirection.Left
                        else
                            AnimatedContentTransitionScope.SlideDirection.Right
                        slideOutOfContainer(dir, animationSpec = tween(400))
                    } else fadeOut(animationSpec = tween(400))
                }
            ) {
                composable(
                    route = NavItem.Caracteristiques.route,
                    arguments = listOf(navArgument("voyageurId") {
                        type = NavType.LongType
                        defaultValue = voyageurId
                    })
                ) {
                    CaracteristiquesScreen(
                        voyageurId = voyageurId,
                        onNaviguerVers = { ecran ->
                            navController.navigate(ecran.toRoute()) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                    )
                }
                composable(
                    route = NavItem.Competences.route,
                    arguments = listOf(navArgument("voyageurId") {
                        type = NavType.LongType
                        defaultValue = voyageurId
                    })
                ) {
                    CompetencesScreen(
                        voyageurId = voyageurId,
                        onNaviguerVers = { ecran ->
                            navController.navigate(ecran.toRoute()) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                    )
                }
                composable(
                    route = NavItem.Sorts.route,
                    arguments = listOf(navArgument("voyageurId") {
                        type = NavType.LongType
                        defaultValue = voyageurId
                    })
                ) {
                    SortsScreen(
                        voyageurId = voyageurId,
                        onNaviguerVers = { ecran ->
                            navController.navigate(ecran.toRoute()) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                    )
                }
                composable(
                    route = NavItem.Equipement.route,
                    arguments = listOf(navArgument("voyageurId") {
                        type = NavType.LongType
                        defaultValue = voyageurId
                    })
                ) {
                    EquipementScreen(
                        voyageurId = voyageurId,
                        onNaviguerVers = { ecran ->
                            navController.navigate(ecran.toRoute()) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                    )
                }
                composable(
                    route = NavItem.Archetype.route,
                    arguments = listOf(navArgument("voyageurId") {
                        type = NavType.LongType
                        defaultValue = voyageurId
                    })
                ) {
                    ArchetypeScreen(
                        voyageurId = voyageurId,
                        onNaviguerVers = { ecran ->
                            navController.navigate(ecran.toRoute()) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
                    )
                }
                composable(NavItem.Aide.route) {
                    AideScreen()
                }
                composable(NavItem.Sauvegarde.route) {
                    SauvegardeScreen(viewModel = viewModel)
                }
                composable(NavItem.Options.route) {
                    PlaceholderScreen("Options")
                }
            }
        }
    }

    if (isPermanentDrawer) {
        PermanentNavigationDrawer(
            drawerContent = {
                PermanentDrawerSheet(
                    modifier = Modifier.width(drawerWidth),
                    drawerContainerColor = Color(0xFFE6E0D6)
                ) {
                    DrawerContent()
                }
            }
        ) {
            Box(Modifier.fillMaxSize()) {
                content()
            }
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(drawerWidth),
                    drawerContainerColor = Color(0xFFE6E0D6)
                ) {
                    DrawerContent()
                }
            }
        ) {
            content()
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

@Composable
fun PlaceholderScreen(
    name: String,
    ecranCourant: EcranCreation? = null,
    afficherSorts: Boolean = false,
    onNaviguerVers: ((EcranCreation) -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (ecranCourant != null && onNaviguerVers != null) {
            BarreNavigationEcran(
                titre = name,
                ecranCourant = ecranCourant,
                afficherSorts = afficherSorts,
                onNaviguerVers = onNaviguerVers
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(text = name, fontSize = 24.sp)
        }
    }
}
