package com.jb.voyageur.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import org.jetbrains.compose.resources.painterResource
import voyageur.shared.generated.resources.Res
import voyageur.shared.generated.resources.fond
import com.jb.voyageur.core.ui.composable.LocalBackgroundImageUri

data class VoyageurMargins(
    val horizontal: Dp,
    val vertical: Dp
)

val LocalVoyageurMargins = staticCompositionLocalOf {
    VoyageurMargins(horizontal = 0.dp, vertical = 0.dp)
}

val LocalWindowWidthSizeClass = staticCompositionLocalOf {
    WindowWidthSizeClass.Compact
}

private val DarkColorScheme = darkColorScheme(
    primary = GrisClair,
    secondary = GrisFonce,
    tertiary = GrisClair
)

private val LightColorScheme = lightColorScheme(
    primary = DialogTextBrown,
    secondary = BeigeClair,
    tertiary = DialogTextBrown
)

@Composable
fun VoyageurTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    var colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    colorScheme = colorScheme.copy(
        background = Color.Transparent,
        surface = colorScheme.surface.copy(alpha = 0.7f),
        surfaceVariant = colorScheme.surfaceVariant.copy(alpha = 0.7f),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val width = maxWidth
        // Breakpoints standards : Compact < 600dp (Phones), Medium 600-840dp, Expanded > 840dp
        val windowSizeClass = when {
            width < 600.dp -> WindowWidthSizeClass.Compact
            else -> WindowWidthSizeClass.Expanded
        }

        CompositionLocalProvider(
            LocalBackgroundImageUri provides "default",
            LocalVoyageurMargins provides VoyageurMargins(horizontal = 0.dp, vertical = 0.dp),
            LocalWindowWidthSizeClass provides windowSizeClass
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                content = {
                    Box(modifier = Modifier.fillMaxSize()) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(Res.drawable.fond),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        content()
                    }
                }
            )
        }
    }
}
