package com.jb.voyageur.core.ui.navigation

import org.jetbrains.compose.resources.StringResource
import voyageur.shared.generated.resources.*

sealed class NavItem(val route: String, val labelRes: StringResource) {
    data object Caracteristiques : NavItem("caracteristiques", Res.string.menu_caracteristiques)
    data object Competences : NavItem("competences", Res.string.menu_competences)
    data object Sorts : NavItem("sorts", Res.string.menu_sorts)
    data object Equipement : NavItem("equipement", Res.string.menu_equipement)
    data object Archetype : NavItem("archetype", Res.string.menu_archetype)
    data object Sauvegarde : NavItem("sauvegarde", Res.string.menu_sauvegarde)
    data object Aide : NavItem("aide", Res.string.menu_aide)
    data object Options : NavItem("options", Res.string.menu_options)
}
