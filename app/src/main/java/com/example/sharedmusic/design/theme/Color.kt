package com.example.sharedmusic.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Базовая тройка фирменных цветов SHARY
val SharyCherry = Color(0xFF411018)
val SharyMilk = Color(0xFFFFFDF4)
val SharyBlack = Color(0xFF222323)

// Перечень цветовых пресетов темы (сейчас базовый, готов к добавлению других палитр)
enum class SharyColorPreset {
    CHERRY_MILK_BLACK
}

// Набор плоских цветов интерфейса с реальной полупрозрачностью (alpha) и цветов векторных волн
@Immutable
data class SharySurfacePalette(
    val backgroundBase: Color,
    val barFill: Color,
    val barBorder: Color,
    val middleFill: Color,
    val middleBorder: Color,
    val navIconInactive: Color,
    val navIconSelected: Color,
    val navSelectionCircleSelected: Color,
    val navSelectionCirclePressed: Color,
    val transportPrimaryIcon: Color,
    val transportSecondaryIcon: Color,
    val addCircleContainer: Color,
    val addCircleContainerPressed: Color,
    val addCircleIcon: Color,
    // Цвета фирменного логотипа SHARY в верхней панели
    val logoPrimaryBar: Color,
    val logoSecondaryBar: Color,
    // Цвета серой заглушки с логотипом SHARY для песен без встроенной обложки
    val placeholderCoverFill: Color,
    val placeholderLogoPrimary: Color,
    val placeholderLogoSecondary: Color,
    // Цвета карточек плейлиста, текста и цветного сердечка
    val songRowFill: Color,
    val songRowActiveFill: Color,
    val songRowBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val heartActive: Color,
    // Цвета зацикленной векторной анимации волн на заднем плане 1-й и 2-й областей
    val vibeDeepAura: Color,
    val vibeMidSilk: Color,
    val vibeBrightCrest: Color
)

// Палитра тёмной темы: ровный фон Black (#222323), реально полупрозрачные серые области и акценты Cherry/Milk
val DarkCherrySurfacePalette = SharySurfacePalette(
    backgroundBase = SharyBlack,
    barFill = lerp(SharyBlack, SharyMilk, 0.22f).copy(alpha = 0.45f),
    barBorder = SharyMilk.copy(alpha = 0.06f),
    middleFill = lerp(SharyBlack, SharyMilk, 0.26f).copy(alpha = 0.50f),
    middleBorder = SharyMilk.copy(alpha = 0.08f),
    navIconInactive = SharyMilk.copy(alpha = 0.62f),
    navIconSelected = SharyMilk,
    navSelectionCircleSelected = SharyCherry.copy(alpha = 0.68f),
    navSelectionCirclePressed = SharyCherry.copy(alpha = 0.46f),
    transportPrimaryIcon = SharyMilk,
    transportSecondaryIcon = SharyMilk.copy(alpha = 0.52f),
    addCircleContainer = SharyCherry,
    addCircleContainerPressed = SharyCherry.copy(alpha = 0.80f),
    addCircleIcon = SharyMilk,
    logoPrimaryBar = lerp(SharyCherry, SharyMilk, 0.16f),
    logoSecondaryBar = SharyMilk,
    placeholderCoverFill = SharyBlack.copy(alpha = 0.52f),
    placeholderLogoPrimary = SharyMilk.copy(alpha = 0.34f),
    placeholderLogoSecondary = SharyMilk.copy(alpha = 0.56f),
    songRowFill = SharyBlack.copy(alpha = 0.34f),
    songRowActiveFill = SharyCherry.copy(alpha = 0.52f),
    songRowBorder = SharyMilk.copy(alpha = 0.06f),
    textPrimary = SharyMilk,
    textSecondary = SharyMilk.copy(alpha = 0.58f),
    heartActive = lerp(SharyCherry, SharyMilk, 0.36f),
    vibeDeepAura = lerp(SharyCherry, SharyMilk, 0.08f),
    vibeMidSilk = lerp(SharyCherry, SharyMilk, 0.36f),
    vibeBrightCrest = lerp(SharyCherry, SharyMilk, 0.76f)
)

// Палитра светлой темы: ровный фон Milk (#FFFDF4), реально полупрозрачные серые области и акценты Cherry
val LightCherrySurfacePalette = SharySurfacePalette(
    backgroundBase = SharyMilk,
    barFill = SharyBlack.copy(alpha = 0.09f),
    barBorder = SharyBlack.copy(alpha = 0.08f),
    middleFill = SharyBlack.copy(alpha = 0.06f),
    middleBorder = SharyBlack.copy(alpha = 0.08f),
    navIconInactive = SharyBlack.copy(alpha = 0.58f),
    navIconSelected = SharyCherry,
    navSelectionCircleSelected = SharyCherry.copy(alpha = 0.22f),
    navSelectionCirclePressed = SharyCherry.copy(alpha = 0.14f),
    transportPrimaryIcon = SharyBlack,
    transportSecondaryIcon = SharyBlack.copy(alpha = 0.52f),
    addCircleContainer = SharyCherry,
    addCircleContainerPressed = SharyCherry.copy(alpha = 0.82f),
    addCircleIcon = SharyMilk,
    logoPrimaryBar = SharyCherry,
    logoSecondaryBar = SharyBlack,
    placeholderCoverFill = SharyBlack.copy(alpha = 0.09f),
    placeholderLogoPrimary = SharyBlack.copy(alpha = 0.32f),
    placeholderLogoSecondary = SharyBlack.copy(alpha = 0.52f),
    songRowFill = SharyBlack.copy(alpha = 0.05f),
    songRowActiveFill = SharyCherry.copy(alpha = 0.16f),
    songRowBorder = SharyBlack.copy(alpha = 0.07f),
    textPrimary = SharyBlack,
    textSecondary = SharyBlack.copy(alpha = 0.56f),
    heartActive = SharyCherry,
    vibeDeepAura = lerp(SharyMilk, SharyCherry, 0.32f),
    vibeMidSilk = lerp(SharyMilk, SharyCherry, 0.56f),
    vibeBrightCrest = SharyCherry
)

// Поставщик палитры вниз по дереву Compose
val LocalSharySurfacePalette = staticCompositionLocalOf {
    DarkCherrySurfacePalette
}
