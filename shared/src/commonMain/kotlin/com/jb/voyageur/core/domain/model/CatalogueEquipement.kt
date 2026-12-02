package com.jb.voyageur.core.domain.model

import voyageur.shared.generated.resources.Res

data class CategorieEquipement(
    val nom: String,
    val objets: List<ObjetEquipement>
)

object CatalogueEquipement {

    private var _categories: List<CategorieEquipement>? = null

    suspend fun charger(): List<CategorieEquipement> {
        return _categories ?: parse().also { _categories = it }
    }

    private suspend fun parse(): List<CategorieEquipement> {
        val bytes = Res.readBytes("files/equipement.csv")
        val content = bytes.decodeToString()
        val lignes = content.lineSequence()

        val objetsParCategorie = mutableMapOf<String, MutableList<ObjetEquipement>>()
        val ordreCategories = mutableListOf<String>()

        lignes.forEach { ligneRaw ->
            val ligne = ligneRaw.trim().removePrefix("\uFEFF")
            if (ligne.isBlank()) return@forEach
            
            val parts = ligne.split(";")
            if (parts.size >= 4) {
                val categorie = parts[0].trim()
                val nom = parts[1].trim()
                
                if (categorie.equals("catégorie", ignoreCase = true) || 
                    nom.equals("nom_objet", ignoreCase = true) || 
                    nom.equals("nom complet", ignoreCase = true)) {
                    return@forEach
                }

                val enc = parts[2].trim().replace(",", ".").toFloatOrNull() ?: 0f
                val prix = parts[3].trim().toIntOrNull() ?: 0
                
                val key = objetsParCategorie.keys.find { it.equals(categorie, ignoreCase = true) } ?: categorie
                
                if (!objetsParCategorie.containsKey(key)) {
                    objetsParCategorie[key] = mutableListOf()
                    ordreCategories.add(key)
                }
                objetsParCategorie[key]?.add(ObjetEquipement(nom, enc, prix))
            }
        }

        return ordreCategories.map { nomCat ->
            CategorieEquipement(nomCat, objetsParCategorie[nomCat] ?: emptyList())
        }
    }
}
