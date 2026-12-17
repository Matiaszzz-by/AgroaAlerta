package com.example.proyectoapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AgroColorScheme = darkColorScheme(
    primary = AmarilloAgro,
    onPrimary = FondoOscuro,
    primaryContainer = SuperficieOscura,
    onPrimaryContainer = AmarilloAgro,
    secondary = AmarilloAgro,
    onSecondary = FondoOscuro,
    secondaryContainer = SuperficieOscura,
    onSecondaryContainer = AmarilloAgro,
    tertiary = AmarilloAgro,
    onTertiary = FondoOscuro,
    background = FondoOscuro,
    onBackground = TextoPrincipal,
    surface = FondoOscuro,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieOscura,
    onSurfaceVariant = TextoSecundario,
    surfaceContainer = FondoOscuro,
    outline = TextoSecundario,
    outlineVariant = BordeOscuro,
    error = ErrorAgro,
    onError = FondoOscuro
)

@Composable
fun ProyectoAppTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = AgroColorScheme,
        typography = Typography,
        content = content
    )
}