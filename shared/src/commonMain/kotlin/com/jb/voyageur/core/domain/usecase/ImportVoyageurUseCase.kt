package com.jb.voyageur.core.domain.usecase

import com.jb.voyageur.core.domain.model.Voyageur
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import kotlinx.serialization.json.Json

class ImportVoyageurUseCase(
    private val voyageurRepository: VoyageurRepository
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend operator fun invoke(jsonString: String): Long {
        val voyageur = json.decodeFromString<Voyageur>(jsonString)
        // Ensure ID is reset to 0 to trigger a new ID generation
        val voyageurToSave = voyageur.copy(id = 0)
        return voyageurRepository.creer(voyageurToSave)
    }
}
