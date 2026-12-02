package com.jb.voyageur.core.ui.helper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.jb.voyageur.core.data.AideRepository
import com.jb.voyageur.feature.caracteristiques.ChampAffichage
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.*

data class AideCaracteristique(
    val titre: String,
    val description: String
)

class AideCaracteristiqueProvider(
    private val aideRepository: AideRepository
) {
    @Composable
    fun pour(champ: ChampAffichage): AideCaracteristique {
        val helpTexts by aideRepository.helpTexts.collectAsState()

        val titreRes = when (champ) {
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
            
            ChampAffichage.Derivee.MELEE -> Res.string.derivee_melee
            ChampAffichage.Derivee.TIR -> Res.string.derivee_tir
            ChampAffichage.Derivee.LANCER -> Res.string.derivee_lancer
            ChampAffichage.Derivee.DEROBEE -> Res.string.derivee_derobee
            
            ChampAffichage.Seuil.VIE -> Res.string.seuil_vie
            ChampAffichage.Seuil.ENDURANCE -> Res.string.seuil_endurance
            ChampAffichage.Seuil.SC -> Res.string.seuil_sc
            ChampAffichage.Seuil.SUST -> Res.string.seuil_sust
            ChampAffichage.Seuil.BONUS_DOM -> Res.string.seuil_bonus_dom
            ChampAffichage.Seuil.ENCOMBREMENT -> Res.string.seuil_encombrement
            ChampAffichage.Seuil.FATIGUE -> Res.string.seuil_fatigue
                
            ChampAffichage.Beaute -> Res.string.aide_beaute_titre
            is ChampAffichage.Heure -> Res.string.heure_naissance
        }

        val titre = if (champ is ChampAffichage.Heure) champ.heure.label else stringResource(titreRes)
        
        if (champ is ChampAffichage.Heure) {
            return AideCaracteristique(titre, "")
        }

        val elementSearch = if (titre == "ODO-GOÛT") "ODORAT-GOÛT" else titre
        
        val lower = elementSearch.lowercase()
        val normalized = lower.replace("'", "’")
        val aideCsv = helpTexts[normalized] ?: helpTexts[lower]

        val description = aideCsv ?: stringResource(Res.string.aide_generique_desc)

        return AideCaracteristique(titre, description)
    }
}
