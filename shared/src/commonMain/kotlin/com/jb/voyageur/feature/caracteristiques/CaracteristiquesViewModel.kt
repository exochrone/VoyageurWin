package com.jb.voyageur.feature.caracteristiques

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jb.voyageur.core.domain.model.*
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.domain.usecase.*
import com.jb.voyageur.core.ui.helper.AideCaracteristiqueProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import voyageur.shared.generated.resources.Res
import voyageur.shared.generated.resources.la_voyageuse
import voyageur.shared.generated.resources.le_voyageur

@OptIn(ExperimentalCoroutinesApi::class)
class CaracteristiquesViewModel(
    private val voyageurId: Long,
    private val modifierCaracteristiqueUseCase: ModifierCaracteristiqueUseCase,
    private val modifierBeauteUseCase: ModifierBeauteUseCase,
    private val modifierDescriptionUseCase: ModifierDescriptionUseCase,
    private val changerStatutHautRevantUseCase: ChangerStatutHautRevantUseCase,
    private val modifierHeureNaissanceUseCase: ModifierHeureNaissanceUseCase,
    private val modifierLateraliteUseCase: ModifierLateraliteUseCase,
    private val mettreAJourPhysiqueUseCase: MettreAJourPhysiqueUseCase,
    private val voyageurRepository: VoyageurRepository,
    val aideCaracteristiqueProvider: AideCaracteristiqueProvider
) : ViewModel() {

    private val _voyageurIdFlow = MutableStateFlow(voyageurId)

    val uiState: StateFlow<CaracteristiquesUiState> = _voyageurIdFlow.flatMapLatest { id ->
        voyageurRepository.observerVoyageur(id)
    }
        .map { voyageur -> 
            if (voyageur == null) CaracteristiquesUiState.Error
            else voyageur.toCaracteristiquesUiState() 
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CaracteristiquesUiState.Loading
        )

    private val _aideActive = MutableStateFlow<ChampAffichage?>(null)
    val aideActive: StateFlow<ChampAffichage?> = _aideActive.asStateFlow()

    private val _confirmationHautRevant = MutableStateFlow<ConfirmationHautRevant?>(null)
    val confirmationHautRevant: StateFlow<ConfirmationHautRevant?> = _confirmationHautRevant.asStateFlow()

    init {
        // Observer les changements de TAILLE et Sexe pour régénérer
        viewModelScope.launch {
            uiState
                .filterIsInstance<CaracteristiquesUiState.Success>()
                .scan<CaracteristiquesUiState.Success, Pair<CaracteristiquesUiState.Success?, CaracteristiquesUiState.Success?>>(
                    Pair(null, null)
                ) { acc, new -> Pair(acc.second, new) }
                .collect { (prev, curr) ->
                    if (prev != null && curr != null &&
                        (prev.caracteristiques.taille != curr.caracteristiques.taille ||
                         prev.sexe != curr.sexe)
                    ) {
                        mettreAJourPhysiqueUseCase.generer(voyageurId)
                    }
                }
        }
    }

    fun onCaracteristiqueChange(champ: ChampCaracteristique, valeur: Int) {
        viewModelScope.launch {
            modifierCaracteristiqueUseCase(voyageurId, champ, valeur)
        }
    }

    fun onBeauteChange(valeur: Int) {
        viewModelScope.launch {
            modifierBeauteUseCase(voyageurId, valeur)
        }
    }

    fun onDescriptionChange(champ: ChampDescription, valeur: String) {
        if (champ == ChampDescription.HAUT_REVANT) {
            val futurEtat = valeur.toBoolean()
            viewModelScope.launch {
                val voyageur = voyageurRepository.charger(voyageurId) ?: return@launch
                
                // Si on passe de Haut-rêvant à Vrai-rêvant
                if (!futurEtat && voyageur.hautRevant) {
                    val aDesPointsDraconic = voyageur.draconic.oniros > -11 || 
                                           voyageur.draconic.hypnos > -11 || 
                                           voyageur.draconic.narcos > -11 || 
                                           voyageur.draconic.thanatos > -11 ||
                                           voyageur.sorts.isNotEmpty()
                    
                    if (aDesPointsDraconic) {
                        val nomAffichage = if (voyageur.nom.isNotBlank()) {
                            NomAffichage.Texte(voyageur.nom)
                        } else {
                            val res = if (voyageur.sexe == Sexe.HOMME) Res.string.le_voyageur else Res.string.la_voyageuse
                            NomAffichage.Ressource(res)
                        }
                        _confirmationHautRevant.value = ConfirmationHautRevant(nomAffichage, false)
                        return@launch
                    }
                }
                
                changerStatutHautRevantUseCase(voyageurId, futurEtat)
            }
        } else {
            viewModelScope.launch {
                modifierDescriptionUseCase(voyageurId, champ, valeur)
            }
        }
    }

    fun confirmerChangementHautRevant() {
        val confirmation = _confirmationHautRevant.value ?: return
        viewModelScope.launch {
            changerStatutHautRevantUseCase(voyageurId, confirmation.futurEtat)
            _confirmationHautRevant.value = null
        }
    }

    fun annulerChangementHautRevant() {
        _confirmationHautRevant.value = null
    }

    fun onHeureNaissanceChange(heure: HeureNaissance) {
        viewModelScope.launch {
            modifierHeureNaissanceUseCase(voyageurId, heure)
        }
    }

    fun onLateraliteChange(lateralite: Lateralite) {
        viewModelScope.launch {
            modifierLateraliteUseCase(voyageurId, lateralite)
        }
    }

    fun onPoidsSaisi(valeur: Int) {
        viewModelScope.launch {
            mettreAJourPhysiqueUseCase.clamperPoids(voyageurId, valeur)
        }
    }

    fun onTailleCmSaisie(valeur: Int) {
        viewModelScope.launch {
            mettreAJourPhysiqueUseCase.clamperTailleCm(voyageurId, valeur)
        }
    }

    fun onDemanderAide(champ: ChampAffichage) {
        _aideActive.value = champ
    }

    fun onFermerAide() {
        _aideActive.value = null
    }
}

