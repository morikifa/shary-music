package com.example.sharedmusic.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.lerp

// Цветовая схема Material 3 для тёмной темы на базе Black (#222323), Milk (#FFFDF4) и Cherry (#411018)
private val SharyDarkColorScheme = darkColorScheme(
    primary = SharyCherry,
    onPrimary = SharyMilk,
    primaryContainer = lerp(SharyCherry, SharyMilk, 0.12f),
    onPrimaryContainer = SharyMilk,
    secondary = lerp(SharyBlack, SharyMilk, 0.14f),
    onSecondary = SharyMilk,
    background = SharyBlack,
    onBackground = SharyMilk,
    surface = lerp(SharyBlack, SharyMilk, 0.08f),
    onSurface = SharyMilk,
    surfaceVariant = lerp(SharyBlack, SharyMilk, 0.12f),
    onSurfaceVariant = SharyMilk.copy(alpha = 0.72f),
    outline = SharyMilk.copy(alpha = 0.12f)
)

// Цветовая схема Material 3 для светлой темы на базе Milk (#FFFDF4), Black (#222323) и Cherry (#411018)
private val SharyLightColorScheme = lightColorScheme(
    primary = SharyCherry,
    onPrimary = SharyMilk,
    primaryContainer = lerp(SharyMilk, SharyCherry, 0.14f),
    onPrimaryContainer = SharyCherry,
    secondary = lerp(SharyMilk, SharyBlack, 0.08f),
    onSecondary = SharyBlack,
    background = SharyMilk,
    onBackground = SharyBlack,
    surface = SharyMilk,
    onSurface = SharyBlack,
    surfaceVariant = lerp(SharyMilk, SharyBlack, 0.06f),
    onSurfaceVariant = SharyBlack.copy(alpha = 0.68f),
    outline = SharyBlack.copy(alpha = 0.12f)
)

// Точка доступа к плоской полупрозрачной палитре SHARY из любого Composable
object SharyThemeTokens {
    val surfaces: SharySurfacePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalSharySurfacePalette.current
}

// Корневая обёртка темы SHARY с поддержкой тёмного и светлого режимов
@Composable
fun SharyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    preset: SharyColorPreset = SharyColorPreset.CHERRY_MILK_BLACK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (preset) {
        SharyColorPreset.CHERRY_MILK_BLACK -> {
            if (darkTheme) SharyDarkColorScheme else SharyLightColorScheme
        }
    }

    val surfacePalette = when (preset) {
        SharyColorPreset.CHERRY_MILK_BLACK -> {
            if (darkTheme) DarkCherrySurfacePalette else LightCherrySurfacePalette
        }
    }

    CompositionLocalProvider(LocalSharySurfacePalette provides surfacePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
