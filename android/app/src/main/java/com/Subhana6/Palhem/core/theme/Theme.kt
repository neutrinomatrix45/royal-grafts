package com.Subhana6.Palhem.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LedgerColorScheme = lightColorScheme(
    primary = SageAccent,
    onPrimary = ParchmentBase,
    primaryContainer = SageDeep,
    onPrimaryContainer = ParchmentBase,
    secondary = TerracottaAccent,
    onSecondary = ParchmentBase,
    tertiary = RoyalGold,
    onTertiary = InkDark,
    background = ParchmentBase,
    onBackground = TextPrimary,
    surface = ParchmentPage,
    onSurface = TextPrimary,
    surfaceVariant = ParchmentRaised,
    onSurfaceVariant = TextSecondary,
    outline = ParchmentBorder,
    outlineVariant = ParchmentBorder,
    error = TraitCrimson,
    onError = ParchmentBase
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LedgerColorScheme,
        typography = AppTypography,
        content = content
    )
}
