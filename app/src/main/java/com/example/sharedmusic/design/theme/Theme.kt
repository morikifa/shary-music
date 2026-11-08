package com.example.sharedmusic.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.lerp

// Цветовая схема Material 3 для тёмной темы строго на базе Black (#222323) и Milk (#FFFDF4)
private val SharyDarkColorScheme = darkColorScheme(
    primary = SharyMilk,
    onPrimary = SharyBlack,
    primaryContainer = lerp(SharyBlack, SharyMilk, 0.22f),
    onPrimaryContainer = SharyMilk,
    secondary = lerp(SharyBlack, SharyMilk, 0.16f),
    onSecondary = SharyMilk,
    background = SharyBlack,
    onBackground = SharyMilk,
    surface = lerp(SharyBlack, SharyMilk, 0.10f),
    onSurface = SharyMilk,
    surfaceVariant = lerp(SharyBlack, SharyMilk, 0.16f),
    onSurfaceVariant = SharyMilk.copy(alpha = 0.72f),
    outline = SharyMilk.copy(alpha = 0.16f)
)

// Цветовая схема Material 3 для светлой темы строго на базе Milk (#FFFDF4) и Black (#222323)
private val SharyLightColorScheme = lightColorScheme(
    primary = SharyBlack,
    onPrimary = SharyMilk,
    primaryContainer = lerp(SharyMilk, SharyBlack, 0.12f),
    onPrimaryContainer = SharyBlack,
    secondary = lerp(SharyMilk, SharyBlack, 0.08f),
    onSecondary = SharyBlack,
    background = SharyMilk,
    onBackground = SharyBlack,
    surface = SharyMilk,
    onSurface = SharyBlack,
    surfaceVariant = lerp(SharyMilk, SharyBlack, 0.06f),
    onSurfaceVariant = SharyBlack.copy(alpha = 0.68f),
    outline = SharyBlack.copy(alpha = 0.14f)
)

// Точка доступа к полупрозрачной монохромной палитре SHARY из любого Composable
object SharyThemeTokens {
    val surfaces: SharySurfacePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalSharySurfacePalette.current
}

// Корневая обёртка темы SHARY (по умолчанию тёмная тема Black #222323 + Milk #FFFDF4)
@Composable
fun SharyTheme(
    darkTheme: Boolean = true,
    preset: SharyColorPreset = SharyColorPreset.MILK_BLACK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (preset) {
        SharyColorPreset.MILK_BLACK -> {
            if (darkTheme) SharyDarkColorScheme else SharyLightColorScheme
        }
    }

    val surfacePalette = when (preset) {
        SharyColorPreset.MILK_BLACK -> {
            if (darkTheme) DarkMilkBlackSurfacePalette else LightMilkBlackSurfacePalette
        }
    }

    CompositionLocalProvider(LocalSharySurfacePalette provides surfacePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
