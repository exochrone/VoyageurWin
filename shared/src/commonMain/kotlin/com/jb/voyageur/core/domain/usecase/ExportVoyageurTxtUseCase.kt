package com.jb.voyageur.core.domain.usecase

import com.jb.voyageur.core.domain.model.*
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.ui.util.FormatPhysique
import org.jetbrains.compose.resources.getString
import voyageur.shared.generated.resources.*

class ExportVoyageurTxtUseCase(
    private val voyageurRepository: VoyageurRepository
) {
    suspend operator fun invoke(voyageurId: Long): String? {
        val voyageur = voyageurRepository.charger(voyageurId) ?: return null
        return generateTxt(voyageur)
    }

    private fun formatVoieLabel(voieName: String): String {
        val name = voieName.lowercase().replaceFirstChar { it.uppercase() }
        val firstChar = name.firstOrNull()?.lowercaseChar() ?: ' '
        val prefix = if (firstChar in listOf('a', 'e', 'i', 'o', 'u', 'y', 'h')) "Voie d'" else "Voie de "
        return "$prefix$name"
    }

    private suspend fun generateTxt(v: Voyageur): String {
        val sb = StringBuilder()

        fun section(title: String) {
            sb.append("\n\n").append(title).append("\n")
            sb.append("=".repeat(title.length)).append("\n")
        }

        // 1. En-tête / Nom
        val nom = v.nom.ifBlank { "Voyageur sans nom" }
        sb.append("FICHE DE VOYAGEUR : ").append(nom).append("\n")

        // 2. CARACTÉRISTIQUES
        section("CARACTÉRISTIQUES")
        sb.append(String.format("%-25s  %s\n", "Sexe", if (v.sexe == Sexe.HOMME) "Homme" else "Femme"))
        sb.append(String.format("%-25s  %s\n", "Haut-rêvant", if (v.hautRevant) "Oui" else "Non"))
        sb.append(String.format("%-25s  %s\n", "Âge", v.age?.toString() ?: "—"))
        sb.append(String.format("%-25s  %s\n", "Taille", v.tailleCm?.let { FormatPhysique.formatTailleCm(it) } ?: "—"))
        sb.append(String.format("%-25s  %s\n", "Poids", v.poidsKg?.let { FormatPhysique.formatPoids(it) } ?: "—"))
        sb.append(String.format("%-25s  %s\n", "Cheveux", v.cheveux.ifBlank { "—" }))
        sb.append(String.format("%-25s  %s\n", "Yeux", v.yeux.ifBlank { "—" }))

        val beauteRes = when (v.beaute) {
            3 -> Res.string.beaute_3
            4 -> Res.string.beaute_4
            5 -> Res.string.beaute_5
            6 -> Res.string.beaute_6
            7 -> Res.string.beaute_7
            8 -> Res.string.beaute_8
            9 -> Res.string.beaute_9
            10 -> Res.string.beaute_10
            11 -> Res.string.beaute_11
            12 -> Res.string.beaute_12
            13 -> Res.string.beaute_13
            14 -> Res.string.beaute_14
            15 -> Res.string.beaute_15
            16 -> Res.string.beaute_16
            else -> null
        }
        val beauteDisplay = if (beauteRes != null) {
            val adj = getString(beauteRes).lowercase()
            "${v.beaute} ($adj)"
        } else {
            v.beaute.toString()
        }
        sb.append(String.format("%-25s  %s\n", "Beauté", beauteDisplay))

        sb.append(String.format("%-25s  %s\n", "Latéralité", if (v.lateralite == Lateralite.DROITIER) "Droitier" else "Gaucher"))
        sb.append(String.format("%-25s  %s\n", "Heure de naissance", v.heureNaissance.label))
        sb.append(String.format("%-25s  %s\n\n", "Signes particuliers", v.signeParticulier.ifBlank { "—" }))

        val caracs = v.caracteristiques
        val cList = listOf(
            "Taille" to caracs.taille,
            "Apparence" to caracs.apparence,
            "Constitution" to caracs.constitution,
            "Force" to caracs.force,
            "Agilité" to caracs.agilite,
            "Dextérité" to caracs.dexterite,
            "Vue" to caracs.vue,
            "Ouïe" to caracs.ouie,
            "Odo-Goût" to caracs.odoGout,
            "Volonté" to caracs.volonte,
            "Intellect" to caracs.intellect,
            "Empathie" to caracs.empathie,
            "Rêve" to caracs.reve,
            "Chance" to caracs.chance,
            "Mêlée" to caracs.melee,
            "Tir" to caracs.tir,
            "Lancer" to caracs.lancer,
            "Dérobée" to caracs.derobee
        )
        cList.forEach { (k, valNum) ->
            sb.append(String.format("%-25s  %d\n", k, valNum))
            if (k == "Chance") {
                sb.append("\n")
            }
        }

        val ptsRestantsCarac = v.pointsRestantsCaracteristiques
        if (ptsRestantsCarac > 0) {
            sb.append(String.format("%-25s  %d\n\n", "Points restants", ptsRestantsCarac))
        } else {
            sb.append("\n")
        }

        val bonusDomStr = if (caracs.bonusDommages > 0) "+${caracs.bonusDommages}" else caracs.bonusDommages.toString()
        val secList = listOf(
            "Vie" to caracs.pointsDeVie.toString(),
            "Endurance" to caracs.endurance.toString(),
            "SUST" to caracs.sustentation.toString(),
            "SC" to caracs.seuilConstitution.toString(),
            "Encombrement" to "%.1f".format(caracs.encombrement).replace('.', ','),
            "+Dom" to bonusDomStr
        )
        secList.forEach { (k, valStr) ->
            sb.append(String.format("%-25s  %s\n", k, valStr))
        }

        // 3. COMPÉTENCES
        section("COMPÉTENCES")
        FamilleCompetence.entries.forEach { famille ->
            if (famille == FamilleCompetence.DRACONIC && !v.hautRevant) return@forEach

            val compList = CatalogueCompetences.parFamille[famille] ?: emptyList()
            val isCombatOrTir = famille == FamilleCompetence.COMBAT_MELEE || famille == FamilleCompetence.TIR_LANCER

            val linesToPrint = mutableListOf<Pair<String, String>>()

            if (famille == FamilleCompetence.COMBAT_MELEE) {
                v.troncCorps.membres.forEach { nomMembre ->
                    val n = v.troncCorps.niveauPour(nomMembre)
                    if (n > v.troncCorps.niveauBase) {
                        val nivStr = if (n > 0) "+$n" else n.toString()
                        linesToPrint.add(nomMembre to nivStr)
                    }
                }
                v.troncArmes.membres.forEach { nomMembre ->
                    val n = v.troncArmes.niveauPour(nomMembre)
                    if (n > v.troncArmes.niveauBase) {
                        val nivStr = if (n > 0) "+$n" else n.toString()
                        linesToPrint.add(nomMembre to nivStr)
                    }
                }
            }

            if (famille == FamilleCompetence.DRACONIC) {
                VoieDraconic.entries.forEach { voie ->
                    val n = v.draconic.niveau(voie)
                    val nivStr = if (n > famille.base) {
                        if (n > 0) "+$n" else n.toString()
                    } else {
                        famille.base.toString()
                    }
                    linesToPrint.add(voie.name.lowercase().replaceFirstChar { it.uppercase() } to nivStr)
                }
            } else {
                compList.forEach { comp ->
                    val niveau = v.competences[comp.nom] ?: comp.niveauBase
                    if (!isCombatOrTir || niveau > comp.niveauBase) {
                        val nivStr = if (niveau > comp.niveauBase) {
                            if (niveau > 0) "+$niveau" else niveau.toString()
                        } else {
                            comp.niveauBase.toString()
                        }
                        linesToPrint.add(comp.nom to nivStr)
                    }
                }
            }

            // Custom competences for this family
            val customComps = v.competences.filterKeys { it.startsWith("CUSTOM:${famille.name}:") }
            customComps.forEach { (key, niveau) ->
                val nom = key.split(":").last()
                if (!isCombatOrTir || niveau > famille.base) {
                    val nivStr = if (niveau > famille.base) {
                        if (niveau > 0) "+$niveau" else niveau.toString()
                    } else {
                        famille.base.toString()
                    }
                    linesToPrint.add("$nom (Personnalisée)" to nivStr)
                }
            }

            if (!isCombatOrTir || linesToPrint.isNotEmpty()) {
                val familleNom = when(famille) {
                    FamilleCompetence.GENERALE -> "Générales"
                    FamilleCompetence.PARTICULIERE -> "Particulières"
                    FamilleCompetence.COMBAT_MELEE -> "Combat Mêlée"
                    FamilleCompetence.TIR_LANCER -> "Tir & Lancer"
                    FamilleCompetence.SPECIALISEE -> "Spécialisées"
                    FamilleCompetence.CONNAISSANCE -> "Connaissances"
                    FamilleCompetence.DRACONIC -> "Draconic"
                }
                sb.append("\n[$familleNom]\n")
                linesToPrint.forEach { (nomComp, nivStr) ->
                    sb.append(String.format("  %-30s  %s\n", nomComp, nivStr))
                }
            }
        }

        val ptsRestantsComp = v.calculerPointsRestantsCompetences()
        if (ptsRestantsComp > 0) {
            sb.append(String.format("%-30s  %d\n", "Points restants", ptsRestantsComp))
        }

        // 4. SORTS (si haut-rêvant)
        if (v.hautRevant) {
            section("SORTS")
            if (v.sorts.isEmpty()) {
                sb.append("Aucun sort connu.\n")
            } else {
                val sortsParVoie = v.sorts.groupBy { it.voie }
                VoieDraconic.entries.forEach { voie ->
                    val sortsVoie = sortsParVoie[voie] ?: emptyList()
                    if (sortsVoie.isNotEmpty()) {
                        sb.append("\n${formatVoieLabel(voie.name)} :\n")
                        sortsVoie.forEach { sort ->
                            sb.append(String.format("  - %s (Coût : %d pts)\n", sort.nom, sort.coutPaye))
                        }
                    }
                }
            }
        }

        // 5. ÉQUIPEMENT
        section("ÉQUIPEMENT")
        if (v.equipement.isEmpty()) {
            sb.append("Aucun objet possédé.\n")
        } else {
            sb.append(String.format("  %-35s  %-8s  %-12s  %-12s\n", "Objet", "Quantité", "Prix", "Encombrement"))
            sb.append("  " + "-".repeat(75) + "\n")
            var totalPrix = 0
            var totalEnc = 0f
            v.equipement.forEach { obj ->
                totalPrix += obj.prixTotal
                totalEnc += obj.encombrementTotal
                val prixStr = "${obj.prixTotal} d."
                sb.append(String.format("  %-35s  %-8d  %-12s  %.1f\n", obj.nom, obj.quantite, prixStr, obj.encombrementTotal))
            }
            sb.append("  " + "-".repeat(75) + "\n")
            sb.append(String.format("Fortune : %d d. (Total dépensé : %d d.)\n", v.fortune, totalPrix))
            val encPorte = "%.1f".format(totalEnc).replace('.', ',')
            val encMax = "%.1f".format(caracs.encombrement).replace('.', ',')
            sb.append(String.format("Encombrement : %s / %s\n", encPorte, encMax))
        }

        // 6. ARCHÉTYPE
        section("ARCHÉTYPE")
        if (v.archetype.niveaux.isEmpty()) {
            sb.append("Aucun niveau d'archétype attribué.\n")
        } else {
            v.archetype.niveaux.entries.sortedByDescending { it.value }.forEach { (nomComp, niv) ->
                val nomAffiche = if (nomComp.startsWith("CUSTOM:")) nomComp.substringAfterLast(":") else nomComp
                sb.append(String.format("%-30s  +%d\n", nomAffiche, niv))
            }
        }

        val restantsArchetype = v.archetype.calculerQuantitesRestantes()
            .filter { it.value > 0 }
            .toSortedMap()

        if (restantsArchetype.isNotEmpty()) {
            val parts = restantsArchetype.map { (niveau, count) ->
                val nivStr = if (niveau > 0) "+$niveau" else niveau.toString()
                val motNiveau = if (count == 1) "niveau" else "niveaux"
                "$count $motNiveau $nivStr"
            }
            sb.append("Reste : ").append(parts.joinToString(", ")).append(".\n")
        }

        return sb.toString()
    }
}
