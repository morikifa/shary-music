package com.example.sharedmusic.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ============================================================================
// МОНОХРОМНАЯ КОМИКС-ПАЛИТРА SHARY («milk paper»)
// Только 11 разрешённых тонов: молоко, бумага, серые и чёрные чернила.
// Никаких цветных акцентов — вся графика строится на контрасте
// «бумага + жирный чёрный контур + жёсткая тень».
// ============================================================================

val SharyPaper = Color(0xFFF5F2EA)       // основной фон «бумаги»
val SharyPaperSoft = Color(0xFFFAF9F5)   // мягкая карточка
val SharyWhite = Color(0xFFFFFFFF)       // чистая карточка
val SharyPaperDim = Color(0xFFEAE8E2)    // приглушённая бумага
val SharyLine = Color(0xFFD7D5CF)        // тонкие линии, неактивные треки
val SharyGraphite = Color(0xFFB7B5AF)    // серый «серая тема»
val SharyGraphiteDeep = Color(0xFF8D8B85) // глубокая серая тень
val SharyInkMuted = Color(0xFF62615D)    // вторичный текст
val SharyCharcoal = Color(0xFF353431)    // графит
val SharyInk = Color(0xFF171715)         // основные чернила
val SharyContour = Color(0xFF000000)     // жирный контур и жёсткая тень

// Совместимость с прежними именами (внешние ссылки не ломаются)
val SharyMilk = SharyPaper
val SharyBlack = SharyInk

enum class SharyColorPreset {
    MILK_BLACK
}

// Три режима темы: Тёмная (чёрная бумага), Серая (графит), Светлая (молоко)
// Набор цветов комикс-интерфейса: панели, карточки, контуры, плеер, комнаты
@Immutable
data class SharySurfacePalette(
    val isLight: Boolean,
    val glassCloudAlpha: Float,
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
    // Диалоги и поля ввода
    val dialogFill: Color,
    val dialogBorder: Color,
    val fieldFill: Color,
    val fieldBorder: Color,
    // Цвета винилового проигрывателя и комнаты (различаются в каждой теме)
    val playerAccent: Color,
    val onAccent: Color,
    val playerCenterGlow: Color,
    val playerTrackInactive: Color,
    val vinylDiscSurface: Color,
    val vinylGrooveStroke: Color,
    // Фоновая графика
    val vibeDeepNebula: Color,
    val vibeDeepAura: Color,
    val vibeRayGlow: Color,
    val vibeMidSilk: Color,
    val vibeBrightCrest: Color,
    // Жёсткая комикс-тень под панелями и карточками
    val comicShadow: Color = SharyContour
)

val TrueDarkMilkBlackSurfacePalette = SharySurfacePalette(
    isLight = false,
    glassCloudAlpha = 0f,
    backgroundBase = SharyContour,
    barFill = SharyInk,
    barBorder = SharyPaper,
    middleFill = SharyInk,
    middleBorder = SharyPaper,
    milkShimmerSpot = SharyPaper.copy(alpha = 0.05f),
    navIconInactive = SharyGraphite,
    navIconSelected = SharyPaper,
    navSelectionCircleSelected = SharyContour,
    navSelectionCirclePressed = SharyCharcoal,
    transportPrimaryIcon = SharyPaper,
    transportSecondaryIcon = SharyGraphite,
    addCircleContainer = SharyPaper,
    addCircleContainerPressed = SharyWhite,
    addCircleIcon = SharyInk,
    logoPrimaryBar = SharyPaper,
    logoSecondaryBar = SharyGraphite,
    placeholderCoverFill = SharyCharcoal,
    placeholderLogoPrimary = SharyInkMuted,
    placeholderLogoSecondary = SharyGraphite,
    songRowFill = SharyCharcoal,
    songRowActiveFill = SharyCharcoal,
    songRowBorder = SharyPaper,
    recentChipFill = SharyCharcoal,
    textPrimary = SharyPaper,
    textSecondary = SharyGraphite,
    heartActive = SharyPaper,
    dialogFill = SharyCharcoal,
    dialogBorder = SharyPaper,
    fieldFill = SharyInk,
    fieldBorder = SharyPaper,
    playerAccent = SharyPaper,
    onAccent = SharyInk,
    playerCenterGlow = SharyPaper.copy(alpha = 0.16f),
    playerTrackInactive = SharyInkMuted,
    vinylDiscSurface = SharyContour,
    vinylGrooveStroke = SharyInkMuted,
    vibeDeepNebula = SharyInk,
    vibeDeepAura = SharyCharcoal,
    vibeRayGlow = SharyInkMuted,
    vibeMidSilk = SharyGraphite,
    vibeBrightCrest = SharyPaper,
    comicShadow = SharyPaper
)

