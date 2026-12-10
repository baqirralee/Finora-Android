package com.finora.app.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.finora.app.domain.model.AppAccent
import com.finora.app.domain.model.AppThemeConfig
import com.finora.app.domain.model.ThemeMode

private val EmeraldLight = lightColorScheme(
    primary = Color(0xFF047857),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF065F46),
    background = Color(0xFFF6F9F8),
    surface = Color.White,
    surfaceVariant = Color(0xFFEBF1EF),
    outlineVariant = Color(0xFFD5E2DD),
    onBackground = Color(0xFF0B1613),
    onSurface = Color(0xFF0B1613),
    onSurfaceVariant = Color(0xFF4B635B),
    error = Color(0xFFDC2626),
)

private val EmeraldDark = darkColorScheme(
    primary = Color(0xFF10B981),
    onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF047857),
    background = Color(0xFF07110E),
    surface = Color(0xFF0E1B17),
    surfaceVariant = Color(0xFF162822),
    outlineVariant = Color(0xFF213A31),
    onBackground = Color(0xFFF1F5F3),
    onSurface = Color(0xFFF1F5F3),
    onSurfaceVariant = Color(0xFF94ABA2),
    error = Color(0xFFF87171),
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0F172A),
    background = Color(0xFFF4F7FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8EEF6),
    outlineVariant = Color(0xFFD0DCEB),
    onBackground = Color(0xFF0A1120),
    onSurface = Color(0xFF0A1120),
    onSurfaceVariant = Color(0xFF475569),
    error = Color(0xFFDC2626),
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF1D4ED8),
    background = Color(0xFF060B16),
    surface = Color(0xFF0D1526),
    surfaceVariant = Color(0xFF15213A),
    outlineVariant = Color(0xFF1F3052),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = Color(0xFFF87171),
)

private val GoldLight = lightColorScheme(
    primary = Color(0xFFB45309),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = Color(0xFF1C1917),
    background = Color(0xFFFAF8F5),
    surface = Color.White,
    surfaceVariant = Color(0xFFF1ECE4),
    outlineVariant = Color(0xFFE0D7CA),
    onBackground = Color(0xFF181410),
    onSurface = Color(0xFF181410),
    onSurfaceVariant = Color(0xFF6B5E51),
    error = Color(0xFFDC2626),
)

private val GoldDark = darkColorScheme(
    primary = Color(0xFFD97706),
    onPrimary = Color(0xFF1C1206),
    primaryContainer = Color(0xFF78350F),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = Color(0xFF92400E),
    background = Color(0xFF09090B),
    surface = Color(0xFF131317),
    surfaceVariant = Color(0xFF1D1D24),
    outlineVariant = Color(0xFF2C2C35),
    onBackground = Color(0xFFFAFAFA),
    onSurface = Color(0xFFFAFAFA),
    onSurfaceVariant = Color(0xFFA1A1AA),
    error = Color(0xFFF87171),
)

@Composable
fun FinoraTheme(
    config: AppThemeConfig = AppThemeConfig(),
    content: @Composable () -> Unit,
) {
    val isDark = when (config.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when (config.accent) {
        AppAccent.EMERALD -> if (isDark) EmeraldDark else EmeraldLight
        AppAccent.OCEAN_BLUE -> if (isDark) OceanDark else OceanLight
        AppAccent.MIDNIGHT_GOLD -> if (isDark) GoldDark else GoldLight
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
