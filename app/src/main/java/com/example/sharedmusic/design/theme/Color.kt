package com.example.sharedmusic.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Фирменная монохромная палитра SHARY: чисто Milk (#FFFDF4) и Black (#222323) без вишнёвого оттенка
val SharyMilk = Color(0xFFFFFDF4)
val SharyBlack = Color(0xFF222323)

enum class SharyColorPreset {
    MILK_BLACK
}

// Набор цветов полупрозрачных матовых областей, винилового плеера, комнаты и объёмной векторной анимации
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
    // Цвета винилового проигрывателя и комнаты
    val playerAccent: Color,
    val playerCenterGlow: Color,
    val playerTrackInactive: Color,
    val vinylDiscSurface: Color,
    val vinylGrooveStroke: Color,
    // Цвета объёмной векторной анимации (строго на базе Milk и Black)
    val vibeDeepNebula: Color,
    val vibeDeepAura: Color,
    val vibeRayGlow: Color,
    val vibeMidSilk: Color,
    val vibeBrightCrest: Color
)

// Палитра тёмной темы (Milk #FFFDF4 + Black #222323)
val DarkMilkBlackSurfacePalette = SharySurfacePalette(
    backgroundBase = SharyBlack,
    barFill = lerp(SharyBlack, SharyMilk, 0.16f).copy(alpha = 0.54f),
    barBorder = SharyMilk.copy(alpha = 0.13f),
    middleFill = lerp(SharyBlack, SharyMilk, 0.20f).copy(alpha = 0.56f),
    middleBorder = SharyMilk.copy(alpha = 0.14f),
    milkShimmerSpot = SharyMilk.copy(alpha = 0.055f),
    navIconInactive = SharyMilk.copy(alpha = 0.56f),
    navIconSelected = SharyMilk,
    navSelectionCircleSelected = SharyMilk.copy(alpha = 0.18f),
    navSelectionCirclePressed = SharyMilk.copy(alpha = 0.11f),
    transportPrimaryIcon = SharyMilk,
    transportSecondaryIcon = SharyMilk.copy(alpha = 0.50f),
    addCircleContainer = lerp(SharyBlack, SharyMilk, 0.34f),
    addCircleContainerPressed = lerp(SharyBlack, SharyMilk, 0.46f),
    addCircleIcon = SharyMilk,
    logoPrimaryBar = lerp(SharyBlack, SharyMilk, 0.54f),
    logoSecondaryBar = SharyMilk,
    placeholderCoverFill = lerp(SharyBlack, SharyMilk, 0.08f).copy(alpha = 0.72f),
    placeholderLogoPrimary = SharyMilk.copy(alpha = 0.38f),
    placeholderLogoSecondary = SharyMilk.copy(alpha = 0.68f),
    songRowFill = SharyBlack.copy(alpha = 0.42f),
    songRowActiveFill = SharyMilk.copy(alpha = 0.16f),
    songRowBorder = SharyMilk.copy(alpha = 0.10f),
    recentChipFill = SharyBlack.copy(alpha = 0.46f),
    textPrimary = SharyMilk,
    textSecondary = SharyMilk.copy(alpha = 0.60f),
    heartActive = SharyMilk,
    playerAccent = lerp(SharyBlack, SharyMilk, 0.38f),
    playerCenterGlow = SharyMilk.copy(alpha = 0.22f),
    playerTrackInactive = SharyMilk.copy(alpha = 0.20f),
    vinylDiscSurface = lerp(SharyBlack, Color.Black, 0.48f),
    vinylGrooveStroke = SharyMilk.copy(alpha = 0.34f),
    vibeDeepNebula = lerp(SharyBlack, SharyMilk, 0.14f),
    vibeDeepAura = lerp(SharyBlack, SharyMilk, 0.22f),
    vibeRayGlow = lerp(SharyBlack, SharyMilk, 0.44f),
    vibeMidSilk = lerp(SharyBlack, SharyMilk, 0.52f),
    vibeBrightCrest = SharyMilk
)

// Палитра светлой темы (Milk #FFFDF4 + Black #222323)
val LightMilkBlackSurfacePalette = SharySurfacePalette(
    backgroundBase = SharyMilk,
    barFill = SharyBlack.copy(alpha = 0.08f),
    barBorder = SharyBlack.copy(alpha = 0.12f),
    middleFill = SharyBlack.copy(alpha = 0.06f),
    middleBorder = SharyBlack.copy(alpha = 0.11f),
    milkShimmerSpot = SharyMilk.copy(alpha = 0.22f),
    navIconInactive = SharyBlack.copy(alpha = 0.54f),
    navIconSelected = SharyBlack,
    navSelectionCircleSelected = SharyBlack.copy(alpha = 0.14f),
    navSelectionCirclePressed = SharyBlack.copy(alpha = 0.09f),
    transportPrimaryIcon = SharyBlack,
    transportSecondaryIcon = SharyBlack.copy(alpha = 0.48f),
    addCircleContainer = SharyBlack,
    addCircleContainerPressed = lerp(SharyBlack, SharyMilk, 0.18f),
    addCircleIcon = SharyMilk,
    logoPrimaryBar = lerp(SharyBlack, SharyMilk, 0.36f),
    logoSecondaryBar = SharyBlack,
    placeholderCoverFill = SharyBlack.copy(alpha = 0.09f),
    placeholderLogoPrimary = SharyBlack.copy(alpha = 0.34f),
    placeholderLogoSecondary = SharyBlack.copy(alpha = 0.62f),
    songRowFill = SharyBlack.copy(alpha = 0.05f),
    songRowActiveFill = SharyBlack.copy(alpha = 0.13f),
    songRowBorder = SharyBlack.copy(alpha = 0.09f),
    recentChipFill = SharyBlack.copy(alpha = 0.08f),
    textPrimary = SharyBlack,
    textSecondary = SharyBlack.copy(alpha = 0.58f),
    heartActive = SharyBlack,
    playerAccent = SharyBlack,
    playerCenterGlow = SharyBlack.copy(alpha = 0.20f),
    playerTrackInactive = SharyBlack.copy(alpha = 0.18f),
    vinylDiscSurface = SharyBlack,
    vinylGrooveStroke = SharyMilk.copy(alpha = 0.36f),
    vibeDeepNebula = lerp(SharyMilk, SharyBlack, 0.14f),
    vibeDeepAura = lerp(SharyMilk, SharyBlack, 0.22f),
    vibeRayGlow = lerp(SharyMilk, SharyBlack, 0.36f),
    vibeMidSilk = lerp(SharyMilk, SharyBlack, 0.46f),
    vibeBrightCrest = SharyBlack
)

val LocalSharySurfacePalette = staticCompositionLocalOf {
    DarkMilkBlackSurfacePalette
}