sealed interface CaracteristiquesUiState {
    data object Loading : CaracteristiquesUiState
    data object Error : CaracteristiquesUiState
    data class Success(
        val nom: String,
        val sexe: Sexe,
        val age: Int?,
        val tailleCm: Int?,
        val poidsKg: Int?,
        val cheveux: String,
        val yeux: String,
        val signeParticulier: String,
        val lateralite: Lateralite,
        val heureNaissance: HeureNaissance,
        val caracteristiques: Caracteristiques,
        val beaute: Int,
        val hautRevant: Boolean,
        val aDesSortsAccessibles: Boolean,
        val pointsRestants: Int,
        val derobee: Int,
        val melee: Int,
        val tir: Int,
        val lancer: Int,
        val vie: Int,
        val endurance: Int,
        val sc: Int,
        val sust: Int,
        val bonusDom: Int,
        val encombrement: Float,
        val fatigue: Fatigue,
        val forceMax: Int
    ) : CaracteristiquesUiState
}

sealed interface NomAffichage {
    data class Texte(val nom: String) : NomAffichage
    data class Ressource(val res: StringResource) : NomAffichage
}

data class ConfirmationHautRevant(
    val nomAffichage: NomAffichage,
    val futurEtat: Boolean
)

private fun Voyageur.toCaracteristiquesUiState(): CaracteristiquesUiState.Success {
    val pointsBeaute = (beaute - 10).coerceAtLeast(0)
    return CaracteristiquesUiState.Success(
        nom = nom,
        sexe = sexe,
        age = age,
        tailleCm = tailleCm,
        poidsKg = poidsKg,
        cheveux = cheveux,
        yeux = yeux,
        signeParticulier = signeParticulier,
        lateralite = lateralite,
        heureNaissance = heureNaissance,
        caracteristiques = caracteristiques,
        beaute = beaute,
        hautRevant = hautRevant,
        aDesSortsAccessibles = aDesSortsAccessibles,
        pointsRestants = 160 - caracteristiques.pointsTotal - pointsBeaute,
        derobee = caracteristiques.derobee,
        melee = caracteristiques.melee,
        tir = caracteristiques.tir,
        lancer = caracteristiques.lancer,
        vie = caracteristiques.pointsDeVie,
        endurance = caracteristiques.endurance,
        sc = caracteristiques.seuilConstitution,
        sust = caracteristiques.sustentation,
        bonusDom = caracteristiques.bonusDommages,
        encombrement = caracteristiques.encombrement,
        fatigue = caracteristiques.fatigue,
        forceMax = (caracteristiques.taille + 4).coerceAtMost(15)
    )
}
