package com.jb.voyageur.core.domain.repository

import com.jb.voyageur.core.domain.model.Sort
import com.jb.voyageur.core.domain.model.VoieDraconic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import voyageur.shared.generated.resources.Res

class SortRepository {
    private val cache = mutableMapOf<VoieDraconic, List<Sort>>()
    
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    suspend fun preload() {
        if (_isReady.value) return
        VoieDraconic.entries.forEach { voie ->
            cache[voie] = try {
                val fileName = "files/${voie.name.lowercase()}.txt"
                val bytes = Res.readBytes(fileName)
                val content = bytes.decodeToString()
                content.lineSequence()
                    .filter { it.isNotBlank() && !it.startsWith(";") }
                    .map { parseLine(it, voie) }
                    .toList()
            } catch (e: Exception) {
                emptyList()
            }
        }
        _isReady.value = true
    }

    fun getSorts(voie: VoieDraconic): List<Sort> = cache[voie] ?: emptyList()
    fun getAllSorts(): List<Sort> = cache.values.flatten()

    private fun parseLine(line: String, voie: VoieDraconic): Sort {
        val rMatch = Regex("R-(\\d+)").find(line)
        val difficulte = rMatch?.groupValues?.get(1)?.toInt()
        
        return Sort(
            nom = line.substringBefore(" R-").substringBefore(" variable").trim(),
            difficulte = difficulte,
            voie = voie,
            description = line.trim()
        )
    }
}
