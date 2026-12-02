package com.jb.voyageur.feature.archetype

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jb.voyageur.core.domain.model.Archetype
import com.jb.voyageur.core.domain.model.Voyageur
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.domain.usecase.ModifierArchetypeUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import voyageur.shared.generated.resources.*

@OptIn(ExperimentalCoroutinesApi::class)
class ArchetypeViewModel(
    private val voyageurId: Long,
    private val voyageurRepository: VoyageurRepository,
    private val modifierArchetypeUseCase: ModifierArchetypeUseCase
) : ViewModel() {

    private val _voyageurIdFlow = MutableStateFlow(voyageurId)

    private val _niveauSelectionne = MutableStateFlow(11)
    val niveauSelectionne: StateFlow<Int> = _niveauSelectionne.asStateFlow()

    private val _errorDialog = MutableStateFlow<String?>(null)
    val errorDialog: StateFlow<String?> = _errorDialog.asStateFlow()

    val uiState: StateFlow<ArchetypeUiState> = combine(
        _voyageurIdFlow.flatMapLatest { id ->
            voyageurRepository.observerVoyageur(id)
        },
        _niveauSelectionne
    ) { voyageur, niveauSelectionne ->
        if (voyageur == null) {
            ArchetypeUiState.Error
        } else {
            voyageur.toArchetypeUiState(niveauSelectionne)
        }
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArchetypeUiState.Loading
    )

    fun onNiveauSelectionne(niveau: Int) {
        _niveauSelectionne.value = niveau
    }

    fun dismissError() {
        _errorDialog.value = null
    }

    fun onCompetenceTappee(keyCompetence: String) {
        viewModelScope.launch {
            val voyageur = voyageurRepository.charger(voyageurId) ?: return@launch
            val niveauExistant = voyageur.archetype.niveaux[keyCompetence]

            if (niveauExistant != null) {
                modifierArchetypeUseCase(voyageurId, keyCompetence, niveauExistant)
                _niveauSelectionne.value = niveauExistant
            } else if (!voyageur.archetype.estComplet()) {
                val niveauAAttribuer = _niveauSelectionne.value
                val niveauActuelTappee = getNiveauActuel(voyageur, keyCompetence)

                if (niveauActuelTappee > niveauAAttribuer) {
                    val nomAffiche = if (keyCompetence.startsWith("CUSTOM:")) keyCompetence.substringAfterLast(":") else keyCompetence
                    val xStr = if (niveauAAttribuer > 0) "+$niveauAAttribuer" else niveauAAttribuer.toString()
                    val yStr = if (niveauActuelTappee > 0) "+$niveauActuelTappee" else niveauActuelTappee.toString()
                    _errorDialog.value = getString(Res.string.archetype_erreur_niveau_insuffisant, xStr, nomAffiche, yStr)
                    return@launch
                }

                val totalAttribuePourComplet = Archetype.NIVEAUX_DISPONIBLES
                    .filterKeys { it > 0 }
                    .values.sum()
                
                if (voyageur.archetype.niveaux.size == totalAttribuePourComplet - 1) {
                    val allStandardKeys = CATEGORIES_ARCHETYPE.flatMap { it.competences }
                    val allCustomKeys = voyageur.competences.keys.filter { it.startsWith("CUSTOM:") }
                    val allPossibleKeys = (allStandardKeys + allCustomKeys).toSet()
                    
                    val remainingKeys = allPossibleKeys.filter { 
                        it != keyCompetence && !voyageur.archetype.niveaux.containsKey(it) 
                    }
                    
                    for (remKey in remainingKeys) {
                        val niveauActuel = getNiveauActuel(voyageur, remKey)
                        if (niveauActuel > 0) {
                            val nomAffiche = if (remKey.startsWith("CUSTOM:")) remKey.substringAfterLast(":") else remKey
                            val nStr = "+$niveauActuel"
                            _errorDialog.value = getString(Res.string.archetype_erreur_cloture_impossible, nomAffiche, nStr)
                            return@launch
                        }
                    }
                }

                modifierArchetypeUseCase(voyageurId, keyCompetence, niveauAAttribuer)

                val voyageurMaj = voyageurRepository.charger(voyageurId) ?: return@launch
                val restants = calcQuantitesRestantes(voyageurMaj.archetype)
                if ((restants[niveauAAttribuer] ?: 0) <= 0) {
                    val plusBas = restants.entries
                        .filter { it.key < niveauAAttribuer && it.value > 0 }
                        .maxByOrNull { it.key }?.key
                    val plusHaut = restants.entries
                        .filter { it.key > niveauAAttribuer && it.value > 0 }
                        .minByOrNull { it.key }?.key
                    val prochain = plusBas ?: plusHaut
                    if (prochain != null) _niveauSelectionne.value = prochain
                }
            }
        }
    }

    private fun Voyageur.toArchetypeUiState(niveauSelectionne: Int): ArchetypeUiState.Success {
        val quantitesRestantes = calcQuantitesRestantes(archetype)
        val estComplet         = archetype.estComplet()

        val customSkillsByFamily = competences.keys
            .asSequence()
            .filter { it.startsWith("CUSTOM:") }
            .map { key ->
                val parts = key.split(":")
                val familleName = parts[1]
                val nom = parts.last()
                familleName to (key to nom)
            }
            .groupBy({ it.first }, { it.second })

        val colonneGauche = Archetype.NIVEAUX_DISPONIBLES
            .filterKeys { it > 0 }
            .map { (niveau, _) ->
                NiveauItem(
                    niveau      = niveau,
                    restant     = quantitesRestantes[niveau] ?: 0,
                    selectionne = !estComplet && niveau == niveauSelectionne
                )
            }.sortedByDescending { it.niveau }

        val colonneDroite = CATEGORIES_ARCHETYPE.map { categorie ->
            val baseSkills = categorie.competences.map { it to it }
            val customSkills = customSkillsByFamily[categorie.famille.name] ?: emptyList()
            
            val allSkillsForThisCategory = baseSkills + customSkills

            CategorieArchetype(
                titre = categorie.titreRes,
                competences = allSkillsForThisCategory.map { (key, nom) ->
                    val niveauAttribue = archetype.niveaux[key]
                    val affichage = when {
                        niveauAttribue != null -> niveauAttribue
                        estComplet             -> 0
                        else                   -> null
                    }
                    
                    val (base, actuel) = getNiveaux(this, key)
                    val estGrise = !estComplet && affichage == null && actuel > niveauSelectionne

                    CompetenceArchetype(
                        nom      = nom,
                        key      = key,
                        niveau   = affichage,
                        estGrise = estGrise,
                        niveauActuel = actuel,
                        niveauBase = base
                    )
                }
            )
        }

        return ArchetypeUiState.Success(
            colonneGauche        = colonneGauche,
            colonneDroite        = colonneDroite,
            niveauSelectionne    = niveauSelectionne,
            estComplet           = estComplet,
            aDesSortsAccessibles = aDesSortsAccessibles
        )
    }
}

