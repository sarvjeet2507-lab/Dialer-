package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.model.DarkModeOption
import com.example.data.model.LiquidThemePalette
import com.example.data.model.UserThemeSettings

val LocalLiquidColors = staticCompositionLocalOf {
    buildLiquidTokens(LiquidThemePalette.GLACIER_AQUA, isDark = false, frostDepth = 0.72f)
}

@Composable
fun LiquidCallTheme(
    settings: UserThemeSettings = UserThemeSettings(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.darkMode) {
        DarkModeOption.SYSTEM -> systemDark
        DarkModeOption.LIGHT -> false
        DarkModeOption.DARK -> true
    }

    val tokens = buildLiquidTokens(
        palette = settings.palette,
        isDark = isDark,
        frostDepth = settings.frostDepth
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.onAccent,
            primaryContainer = tokens.accentContainer,
            secondary = tokens.accentSecondary,
            background = tokens.ambientTop,
            onBackground = tokens.textPrimary,
            surface = tokens.glassElevatedFill,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.glassFill,
            onSurfaceVariant = tokens.textSecondary,
            error = tokens.missedRed,
            outline = tokens.glassBorderTop
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.onAccent,
            primaryContainer = tokens.accentContainer,
            secondary = tokens.accentSecondary,
            background = tokens.ambientTop,
            onBackground = tokens.textPrimary,
            surface = Color.White,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.glassFill,
            onSurfaceVariant = tokens.textSecondary,
            error = tokens.missedRed,
            outline = tokens.glassBorderBottom
        )
    }

    CompositionLocalProvider(LocalLiquidColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LiquidTypography,
            content = content
        )
    }
}
