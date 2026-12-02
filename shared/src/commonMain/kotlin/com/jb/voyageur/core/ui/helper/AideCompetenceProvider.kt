package com.jb.voyageur.core.ui.helper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.jb.voyageur.core.data.AideRepository
import org.jetbrains.compose.resources.stringResource
import voyageur.shared.generated.resources.Res
import voyageur.shared.generated.resources.aide_competence_generique

data class AideCompetence(
    val titre: String,
    val description: String
)

class AideCompetenceProvider(
    private val aideRepository: AideRepository
) {
    @Composable
    fun pour(nom: String): AideCompetence {
        val helpTexts by aideRepository.helpTexts.collectAsState()

        val lower = nom.lowercase()
        val normalized = lower.replace("'", "’")
        
        val aideCsv = helpTexts[normalized] ?: helpTexts[lower]
            ?: helpTexts["voie d’$lower"] ?: helpTexts["voie d’$normalized"]
            ?: helpTexts["voie de $lower"]

        val description = aideCsv ?: stringResource(Res.string.aide_competence_generique)
        return AideCompetence(nom, description)
    }
}
