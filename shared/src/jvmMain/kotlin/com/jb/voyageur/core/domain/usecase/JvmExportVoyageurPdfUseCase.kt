package com.jb.voyageur.core.domain.usecase

import com.itextpdf.text.pdf.*
import com.jb.voyageur.core.domain.model.*
import com.jb.voyageur.core.domain.repository.VoyageurRepository
import com.jb.voyageur.core.ui.util.FormatPhysique
import java.io.ByteArrayOutputStream
import voyageur.shared.generated.resources.Res

class JvmExportVoyageurPdfUseCase(
    private val voyageurRepository: VoyageurRepository
) : ExportVoyageurPdfUseCase {
    override suspend fun invoke(voyageurId: Long): ByteArray? {
        val voyageur = voyageurRepository.charger(voyageurId) ?: return null
        val caracs = voyageur.caracteristiques

        return try {
            val pdfTemplateBytes = Res.readBytes("files/fiche.pdf")
            val reader = PdfReader(pdfTemplateBytes)
            
            val catalog = reader.catalog
            if (catalog.get(PdfName.ACROFORM) == null) {
                val acroForm = PdfDictionary()
                val fields = PdfArray()
                for (i in 1..reader.numberOfPages) {
                    val pageDict = reader.getPageN(i)
                    val annots = pageDict.getAsArray(PdfName.ANNOTS)
                    if (annots != null) {
                        for (j in 0 until annots.size()) {
                            val annot = annots.getAsDict(j)
                            if (PdfName.WIDGET == annot.getAsName(PdfName.SUBTYPE)) {
                                if (annot.get(PdfName.T) != null) {
                                    fields.add(annots.getAsIndirectObject(j))
                                }
                            }
                        }
                    }
                }
                acroForm.put(PdfName.FIELDS, fields)
                catalog.put(PdfName.ACROFORM, acroForm)
                reader.consolidateNamedDestinations()
            }

            val outputStream = ByteArrayOutputStream()
            val stamper = PdfStamper(reader, outputStream)
            val form = stamper.acroFields

            form.setField("Text16", voyageur.nom)
            form.setField("1", voyageur.age?.toString() ?: "")
            form.setField("2", if (voyageur.sexe == Sexe.HOMME) "H" else "F")
            form.setField("3", voyageur.tailleCm?.let { FormatPhysique.formatTailleCm(it) } ?: "")
            form.setField("4", voyageur.poidsKg?.let { FormatPhysique.formatPoids(it) } ?: "")
            form.setField("5", voyageur.cheveux)
            form.setField("6", voyageur.yeux)
            form.setField("7", voyageur.beaute.toString())
            form.setField("8", voyageur.heureNaissance.label)
            val heureNum = (voyageur.heureNaissance.symbole - 'a' + 1).toString()
            form.setField("9", heureNum)

            val (signes1, signes2) = decouperSignesParticuliers(voyageur.signeParticulier)
            form.setField("10", signes1)
            form.setField("11", signes2)

            form.setField("12", caracs.taille.toString())
            form.setField("13", caracs.apparence.toString())
            form.setField("15", caracs.constitution.toString())
            form.setField("17", caracs.force.toString())
            form.setField("19", caracs.agilite.toString())
            form.setField("21", caracs.dexterite.toString())
            form.setField("23", caracs.vue.toString())
            form.setField("25", caracs.ouie.toString())
            form.setField("27", caracs.odoGout.toString())
            form.setField("29", caracs.volonte.toString())
            form.setField("31", caracs.intellect.toString())
            form.setField("33", caracs.empathie.toString())
            form.setField("35", caracs.reve.toString())
            form.setField("37", caracs.chance.toString())

            form.setField("39", caracs.melee.toString())
            form.setField("40", caracs.tir.toString())
            form.setField("41", caracs.lancer.toString())
            form.setField("42", caracs.derobee.toString())
            form.setField("43", caracs.pointsDeVie.toString())
            form.setField("44", caracs.endurance.toString())

            form.setField("145", caracs.sust.toString())
            form.setField("146", caracs.sc.toString())
            form.setField("147", "%.1f".format(caracs.encombrement))
            val bonusDom = caracs.bonusDom
            form.setField("148", if (bonusDom > 0) "+$bonusDom" else bonusDom.toString())

            fun comp(nom: String) = niveauCompetence(nom, voyageur)

            form.setField("45", comp("Bricolage"))
            form.setField("49", comp("Chant"))
            form.setField("53", comp("Course"))
            form.setField("57", comp("Cuisine"))
            form.setField("61", comp("Danse"))
            form.setField("65", comp("Dessin"))
            form.setField("69", comp("Discrétion"))
            form.setField("73", comp("Escalade"))
            form.setField("77", comp("Saut"))
            form.setField("81", comp("Séduction"))
            form.setField("85", comp("Vigilance"))

            form.setField("47", comp("Charpenterie"))
            form.setField("51", comp("Comédie"))
            form.setField("55", comp("Commerce"))
            form.setField("59", comp("Équitation"))
            form.setField("63", comp("Maçonnerie"))
            form.setField("67", comp("Musique"))
            form.setField("71", comp("Pickpocket"))
            form.setField("75", comp("Survie en cité"))
            form.setField("79", comp("Survie en extérieur"))
            form.setField("83", comp("Survie en désert"))
            form.setField("87", comp("Survie en forêt"))
            form.setField("89", comp("Survie en glaces"))
            form.setField("91", comp("Survie en marais"))
            form.setField("93", comp("Survie en montagne"))
            form.setField("95", comp("Survie en sous-sol"))
            form.setField("97", comp("Travestissement"))

            form.setField("99",  comp("Acrobatie"))
            form.setField("101", comp("Chirurgie"))
            form.setField("103", comp("Jeu"))
            form.setField("105", comp("Jonglerie"))
            form.setField("107", comp("Maroquinerie"))
            form.setField("109", comp("Métallurgie"))
            form.setField("111", comp("Natation"))
            form.setField("113", comp("Navigation"))
            form.setField("115", comp("Orfèvrerie"))
            form.setField("117", comp("Serrurerie"))

            form.setField("119", comp("Alchimie"))
            form.setField("121", comp("Astrologie"))
            form.setField("123", comp("Botanique"))
            form.setField("125", comp("Écriture"))
            form.setField("127", comp("Légendes"))
            form.setField("129", comp("Médecine"))
            form.setField("131", comp("Zoologie"))

            // ── Draconic ─────────────────────────────────────────────
            fun draconic(niveau: Int) = when {
                niveau == -11 -> ""
                niveau > 0    -> "+$niveau"
                else          -> niveau.toString()
            }
            form.setField("133", draconic(voyageur.draconic.oniros))
            form.setField("139", draconic(voyageur.draconic.hypnos))
            form.setField("136", draconic(voyageur.draconic.narcos))
            form.setField("142", draconic(voyageur.draconic.thanatos))

            // ── Tronc Corps ──────────────────────────────────────────
            fun troncNiveau(tronc: Tronc, nom: String): String {
                val n = tronc.niveauPour(nom)
                return if (n == tronc.niveauBase) "" else if (n > 0) "+$n" else n.toString()
            }

            form.setField("178", troncNiveau(voyageur.troncCorps, "Corps à corps"))
            form.setField("182", troncNiveau(voyageur.troncCorps, "Dague de mêlée"))
            form.setField("186", troncNiveau(voyageur.troncCorps, "Esquive"))

            val meilleures = meilleuresCompetencesCombat(voyageur)
            val champNoms   = listOf("174", "175", "176", "177")
            val champNiveaux = listOf("190", "194", "198", "202")
            meilleures.forEachIndexed { index, (nomAffiche, niveauAffiche) ->
                form.setField(champNoms[index], nomAffiche)
                form.setField(champNiveaux[index], niveauAffiche)
            }

            // ── Compétences personnalisées (hors combat) ─────────────
            val customCompetences = voyageur.competences.filterKeys { key ->
                key.startsWith("CUSTOM:") && 
                !key.startsWith("CUSTOM:COMBAT_MELEE:") && 
                !key.startsWith("CUSTOM:TIR_LANCER:")
            }
            val customFields = listOf("150", "153", "156", "159", "162", "165", "168", "171")
            
            customCompetences.entries.take(customFields.size).forEachIndexed { index, entry ->
                val parts = entry.key.split(":")
                if (parts.size >= 4) {
                    val familleName = parts[1]
                    val nom = parts.last()
                    val base = try { FamilleCompetence.valueOf(familleName).base } catch(e: Exception) { -4 }
                    val niveau = entry.value
                    
                    val nameWithBase = "$nom ($base)"
                    val nameField = customFields[index]
                    val levelField = (nameField.toInt() + 1).toString()
                    
                    form.setField(nameField, nameWithBase)
                    if (niveau > base) {
                        form.setField(levelField, if (niveau > 0) "+$niveau" else niveau.toString())
                    }
                }
            }

            stamper.setFormFlattening(true)
            stamper.close()
            reader.close()

            val result = outputStream.toByteArray()
            outputStream.close()
            result
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun niveauCompetence(nom: String, voyageur: Voyageur): String {
        val comp   = CatalogueCompetences.toutes.find { it.nom == nom } ?: return ""
        val niveau = voyageur.competences[nom] ?: comp.niveauBase
        if (niveau == comp.niveauBase) return ""
        return if (niveau > 0) "+$niveau" else niveau.toString()
    }

    private fun decouperSignesParticuliers(texte: String): Pair<String, String> {
        if (texte.length <= 60) return texte to ""
        val coupure = texte.lastIndexOf(' ', 60).takeIf { it > 0 } ?: 60
        return texte.substring(0, coupure).trim() to texte.substring(coupure).trim()
    }

    private fun meilleuresCompetencesCombat(voyageur: Voyageur): List<Pair<String, String>> {
        val exclues = setOf("Corps à corps", "Dague de mêlée", "Esquive")

        data class CombatSkill(val nom: String, val base: Int, val actuel: Int, val isCustom: Boolean = false)

        val candidates = mutableListOf<CombatSkill>()

        // 1. Tronc Armes (base -6)
        voyageur.troncArmes.membres.forEach { nom ->
            if (nom !in exclues) {
                candidates.add(CombatSkill(nom, -6, voyageur.troncArmes.niveauPour(nom)))
            }
        }

        // 2. Indépendantes catalogue
        CatalogueCompetences.parFamille[FamilleCompetence.COMBAT_MELEE]
            ?.filter { it.appartientAuTronc == null && it.nom !in exclues }
            ?.forEach { comp ->
                candidates.add(CombatSkill(comp.nom, comp.niveauBase, voyageur.competences[comp.nom] ?: comp.niveauBase))
            }

        // 3. Tir et Lancer catalogue
        CatalogueCompetences.parFamille[FamilleCompetence.TIR_LANCER]
            ?.forEach { comp ->
                candidates.add(CombatSkill(comp.nom, comp.niveauBase, voyageur.competences[comp.nom] ?: comp.niveauBase))
            }

        // 4. Custom Combat & Tir/Lancer
        voyageur.competences.filterKeys { it.startsWith("CUSTOM:COMBAT_MELEE:") || it.startsWith("CUSTOM:TIR_LANCER:") }
            .forEach { (key, niveau) ->
                val parts = key.split(":")
                val familleName = parts[1]
                val nom = parts.last()
                val base = try { FamilleCompetence.valueOf(familleName).base } catch(e: Exception) { -6 }
                candidates.add(CombatSkill(nom, base, niveau, isCustom = true))
            }

        return candidates
            .sortedWith(compareByDescending<CombatSkill> { it.actuel }.thenBy { it.nom })
            .take(4)
            .map { skill ->
                val nomAffiche = if (skill.isCustom) "${skill.nom} (${skill.base})" else skill.nom
                val niveauAffiche = when {
                    skill.actuel == skill.base -> ""
                    skill.actuel > 0           -> "+${skill.actuel}"
                    else                       -> skill.actuel.toString()
                }
                nomAffiche to niveauAffiche
            }
    }
}
