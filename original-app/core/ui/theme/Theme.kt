package com.jb.voyageur.core.ui.theme

import android.net.Uri
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.jb.voyageur.R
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
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun VoyageurTheme(
    windowSizeClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    backgroundImageUri: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    
    val (scaleFactor, margins) = when (windowSizeClass) {
        WindowWidthSizeClass.Expanded -> 1.45f to VoyageurMargins(horizontal = 48.dp, vertical = 32.dp)
        WindowWidthSizeClass.Medium -> 1.25f to VoyageurMargins(horizontal = 32.dp, vertical = 24.dp)
        else -> 1.0f to VoyageurMargins(horizontal = 0.dp, vertical = 0.dp)
    }

    val currentDensity = LocalDensity.current
    val customDensity = Density(
        density = currentDensity.density * scaleFactor,
        fontScale = currentDensity.fontScale * scaleFactor
    )

    var colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    // On rend le fond transparent pour voir l'image
    colorScheme = colorScheme.copy(
        background = Color.Transparent,
        surface = colorScheme.surface.copy(alpha = 0.7f),
        surfaceVariant = colorScheme.surfaceVariant.copy(alpha = 0.7f),
    )

    val backgroundModel = remember(backgroundImageUri) { backgroundImageUri ?: R.drawable.fond }
    val uri = remember(backgroundImageUri) {
        backgroundImageUri?.let { Uri.parse(it) } ?: Uri.parse("android.resource://${context.packageName}/${R.drawable.fond}")
    }

    CompositionLocalProvider(
        LocalBackgroundImageUri provides uri,
        LocalDensity provides customDensity,
        LocalVoyageurMargins provides margins,
        LocalWindowWidthSizeClass provides windowSizeClass
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = backgroundModel,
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
