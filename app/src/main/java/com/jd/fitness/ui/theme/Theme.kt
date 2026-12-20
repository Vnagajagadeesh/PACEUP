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
import com.jd.fitness.ui.components.PaceUpThemePalette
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

fun colorSchemeForPalette(palette: PaceUpThemePalette): ColorScheme {
    val primary = Color(palette.primaryHex)
    val surface = Color(palette.surfaceHex)
    return when (palette) {
        PaceUpThemePalette.DARK -> darkColorScheme(
            primary = primary,
            background = surface,
            surface = Color(0xFF1E293B),
            onBackground = Color(0xFFF8FAFC),
            onSurface = Color(0xFFF8FAFC)
        )
        PaceUpThemePalette.AMOLED -> darkColorScheme(
            primary = primary,
            background = Color.Black,
            surface = Color(0xFF0A0A0A),
            onBackground = Color.White,
            onSurface = Color.White
        )
        else -> lightColorScheme(
            primary = primary,
            background = surface,
            surface = Color.White,
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A)
        )
    }
}

@Composable
fun FitnessTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColor: AccentColor = AccentColor.COBALT,
    themePalette: String = "LIGHT",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT, ThemeMode.LIGHT_MODERN, ThemeMode.MINIMALISTIC, ThemeMode.NATURE_WELLNESS -> false
        ThemeMode.DARK, ThemeMode.DARK_PREMIUM, ThemeMode.AMOLED, ThemeMode.AMOLED_BLACK,
        ThemeMode.VIBRANT_FITNESS, ThemeMode.ELEGANT_PREMIUM -> true
    }
    val isAmoled = themeMode == ThemeMode.AMOLED || themeMode == ThemeMode.AMOLED_BLACK

    val context = LocalContext.current
    val dynamicScheme = if (accentColor == AccentColor.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

    val selectedPalette = PaceUpThemePalette.entries.find {
        it.name.equals(themePalette, ignoreCase = true)
    }
    val colorScheme = if (selectedPalette != null && selectedPalette != PaceUpThemePalette.LIGHT) {
        colorSchemeForPalette(selectedPalette)
    } else if (dynamicScheme != null) {
        buildColorScheme(isDark = isDark, isAmoled = isAmoled, accentColor = accentColor, dynamicScheme = dynamicScheme)
    } else {
        when (themeMode) {
            ThemeMode.MINIMALISTIC -> lightColorScheme(
                primary = Color(0xFF111827),
                secondary = Color(0xFF4B5563),
                tertiary = StatusSuccess,
                background = Color(0xFFFAFAFA),
                surface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFFF3F4F6),
                onPrimary = Color.White,
                onSecondary = Color.White,
                onBackground = Color(0xFF111827),
                onSurface = Color(0xFF111827),
                onSurfaceVariant = Color(0xFF6B7280),
                outline = Color(0xFFE5E7EB),
                error = StatusError,
                onError = Color.White
            )
            ThemeMode.NATURE_WELLNESS -> lightColorScheme(
                primary = Color(0xFF15803D),
                secondary = Color(0xFF0D9488),
                tertiary = Color(0xFF65A30D),
                background = Color(0xFFF4F7F4),
                surface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFFE8F0E8),
                onPrimary = Color.White,
                onSecondary = Color.White,
                onBackground = Color(0xFF142419),
                onSurface = Color(0xFF142419),
                onSurfaceVariant = Color(0xFF4B6352),
                outline = Color(0xFFD4E2D4),
                error = StatusError,
                onError = Color.White
            )
            ThemeMode.VIBRANT_FITNESS -> darkColorScheme(
                primary = Color(0xFFF43F5E),
                secondary = Color(0xFFFB923C),
                tertiary = StatusSuccess,
                background = Color(0xFF0F1117),
                surface = Color(0xFF181C26),
                surfaceVariant = Color(0xFF232836),
                onPrimary = Color.White,
                onSecondary = Color.Black,
                onBackground = Color(0xFFF8FAFC),
                onSurface = Color(0xFFF8FAFC),
                onSurfaceVariant = Color(0xFF9CA3AF),
                outline = Color(0xFF2E3446),
                error = StatusError,
                onError = Color.White
            )
            ThemeMode.ELEGANT_PREMIUM -> darkColorScheme(
                primary = Color(0xFFD4AF37),
                secondary = Color(0xFFA78BFA),
                tertiary = StatusSuccess,
                background = Color(0xFF0C0A14),
                surface = Color(0xFF161224),
                surfaceVariant = Color(0xFF211C35),
                onPrimary = Color(0xFF0C0A14),
                onSecondary = Color.White,
                onBackground = Color(0xFFF5F3FF),
                onSurface = Color(0xFFF5F3FF),
                onSurfaceVariant = Color(0xFFA79EC2),
                outline = Color(0xFF2E2747),
                error = StatusError,
                onError = Color.White
            )
            else -> buildColorScheme(
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor,
                dynamicScheme = null
            )
        }
    }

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
