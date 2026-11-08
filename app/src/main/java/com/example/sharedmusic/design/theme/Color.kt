package com.example.sharedmusic.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Базовая тройка фирменных цветов SHARY (правило 60 / 30 / 10)
val SharyCherry = Color(0xFF411018)
val SharyMilk = Color(0xFFFFFDF4)
val SharyBlack = Color(0xFF222323)

// Перечень цветовых пресетов темы (сейчас один базовый, готов к расширению новыми палитрами)
enum class SharyColorPreset {
    CHERRY_MILK_BLACK
}

// Набор цветов для эффекта матового стекла One UI и фонового свечения
@Immutable
data class SharyGlassPalette(
    val backgroundBase: Color,
    val ambientPrimaryGlow: Color,
    val ambientSecondaryGlow: Color,
    val barFill: Color,
    val barFrostTop: Color,
    val barFrostBottom: Color,
    val barBorderTop: Color,
    val barBorderBottom: Color,
    val middleFill: Color,
    val middleFrostTop: Color,
    val middleFrostBottom: Color,
    val middleBorderTop: Color,
    val middleBorderBottom: Color,
    val shadowTint: Color
)

// Палитра матового стекла One UI для тёмной темы (60% Black, 30% стекло на Milk/Black, 10% Cherry)
val DarkCherryGlassPalette = SharyGlassPalette(
    // Чуть углублённая подложка на базе Black (#222323), чтобы панели чётко отделялись от краёв экрана
    backgroundBase = lerp(SharyBlack, Color.Black, 0.24f),
    ambientPrimaryGlow = SharyCherry.copy(alpha = 0.40f),
    ambientSecondaryGlow = SharyCherry.copy(alpha = 0.24f),
    // Верхняя и нижняя панели — полупрозрачное матовое стекло средней плотности
    barFill = lerp(SharyBlack, SharyMilk, 0.04f).copy(alpha = 0.84f),
    barFrostTop = SharyMilk.copy(alpha = 0.06f),
    barFrostBottom = SharyCherry.copy(alpha = 0.12f),
    barBorderTop = SharyMilk.copy(alpha = 0.13f),
    barBorderBottom = SharyMilk.copy(alpha = 0.04f),
    // Средняя область — чуть более светлое матовое стекло (главная фокусная сцена экрана)
    middleFill = lerp(SharyBlack, SharyMilk, 0.08f).copy(alpha = 0.86f),
    middleFrostTop = SharyMilk.copy(alpha = 0.09f),
    middleFrostBottom = SharyCherry.copy(alpha = 0.16f),
    middleBorderTop = SharyMilk.copy(alpha = 0.16f),
    middleBorderBottom = SharyMilk.copy(alpha = 0.05f),
    shadowTint = lerp(SharyBlack, SharyCherry, 0.30f).copy(alpha = 0.45f)
)

// Палитра матового стекла One UI для светлой темы (60% Milk, 30% Black/стекло, 10% Cherry)
val LightCherryGlassPalette = SharyGlassPalette(
    // Тёплый молочный фон с деликатной дымкой Cherry и Black, чтобы светлые панели не сливались с фоном
    backgroundBase = lerp(lerp(SharyMilk, SharyCherry, 0.06f), SharyBlack, 0.04f),
    ambientPrimaryGlow = SharyCherry.copy(alpha = 0.14f),
    ambientSecondaryGlow = SharyCherry.copy(alpha = 0.09f),
    // Верхняя и нижняя панели в светлой теме
    barFill = SharyMilk.copy(alpha = 0.78f),
    barFrostTop = SharyMilk.copy(alpha = 0.50f),
    barFrostBottom = SharyCherry.copy(alpha = 0.05f),
    barBorderTop = SharyCherry.copy(alpha = 0.14f),
    barBorderBottom = SharyBlack.copy(alpha = 0.06f),
    // Средняя область в светлой теме — самое чистое молочное стекло
    middleFill = SharyMilk.copy(alpha = 0.88f),
    middleFrostTop = SharyMilk.copy(alpha = 0.65f),
    middleFrostBottom = SharyCherry.copy(alpha = 0.04f),
    middleBorderTop = SharyCherry.copy(alpha = 0.16f),
    middleBorderBottom = SharyBlack.copy(alpha = 0.07f),
    shadowTint = lerp(SharyBlack, SharyCherry, 0.45f).copy(alpha = 0.14f)
)

// Поставщик стеклянной палитры вниз по дереву Compose без ручной передачи параметров
val LocalSharyGlassPalette = staticCompositionLocalOf {
    DarkCherryGlassPalette
}
