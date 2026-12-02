package com.jb.voyageur.core.di

import com.jb.voyageur.core.data.AideRepository
import com.jb.voyageur.core.data.InMemoryVoyageurRepository
import com.jb.voyageur.core.domain.repository.SortRepository
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.domain.usecase.*
import com.jb.voyageur.core.ui.helper.AideCaracteristiqueProvider
import com.jb.voyageur.core.ui.helper.AideCompetenceProvider
import com.jb.voyageur.feature.accueil.AccueilViewModel
import com.jb.voyageur.feature.archetype.ArchetypeViewModel
import com.jb.voyageur.feature.caracteristiques.CaracteristiquesViewModel
import com.jb.voyageur.feature.competences.CompetencesViewModel
import com.jb.voyageur.feature.equipement.EquipementViewModel
import com.jb.voyageur.feature.main.MainViewModel
import com.jb.voyageur.feature.sorts.SortsViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val dataModule = module {
    single<VoyageurRepository> { InMemoryVoyageurRepository() }
    single { SortRepository() }
    single { AideRepository() }
}

val useCaseModule = module {
    factory { MettreAJourPhysiqueUseCase(get()) }
    factory { CreerVoyageurUseCase(get(), get()) }
    factory { ModifierCaracteristiqueUseCase(get()) }
    factory { ModifierBeauteUseCase(get()) }
    factory { ModifierDraconicUseCase(get()) }
    factory { ModifierLateraliteUseCase(get()) }
    factory { ModifierDescriptionUseCase(get()) }
    factory { ModifierHeureNaissanceUseCase(get()) }
    factory { ChangerStatutHautRevantUseCase(get()) }
    factory { ModifierCompetenceUseCase(get()) }
    factory { ModifierArchetypeUseCase(get()) }
    factory { ModifierNiveauTroncUseCase(get()) }
    factory { ModifierMembreTroncUseCase(get()) }
    factory { AcheterObjetUseCase(get()) }
    factory { RembourserObjetUseCase(get()) }
    factory { SerializerVoyageurUseCase() }
    factory { ImportVoyageurUseCase(get()) }
    factory { ExportVoyageurTxtUseCase(get()) }
}

val helperModule = module {
    single { AideCompetenceProvider(get()) }
    single { AideCaracteristiqueProvider(get()) }
}

val viewModelModule = module {
    viewModel {
        AccueilViewModel(get(), get())
    }
    viewModel { (voyageurId: Long) -> 
        CaracteristiquesViewModel(
            voyageurId, get(), get(), get(), get(), get(), get(), get(), get(), get()
        )
    }
    viewModel { (voyageurId: Long) ->
        CompetencesViewModel(
            voyageurId, get(), get(), get(), get(), get(), get()
        )
    }
    viewModel { (voyageurId: Long) ->
        SortsViewModel(
            voyageurId, get(), get()
        )
    }
    viewModel { (voyageurId: Long) ->
        EquipementViewModel(
            voyageurId, get(), get(), get()
        )
    }
    viewModel { (voyageurId: Long) ->
        ArchetypeViewModel(
            voyageurId, get(), get()
        )
    }
    viewModel { (voyageurId: Long) ->
        MainViewModel(
            voyageurId, get(), get(), get(), get(), get()
        )
    }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(dataModule, useCaseModule, helperModule, viewModelModule, platformModule)
    }

// Pour iOS ou d'autres plateformes qui n'ont pas besoin de KoinAppDeclaration
fun initKoin() = initKoin {}
