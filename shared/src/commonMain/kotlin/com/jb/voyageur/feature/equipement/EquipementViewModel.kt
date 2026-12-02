package com.jb.voyageur.feature.equipement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jb.voyageur.core.domain.model.*
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.domain.usecase.AcheterObjetUseCase
import com.jb.voyageur.core.domain.usecase.RembourserObjetUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import voyageur.shared.generated.resources.Res
import voyageur.shared.generated.resources.equipement_fortune_insuffisante
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalCoroutinesApi::class)
class EquipementViewModel(
    private val voyageurId: Long,
    private val voyageurRepository: VoyageurRepository,
    private val acheterObjetUseCase: AcheterObjetUseCase,
    private val rembourserObjetUseCase: RembourserObjetUseCase
) : ViewModel() {

    private val _voyageurIdFlow = MutableStateFlow(voyageurId)
    
    private val _catalogue = MutableStateFlow<List<CategorieEquipement>>(emptyList())

    init {
        viewModelScope.launch {
            _catalogue.value = CatalogueEquipement.charger()
        }
    }

    val uiState: StateFlow<EquipementUiState> = combine(
        _voyageurIdFlow.flatMapLatest { id -> voyageurRepository.observerVoyageur(id) },
        _catalogue
    ) { voyageur, catalogue ->
        if (voyageur == null) EquipementUiState.Error
        else toEquipementUiState(voyageur, catalogue)
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = EquipementUiState.Loading
    )

    private val _messageErreur = MutableStateFlow<StringResource?>(null)
    val messageErreur: StateFlow<StringResource?> = _messageErreur.asStateFlow()

    fun onAcheter(objet: ObjetEquipement) {
        viewModelScope.launch {
            when (acheterObjetUseCase(voyageurId, objet)) {
                AcheterObjetUseCase.Resultat.Succes             -> { /* Flow met à jour l'UI */ }
                AcheterObjetUseCase.Resultat.FortuneInsuffisante ->
                    _messageErreur.value = Res.string.equipement_fortune_insuffisante
            }
        }
    }

    fun onRembourser(nomObjet: String) {
        viewModelScope.launch {
            rembourserObjetUseCase(voyageurId, nomObjet)
        }
    }

    fun effacerErreur() { _messageErreur.value = null }

    private fun toEquipementUiState(voyageur: Voyageur, catalogue: List<CategorieEquipement>): EquipementUiState.Success {
        val possedes = voyageur.equipement.sortedBy { it.nom }

        val possedesParCategorie = possedes
            .groupBy { objet ->
                catalogue.firstOrNull { cat ->
                    cat.objets.any { it.nom == objet.nom }
                }?.nom ?: "Divers"
            }
            .entries
            .sortedBy { (cat, _) -> catalogue.indexOfFirst { it.nom == cat } }
            .map { (cat, objets) -> cat to objets }

        val colonnesPossedes = ColonneEquipement.Possedes(
            groupes  = possedesParCategorie,
            fortune  = voyageur.fortune,
            encTotal = possedes.sumOf { it.encombrementTotal.toDouble() }.toFloat()
        )

        val colonnesCatalogue = catalogue.map { categorie ->
            ColonneEquipement.Catalogue(
                categorie           = categorie,
                quantitesAchetees   = possedes.associate { it.nom to it.quantite }
            )
        }

        return EquipementUiState.Success(
            colonnePossedes  = colonnesPossedes,
            colonnesCatalogue = colonnesCatalogue,
            fortune          = voyageur.fortune,
            encMax           = voyageur.caracteristiques.encombrement,
            hautRevant       = voyageur.hautRevant,
            aDesSortsAccessibles = voyageur.aDesSortsAccessibles
        )
    }
}

sealed interface EquipementUiState {
    data object Loading : EquipementUiState
    data object Error : EquipementUiState
    data class Success(
        val colonnePossedes:   ColonneEquipement.Possedes,
        val colonnesCatalogue: List<ColonneEquipement.Catalogue>,
        val fortune:           Int,
        val encMax:            Float,
        val hautRevant:        Boolean,
        val aDesSortsAccessibles: Boolean
    ) : EquipementUiState
}

sealed interface ColonneEquipement {
    data class Possedes(
        val groupes: List<Pair<String, List<ObjetPossede>>>,
        val fortune: Int,
        val encTotal: Float
    ) : ColonneEquipement

    data class Catalogue(
        val categorie:   CategorieEquipement,
        val quantitesAchetees: Map<String, Int>
    ) : ColonneEquipement
}
