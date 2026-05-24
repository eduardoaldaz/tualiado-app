package com.tualiado.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

private val TualiadoColorScheme = lightColorScheme(
    primary          = TealPrimary,
    onPrimary        = SurfaceWhite,
    primaryContainer = TealLight,
    secondary        = AmberSecondary,
    onSecondary      = CarbonText,
    background       = AppBackground,
    onBackground     = CarbonText,
    surface          = SurfaceWhite,
    onSurface        = CarbonText,
    surfaceVariant   = AppBackground,
    onSurfaceVariant = TextSecondary,
    outline          = DividerGray,
    error            = ErrorRed,
    onError          = SurfaceWhite,
)

@Composable
fun TualiadoTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowInsetsControllerCompat(window, view)
            controller.isAppearanceLightStatusBars = false
            // Color de status bar via background drawable para evitar la API deprecated
            window.decorView.setBackgroundColor(TealPrimary.toArgb())
        }
    }

    MaterialTheme(
        colorScheme = TualiadoColorScheme,
        typography  = TualiadoTypography,
        content     = content,
    )
}
