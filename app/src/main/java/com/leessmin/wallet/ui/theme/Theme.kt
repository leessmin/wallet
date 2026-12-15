package com.leessmin.wallet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CCFF5),
    onPrimary = Color(0xFF163650),
    secondary = Color(0xFFB8DDF8),
    onSecondary = Color(0xFF18364D),
    tertiary = Color(0xFFE5C278),
    background = Color(0xFF101923),
    surface = Color(0xFF192736),
    onSurface = Color(0xFFE7F1FA),
    surfaceVariant = Color(0xFF26394A),
    onSurfaceVariant = Color(0xFFC1D2E0)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF9CCFF5),
    onPrimary = Color(0xFF173A56),
    primaryContainer = Color(0xFFDCEEFF),
    onPrimaryContainer = Color(0xFF1D405D),
    secondary = Color(0xFFB8DDF8),
    onSecondary = Color(0xFF18364D),
    secondaryContainer = Color(0xFFEAF5FE),
    onSecondaryContainer = Color(0xFF28465D),
    tertiary = Color(0xFFE5C278),
    onTertiary = Color(0xFF49380C),
    background = WalletBackground,
    onBackground = WalletInk,
    surface = Color.White,
    onSurface = WalletInk,
    surfaceVariant = WalletPale,
    onSurfaceVariant = WalletMuted,
    outline = Color(0xFF91A9BD)
)

@Composable
fun WalletTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep the wallet's pastel-blue brand colors consistent across Android versions and devices.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
