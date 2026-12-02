package com.jb.voyageur.core.domain.model

import kotlinx.serialization.Serializable
import kotlin.math.ceil

@Serializable
data class Caracteristiques(
    val taille: Int = 10,
    val apparence: Int = 10,
    val constitution: Int = 10,
    val force: Int = 10,
    val agilite: Int = 10,
    val dexterite: Int = 10,
    val vue: Int = 10,
    val ouie: Int = 10,
    val odoGout: Int = 10,
    val volonte: Int = 10,
    val intellect: Int = 10,
    val empathie: Int = 10,
    val reve: Int = 10,
    val chance: Int = 10
)

val Caracteristiques.melee: Int get() = (force + agilite) / 2
val Caracteristiques.tir: Int get() = (vue + dexterite) / 2
val Caracteristiques.lancer: Int get() = (tir + force) / 2
val Caracteristiques.derobee: Int get() = (agilite + (21 - taille)) / 2
val Caracteristiques.pointsDeVie: Int get() = ceil((taille + constitution) / 2.0).toInt()
val Caracteristiques.endurance: Int get() = maxOf(taille + constitution, pointsDeVie + volonte)
val Caracteristiques.seuilConstitution: Int get() = when (constitution) {
    in 6..8 -> 2; in 9..11 -> 3; in 12..14 -> 4; else -> 5
}
val Caracteristiques.sustentation: Int get() = when (taille) {
    in 6..9 -> 2; in 10..13 -> 3; else -> 4
}
val Caracteristiques.bonusDommages: Int get() = when ((taille + force) / 2) {
    in 6..7 -> -1; in 8..11 -> 0; in 12..13 -> 1; else -> 2
}
val Caracteristiques.encombrement: Float get() = (taille + force) / 2f
val Caracteristiques.sust: Int get() = sustentation
val Caracteristiques.sc: Int get() = seuilConstitution
val Caracteristiques.bonusDom: Int get() = bonusDommages

@Serializable
data class Fatigue(
    val pos1: Int, val pos2: Int, val pos3: Int,
    val pos4: Int, val pos5: Int, val pos6: Int
)

val Caracteristiques.fatigue: Fatigue get() {
    val e = endurance
    val c = e / 6
    val r = e % 6
    val p1 = c
    var p2 = c
    var p3 = c
    var p4 = c
    var p5 = c
    var p6 = c
    if (r >= 1) p6++
    if (r >= 2) p3++
    if (r >= 3) p5++
    if (r >= 4) p2++
    if (r >= 5) p4++
    return Fatigue(p1, p2, p3, p4, p5, p6)
}

val Caracteristiques.pointsTotal: Int get() =
    taille + apparence + constitution + force + agilite + dexterite +
    vue + ouie + odoGout + volonte + intellect + empathie + reve + chance