val DarkMilkBlackSurfacePalette = SharySurfacePalette(
    isLight = true,
    glassCloudAlpha = 0f,
    backgroundBase = Color(0xFF949494),
    barFill = Color(0xFFB4B4B4),
    barBorder = SharyContour,
    middleFill = Color(0xFFB4B4B4),
    middleBorder = SharyContour,
    milkShimmerSpot = SharyWhite.copy(alpha = 0.30f),
    navIconInactive = Color(0xFF242424),
    navIconSelected = SharyInk,
    navSelectionCircleSelected = SharyPaper,
    navSelectionCirclePressed = SharyGraphite,
    transportPrimaryIcon = SharyInk,
    transportSecondaryIcon = SharyInkMuted,
    addCircleContainer = SharyInk,
    addCircleContainerPressed = SharyCharcoal,
    addCircleIcon = SharyPaper,
    logoPrimaryBar = SharyInk,
    logoSecondaryBar = SharyInkMuted,
    placeholderCoverFill = SharyGraphite,
    placeholderLogoPrimary = SharyGraphiteDeep,
    placeholderLogoSecondary = SharyCharcoal,
    songRowFill = Color(0xFFCCCCCC),
    songRowActiveFill = Color(0xFFCCCCCC),
    songRowBorder = SharyContour,
    recentChipFill = Color(0xFFCCCCCC),
    textPrimary = SharyInk,
    textSecondary = Color(0xFF252525),
    heartActive = SharyInk,
    dialogFill = Color(0xFFBEBEBE),
    dialogBorder = SharyContour,
    fieldFill = Color(0xFFD0D0D0),
    fieldBorder = SharyContour,
    playerAccent = SharyCharcoal,
    onAccent = SharyPaper,
    playerCenterGlow = SharyPaper.copy(alpha = 0.20f),
    playerTrackInactive = SharyGraphiteDeep,
    vinylDiscSurface = SharyGraphiteDeep,
    vinylGrooveStroke = SharyPaper,
    vibeDeepNebula = SharyLine,
    vibeDeepAura = SharyGraphite,
    vibeRayGlow = SharyGraphite,
    vibeMidSilk = SharyGraphiteDeep,
    vibeBrightCrest = SharyInk,
    comicShadow = SharyContour
)

val LightMilkBlackSurfacePalette = SharySurfacePalette(
    isLight = true,
    glassCloudAlpha = 0f,
    backgroundBase = SharyWhite,
    barFill = SharyWhite,
    barBorder = SharyContour,
    middleFill = SharyWhite,
    middleBorder = SharyContour,
    milkShimmerSpot = SharyWhite.copy(alpha = 0.40f),
    navIconInactive = SharyInk,
    navIconSelected = SharyInk,
    navSelectionCircleSelected = SharyWhite,
    navSelectionCirclePressed = SharyPaperDim,
    transportPrimaryIcon = SharyInk,
    transportSecondaryIcon = SharyGraphiteDeep,
    addCircleContainer = SharyInk,
    addCircleContainerPressed = SharyCharcoal,
    addCircleIcon = SharyPaper,
    logoPrimaryBar = SharyInk,
    logoSecondaryBar = SharyInkMuted,
    placeholderCoverFill = SharyPaperDim,
    placeholderLogoPrimary = SharyGraphite,
    placeholderLogoSecondary = SharyInkMuted,
    songRowFill = SharyWhite,
    songRowActiveFill = SharyWhite,
    songRowBorder = SharyContour,
    recentChipFill = SharyWhite,
    textPrimary = SharyInk,
    textSecondary = SharyInkMuted,
    heartActive = SharyInk,
    dialogFill = SharyWhite,
    dialogBorder = SharyContour,
    fieldFill = SharyWhite,
    fieldBorder = SharyContour,
    playerAccent = SharyInk,
    onAccent = SharyPaper,
    playerCenterGlow = SharyInk.copy(alpha = 0.12f),
    playerTrackInactive = SharyLine,
    vinylDiscSurface = SharyWhite,
    vinylGrooveStroke = SharyGraphite,
    vibeDeepNebula = SharyPaperDim,
    vibeDeepAura = SharyLine,
    vibeRayGlow = SharyLine,
    vibeMidSilk = SharyGraphite,
    vibeBrightCrest = SharyInk,
    comicShadow = SharyContour
)

val LocalSharySurfacePalette = staticCompositionLocalOf {
    DarkMilkBlackSurfacePalette
}