private fun getNiveaux(voyageur: Voyageur, key: String): Pair<Int, Int> {
    // 1. Draconic
    val voie = try { com.jb.voyageur.core.domain.model.VoieDraconic.valueOf(key.uppercase()) } catch (e: Exception) { null }
    if (voie != null) return -11 to voyageur.draconic.niveau(voie)

    // 2. Troncs
    if (voyageur.troncCorps.membres.contains(key)) return voyageur.troncCorps.niveauBase to voyageur.troncCorps.niveauPour(key)
    if (voyageur.troncArmes.membres.contains(key)) return voyageur.troncArmes.niveauBase to voyageur.troncArmes.niveauPour(key)

    // 3. Compétences individuelles
    val base = if (key.startsWith("CUSTOM:")) {
        try { 
            val familleName = key.split(":")[1]
            com.jb.voyageur.core.domain.model.FamilleCompetence.valueOf(familleName).base
        } catch (e: Exception) { -4 }
    } else {
        com.jb.voyageur.core.domain.model.CatalogueCompetences.toutes.find { it.nom == key }?.famille?.base ?: -4
    }

    return base to (voyageur.competences[key] ?: base)
}

private fun getNiveauActuel(voyageur: Voyageur, key: String): Int = getNiveaux(voyageur, key).second

private fun calcQuantitesRestantes(archetype: Archetype): Map<Int, Int> {
    val utilises = archetype.niveaux.values
        .groupingBy { it }
        .eachCount()

    return Archetype.NIVEAUX_DISPONIBLES
        .filterKeys { it > 0 }
        .mapValues { (niveau, total) ->
            (total - (utilises[niveau] ?: 0)).coerceAtLeast(0)
        }
}

sealed interface ArchetypeUiState {
    data object Loading : ArchetypeUiState
    data object Error : ArchetypeUiState
    data class Success(
        val colonneGauche:        List<NiveauItem>,
        val colonneDroite:        List<CategorieArchetype>,
        val niveauSelectionne:    Int,
        val estComplet:           Boolean,
        val aDesSortsAccessibles: Boolean
    ) : ArchetypeUiState
}

data class NiveauItem(
    val niveau:      Int,
    val restant:     Int,
    val selectionne: Boolean
)

data class CategorieArchetype(
    val titre:        StringResource,
    val competences:  List<CompetenceArchetype>
)

data class CompetenceArchetype(
    val nom:      String,
    val key:      String,
    val niveau:   Int?,     // null = "-", 0..11 = attribué
    val estGrise: Boolean = false,
    val niveauActuel: Int,
    val niveauBase: Int
)
