package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DeadlineSemanticColors(
    val overdueBorder: Color,
    val overdueContainer: Color,
    val overdueOnContainer: Color,
    val dueSoonBorder: Color,
    val dueSoonContainer: Color,
    val dueSoonOnContainer: Color,
    val completedAccent: Color,
    val completedContainer: Color,
    val completedOnContainer: Color,
    val priorityLowBg: Color,
    val priorityLowFg: Color,
    val priorityMedBg: Color,
    val priorityMedFg: Color,
    val priorityHighBg: Color,
    val priorityHighFg: Color,
    val isDark: Boolean
)

private val LightSemanticColors = DeadlineSemanticColors(
    overdueBorder = OverdueBorderLight,
    overdueContainer = OverdueContainerLight,
    overdueOnContainer = OverdueOnContainerLight,
    dueSoonBorder = DueSoonBorderLight,
    dueSoonContainer = DueSoonContainerLight,
    dueSoonOnContainer = DueSoonOnContainerLight,
    completedAccent = CompletedAccentLight,
    completedContainer = CompletedContainerLight,
    completedOnContainer = CompletedOnContainerLight,
    priorityLowBg = PriorityLowBgLight,
    priorityLowFg = PriorityLowFgLight,
    priorityMedBg = PriorityMedBgLight,
    priorityMedFg = PriorityMedFgLight,
    priorityHighBg = PriorityHighBgLight,
    priorityHighFg = PriorityHighFgLight,
    isDark = false
)

private val DarkSemanticColors = DeadlineSemanticColors(
    overdueBorder = OverdueBorderDark,
    overdueContainer = OverdueContainerDark,
    overdueOnContainer = OverdueOnContainerDark,
    dueSoonBorder = DueSoonBorderDark,
    dueSoonContainer = DueSoonContainerDark,
    dueSoonOnContainer = DueSoonOnContainerDark,
    completedAccent = CompletedAccentDark,
    completedContainer = CompletedContainerDark,
    completedOnContainer = CompletedOnContainerDark,
    priorityLowBg = PriorityLowBgDark,
    priorityLowFg = PriorityLowFgDark,
    priorityMedBg = PriorityMedBgDark,
    priorityMedFg = PriorityMedFgDark,
    priorityHighBg = PriorityHighBgDark,
    priorityHighFg = PriorityHighFgDark,
    isDark = true
)

val LocalDeadlineColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimaryLight,
    onPrimary = OnIndigoPrimaryLight,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = OnIndigoContainerLight,
    secondary = TealSecondaryLight,
    onSecondary = OnTealSecondaryLight,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = OnTealContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = OnAmberTertiaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = SurfaceVariantLight,
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFD6E0EC),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = OverdueBorderLight,
    onError = Color.White,
    errorContainer = OverdueContainerLight,
    onErrorContainer = OverdueOnContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = OnIndigoPrimaryDark,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = OnTealSecondaryDark,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = OnTealContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = BackgroundDark,
    surfaceContainerLow = Color(0xFF111A2B),
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceVariantDark,
    surfaceContainerHighest = Color(0xFF283548),
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = OverdueBorderDark,
    onError = Color(0xFF450A0A),
    errorContainer = OverdueContainerDark,
    onErrorContainer = OverdueOnContainerDark
)

val SoDeadlineShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SoDeadlineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalDeadlineColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SoDeadlineTypography,
            shapes = SoDeadlineShapes,
            content = content
        )
    }
}
