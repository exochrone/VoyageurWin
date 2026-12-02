package com.jb.voyageur.core.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import voyageur.shared.generated.resources.Res

class AideRepository {
    private val _helpTexts = MutableStateFlow<Map<String, String>>(emptyMap())
    val helpTexts: StateFlow<Map<String, String>> = _helpTexts.asStateFlow()

    suspend fun loadHelpTexts() {
        try {
            val bytes = Res.readBytes("files/textes_aide.csv")
            val content = bytes.decodeToString()
            val newMap = mutableMapOf<String, String>()
            content.lineSequence().forEach { line ->
                if (line.isBlank()) return@forEach
                val parts = line.split(";")
                if (parts.size >= 3) {
                    val element = parts[1].trim()
                    val text = parts[2].trim().removeSurrounding("\"")
                    newMap[element.lowercase()] = text
                }
            }
            _helpTexts.value = newMap
            println("AideRepository: ${newMap.size} textes d'aide chargés.")
        } catch (e: Exception) {
            println("AideRepository: Erreur lors du chargement - ${e.message}")
        }
    }

    fun getHelpText(element: String): String? {
        val lower = element.lowercase()
        val normalized = lower.replace("'", "’")
        return _helpTexts.value[normalized] ?: _helpTexts.value[lower]
    }
}
