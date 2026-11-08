package com.example.sharedmusic.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Базовая тройка фирменных цветов SHARY
val SharyCherry = Color(0xFF411018)
val SharyMilk = Color(0xFFFFFDF4)
val SharyBlack = Color(0xFF222323)

enum class SharyColorPreset {
    CHERRY_MILK_BLACK
}

// Набор цветов полупрозрачных матовых областей, винилового плеера и объёмной векторной анимации
@Immutable
data class SharySurfacePalette(
    val backgroundBase: Color,
    val barFill: Color,
    val barBorder: Color,
    val middleFill: Color,
    val middleBorder: Color,
    val milkShimmerSpot: Color,
    val navIconInactive: Color,
    val navIconSelected: Color,
    val navSelectionCircleSelected: Color,
    val navSelectionCirclePressed: Color,
    val transportPrimaryIcon: Color,
    val transportSecondaryIcon: Color,
    val addCircleContainer: Color,
    val addCircleContainerPressed: Color,
    val addCircleIcon: Color,
    val logoPrimaryBar: Color,
    val logoSecondaryBar: Color,
    val placeholderCoverFill: Color,
    val placeholderLogoPrimary: Color,
    val placeholderLogoSecondary: Color,
    val songRowFill: Color,
    val songRowActiveFill: Color,
    val songRowBorder: Color,
    val recentChipFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val heartActive: Color,
    // Цвета винилового проигрывателя внутри 1-го окна
    val playerAccent: Color,
    val playerCenterGlow: Color,
    val playerTrackInactive: Color,
    val vinylDiscSurface: Color,
    val vinylGrooveStroke: Color,
    // Цвета объёмной векторной анимации
    val vibeDeepNebula: Color,
    val vibeDeepAura: Color,
    val vibeRayGlow: Color,
    val vibeMidSilk: Color,
    val vibeBrightCrest: Color
)

// Палитра тёмной темы
val DarkCherrySurfacePalette = SharySurfacePalette(
    backgroundBase = SharyBlack,
    barFill = lerp(SharyBlack, SharyMilk, 0.20f).copy(alpha = 0.44f),
    barBorder = SharyMilk.copy(alpha = 0.08f),
    middleFill = lerp(SharyBlack, SharyMilk, 0.24f).copy(alpha = 0.48f),
    middleBorder = SharyMilk.copy(alpha = 0.09f),
    milkShimmerSpot = SharyMilk.copy(alpha = 0.042f),
    navIconInactive = SharyMilk.copy(alpha = 0.62f),
    navIconSelected = SharyMilk,
    navSelectionCircleSelected = SharyCherry.copy(alpha = 0.68f),
    navSelectionCirclePressed = SharyCherry.copy(alpha = 0.48f),
    transportPrimaryIcon = SharyMilk,
    transportSecondaryIcon = SharyMilk.copy(alpha = 0.52f),
    addCircleContainer = SharyCherry,
    addCircleContainerPressed = SharyCherry.copy(alpha = 0.82f),
    addCircleIcon = SharyMilk,
    logoPrimaryBar = lerp(SharyCherry, SharyMilk, 0.18f),
    logoSecondaryBar = SharyMilk,
    placeholderCoverFill = SharyBlack.copy(alpha = 0.52f),
    placeholderLogoPrimary = SharyMilk.copy(alpha = 0.34f),
    placeholderLogoSecondary = SharyMilk.copy(alpha = 0.56f),
    songRowFill = SharyBlack.copy(alpha = 0.34f),
    songRowActiveFill = SharyCherry.copy(alpha = 0.54f),
    songRowBorder = SharyMilk.copy(alpha = 0.07f),
    recentChipFill = SharyBlack.copy(alpha = 0.40f),
    textPrimary = SharyMilk,
    textSecondary = SharyMilk.copy(alpha = 0.58f),
    heartActive = lerp(SharyCherry, SharyMilk, 0.36f),
    playerAccent = lerp(SharyCherry, SharyMilk, 0.34f),
    playerCenterGlow = lerp(SharyCherry, SharyMilk, 0.20f),
    playerTrackInactive = SharyMilk.copy(alpha = 0.18f),
    vinylDiscSurface = Color(0xFF0E0F10),
    vinylGrooveStroke = SharyMilk.copy(alpha = 0.30f),
    vibeDeepNebula = SharyCherry,
    vibeDeepAura = lerp(SharyCherry, SharyMilk, 0.14f),
    vibeRayGlow = lerp(SharyCherry, SharyMilk, 0.46f),
    vibeMidSilk = lerp(SharyCherry, SharyMilk, 0.40f),
    vibeBrightCrest = lerp(SharyCherry, SharyMilk, 0.80f)
)

// Палитра светлой темы
val LightCherrySurfacePalette = SharySurfacePalette(
    backgroundBase = SharyMilk,
    barFill = SharyBlack.copy(alpha = 0.08f),
    barBorder = SharyBlack.copy(alpha = 0.08f),
    middleFill = SharyBlack.copy(alpha = 0.06f),
    middleBorder = SharyBlack.copy(alpha = 0.08f),
    milkShimmerSpot = SharyMilk.copy(alpha = 0.18f),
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
    recentChipFill = SharyBlack.copy(alpha = 0.07f),
    textPrimary = SharyBlack,
    textSecondary = SharyBlack.copy(alpha = 0.56f),
    heartActive = SharyCherry,
    playerAccent = SharyCherry,
    playerCenterGlow = lerp(SharyCherry, SharyMilk, 0.24f),
    playerTrackInactive = SharyBlack.copy(alpha = 0.16f),
    vinylDiscSurface = Color(0xFF141516),
    vinylGrooveStroke = SharyMilk.copy(alpha = 0.32f),
    vibeDeepNebula = lerp(SharyMilk, SharyCherry, 0.28f),
    vibeDeepAura = lerp(SharyMilk, SharyCherry, 0.38f),
    vibeRayGlow = lerp(SharyMilk, SharyCherry, 0.50f),
    vibeMidSilk = lerp(SharyMilk, SharyCherry, 0.58f),
    vibeBrightCrest = SharyCherry
)

val LocalSharySurfacePalette = staticCompositionLocalOf {
    DarkCherrySurfacePalette
}
