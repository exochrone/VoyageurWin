package com.jb.voyageur

import androidx.compose.runtime.Composable
import com.jb.voyageur.feature.main.MainScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
actual fun MainContent(voyageurId: Long, onBackToAccueil: () -> Unit) {
    MainScreen(
        voyageurId = voyageurId,
        onBackToAccueil = onBackToAccueil,
        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
    )
}
