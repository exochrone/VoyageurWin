package com.jb.voyageur

import androidx.compose.runtime.Composable
import com.jb.voyageur.ui.desktop.DesktopMainScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
actual fun MainContent(voyageurId: Long, onBackToAccueil: () -> Unit) {
    DesktopMainScreen(
        voyageurId = voyageurId,
        onBackToAccueil = onBackToAccueil,
        viewModel = koinViewModel(parameters = { parametersOf(voyageurId) })
    )
}
