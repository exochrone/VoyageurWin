package com.jb.voyageur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jb.voyageur.core.data.AideRepository
import com.jb.voyageur.core.domain.repository.SortRepository
import com.jb.voyageur.core.ui.theme.VoyageurTheme
import com.jb.voyageur.feature.accueil.AccueilScreen
import org.koin.compose.KoinContext
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
expect fun MainContent(voyageurId: Long, onBackToAccueil: () -> Unit)

@Composable
fun App() {
    KoinContext {
        val aideRepository: AideRepository = koinInject()
        val sortRepository: SortRepository = koinInject()
        
        LaunchedEffect(Unit) {
            aideRepository.loadHelpTexts()
            sortRepository.preload()
        }

        VoyageurTheme {
            // L'implémentation de AppNavigation est maintenant dans commonMain
            // Elle utilise MainContent qui est spécifique à chaque plateforme
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "accueil") {
        composable("accueil") {
            AccueilScreen(
                onNavigateToCaracteristiques = { id ->
                    navController.navigate("main/$id")
                },
                viewModel = koinViewModel()
            )
        }
        composable(
            route = "main/{voyageurId}",
            arguments = listOf(navArgument("voyageurId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.savedStateHandle.get<Long>("voyageurId") ?: 0L

            MainContent(
                voyageurId = id,
                onBackToAccueil = {
                    navController.navigate("accueil") {
                        popUpTo("accueil") { inclusive = true }
                    }
                }
            )
        }
    }
}
