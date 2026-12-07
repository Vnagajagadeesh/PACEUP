package com.jd.fitness.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.jd.fitness.data.preferences.AccentColor
import com.jd.fitness.data.preferences.ThemeMode

@Immutable
data class CadenceExtraColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val cardBackground: Color,
    val cardBorder: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val success: Color = StatusSuccess,
    val warning: Color = StatusWarning,
    val error: Color = StatusError,
    val info: Color = StatusInfo
)

val LocalCadenceColors = staticCompositionLocalOf {
    CadenceExtraColors(
        isDark = true,
        isAmoled = false,
        cardBackground = DarkCardSurface,
        cardBorder = DarkBorder,
        textMuted = DarkTextSecondary,
        textSubtle = DarkTextSubtle
    )
}

private fun resolveAccentPair(accentColor: AccentColor, isDark: Boolean): Pair<Color, Color> {
    return when (accentColor) {
        AccentColor.COBALT -> if (isDark) CobaltPrimaryDark to CobaltSecondary else CobaltPrimaryLight to CobaltSecondary
        AccentColor.EMERALD -> if (isDark) EmeraldPrimaryDark to EmeraldSecondary else EmeraldPrimaryLight to EmeraldSecondary
        AccentColor.VIOLET -> if (isDark) VioletPrimaryDark to VioletSecondary else VioletPrimaryLight to VioletSecondary
        AccentColor.AMBER -> if (isDark) AmberPrimaryDark to AmberSecondary else AmberPrimaryLight to AmberSecondary
        AccentColor.CORAL -> if (isDark) CoralPrimaryDark to CoralSecondary else CoralPrimaryLight to CoralSecondary
        AccentColor.DYNAMIC -> if (isDark) CobaltPrimaryDark to CobaltSecondary else CobaltPrimaryLight to CobaltSecondary
    }
}

private fun buildColorScheme(
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: AccentColor,
    dynamicScheme: ColorScheme?
): ColorScheme {
    if (dynamicScheme != null) {
        return if (isAmoled) {
            dynamicScheme.copy(
                background = AmoledBackground,
                surface = AmoledCardSurface,
                surfaceVariant = AmoledSurfaceVariant,
                outline = AmoledBorder
            )
        } else {
            dynamicScheme
        }
    }

    val (primary, secondary) = resolveAccentPair(accentColor, isDark)
    return if (!isDark) {
        lightColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = StatusSuccess,
            background = LightBackground,
            surface = LightCardSurface,
            surfaceVariant = LightSurfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onTertiary = Color.White,
            onBackground = LightTextPrimary,
            onSurface = LightTextPrimary,
            onSurfaceVariant = LightTextSecondary,
            outline = LightBorder,
            error = StatusError,
            onError = Color.White
        )
    } else if (isAmoled) {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = StatusSuccess,
            background = AmoledBackground,
            surface = AmoledCardSurface,
            surfaceVariant = AmoledSurfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onTertiary = Color.Black,
            onBackground = DarkTextPrimary,
            onSurface = DarkTextPrimary,
            onSurfaceVariant = DarkTextSecondary,
            outline = AmoledBorder,
            error = StatusError,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = StatusSuccess,
            background = DarkBackground,
            surface = DarkCardSurface,
            surfaceVariant = DarkSurfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onTertiary = Color.Black,
            onBackground = DarkTextPrimary,
            onSurface = DarkTextPrimary,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkBorder,
            error = StatusError,
            onError = Color.White
        )
    }
}

@Composable
fun FitnessTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColor: AccentColor = AccentColor.COBALT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == ThemeMode.AMOLED

    val context = LocalContext.current
    val dynamicScheme = if (accentColor == AccentColor.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

    val colorScheme = buildColorScheme(
        isDark = isDark,
        isAmoled = isAmoled,
        accentColor = accentColor,
        dynamicScheme = dynamicScheme
    )

    val extraColors = CadenceExtraColors(
        isDark = isDark,
        isAmoled = isAmoled,
        cardBackground = colorScheme.surface,
        cardBorder = colorScheme.outline,
        textMuted = colorScheme.onSurfaceVariant,
        textSubtle = if (isDark) DarkTextSubtle else LightTextSubtle
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalCadenceColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
