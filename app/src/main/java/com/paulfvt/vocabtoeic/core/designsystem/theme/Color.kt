package com.paulfvt.vocabtoeic.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Palette « Papier & encre » (design-system/index.html) : fond papier, encre bleu nuit, laiton pour la streak.

internal val LightColors = lightColorScheme(
    primary = Color(0xFF1F3A5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4F0),
    onPrimaryContainer = Color(0xFF0E1B2E),
    secondary = Color(0xFFA87A2E),
    onSecondary = Color(0xFFFFFFFF),
    // Puces sélectionnées et éléments actifs : bleu nuit clair, pas de violet par défaut de Material.
    secondaryContainer = Color(0xFFDCE4F0),
    onSecondaryContainer = Color(0xFF0E1B2E),
    background = Color(0xFFF7F5F0),
    onBackground = Color(0xFF1B1F2A),
    surface = Color(0xFFF7F5F0),
    onSurface = Color(0xFF1B1F2A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEFEBE3),
    onSurfaceVariant = Color(0xFF5B6070),
    outline = Color(0xFFDAD5CB),
    outlineVariant = Color(0xFFE6E1D7),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFBE7E5),
    onErrorContainer = Color(0xFF8C1D18)
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB7DB),
    onPrimary = Color(0xFF0E1B2E),
    primaryContainer = Color(0xFF2B3F5C),
    onPrimaryContainer = Color(0xFFDCE4F0),
    secondary = Color(0xFFD9B068),
    onSecondary = Color(0xFF2A1E08),
    secondaryContainer = Color(0xFF2B3F5C),
    onSecondaryContainer = Color(0xFFDCE4F0),
    background = Color(0xFF121417),
    onBackground = Color(0xFFECE8E1),
    surface = Color(0xFF121417),
    onSurface = Color(0xFFECE8E1),
    surfaceContainerLowest = Color(0xFF1A1D22),
    surfaceContainer = Color(0xFF1A1D22),
    surfaceVariant = Color(0xFF23272E),
    onSurfaceVariant = Color(0xFFA3A7B0),
    outline = Color(0xFF33373F),
    outlineVariant = Color(0xFF2A2E35),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF3A1D1B),
    onErrorContainer = Color(0xFFF2B8B5)
)

// Couleurs absentes de Material 3 : réponse juste et streak.
@Immutable
data class VocabExtraColors(val success: Color, val successContainer: Color, val streak: Color)

internal val LightExtraColors = VocabExtraColors(
    success = Color(0xFF2E7D5B),
    successContainer = Color(0xFFE3F1EA),
    streak = Color(0xFFA87A2E)
)

internal val DarkExtraColors = VocabExtraColors(
    success = Color(0xFF6CC79A),
    successContainer = Color(0xFF173327),
    streak = Color(0xFFD9B068)
)

val LocalVocabExtraColors = staticCompositionLocalOf { LightExtraColors }
