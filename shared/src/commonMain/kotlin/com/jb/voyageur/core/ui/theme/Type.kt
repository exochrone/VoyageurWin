package com.jb.voyageur.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import voyageur.shared.generated.resources.Res
import voyageur.shared.generated.resources.heures_draconiques
import voyageur.shared.generated.resources.luminari

@Composable
fun getLuminariFontFamily() = FontFamily(
    Font(Res.font.luminari)
)

@Composable
fun getHeuresDraconiquesFontFamily() = FontFamily(
    Font(Res.font.heures_draconiques, FontWeight.Normal)
)

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)
