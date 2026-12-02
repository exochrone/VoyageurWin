package com.jb.voyageur.core.domain.usecase

import com.jb.voyageur.core.domain.model.Voyageur
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SerializerVoyageurUseCase {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    operator fun invoke(voyageur: Voyageur): String {
        return json.encodeToString(voyageur)
    }
}
