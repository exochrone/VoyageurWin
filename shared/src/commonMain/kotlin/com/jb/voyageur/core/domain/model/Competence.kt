package com.jb.voyageur.core.domain.model

data class Competence(
    val nom: String,
    val famille: FamilleCompetence,
    val appartientAuTronc: String? = null // nom du tronc, null si indépendante
) {
    val niveauBase: Int get() = famille.base
}

enum class FamilleCompetence(val base: Int) {
    GENERALE(-4),
    PARTICULIERE(-8),
    COMBAT_MELEE(-6),
    TIR_LANCER(-8),
    SPECIALISEE(-11),
    CONNAISSANCE(-11),
    DRACONIC(-11)
}
