package com.example.sharedmusic.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Базовая тройка фирменных цветов SHARY (без градиентов)
val SharyCherry = Color(0xFF411018)
val SharyMilk = Color(0xFFFFFDF4)
val SharyBlack = Color(0xFF222323)

// Перечень цветовых пресетов темы (сейчас базовый, готов к добавлению других палитр)
enum class SharyColorPreset {
    CHERRY_MILK_BLACK
}

// Набор плоских цветов интерфейса с реальной полупрозрачностью (alpha) без градиентов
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
    val addCircleContainer: Color,
    val addCircleContainerPressed: Color,
    val addCircleIcon: Color
)

// Палитра тёмной темы: ровный фон Black (#222323), реально полупрозрачные серые области и круг Cherry
val DarkCherrySurfacePalette = SharySurfacePalette(
    backgroundBase = SharyBlack,
    // Реально полупрозрачный серый цвет (alpha = 0.45f) для верхней и нижней областей
    barFill = lerp(SharyBlack, SharyMilk, 0.22f).copy(alpha = 0.45f),
    barBorder = SharyMilk.copy(alpha = 0.06f),
    // Реально полупрозрачный серый цвет (alpha = 0.52f) для средней области
    middleFill = lerp(SharyBlack, SharyMilk, 0.26f).copy(alpha = 0.52f),
    middleBorder = SharyMilk.copy(alpha = 0.08f),
    navIconInactive = SharyMilk.copy(alpha = 0.62f),
    navIconSelected = SharyMilk,
    // Полупрозрачный круг цвета Cherry (#411018) при выборе и при нажатии на значок вкладки
    navSelectionCircleSelected = SharyCherry.copy(alpha = 0.68f),
    navSelectionCirclePressed = SharyCherry.copy(alpha = 0.46f),
    // Круглая кнопка со знаком плюс
    addCircleContainer = SharyCherry,
    addCircleContainerPressed = SharyCherry.copy(alpha = 0.80f),
    addCircleIcon = SharyMilk
)

// Палитра светлой темы: ровный фон Milk (#FFFDF4), реально полупрозрачные серые области и круг Cherry
val LightCherrySurfacePalette = SharySurfacePalette(
    backgroundBase = SharyMilk,
    barFill = SharyBlack.copy(alpha = 0.09f),
    barBorder = SharyBlack.copy(alpha = 0.08f),
    middleFill = SharyBlack.copy(alpha = 0.06f),
    middleBorder = SharyBlack.copy(alpha = 0.08f),
    navIconInactive = SharyBlack.copy(alpha = 0.58f),
    navIconSelected = SharyCherry,
    // Полупрозрачный круг цвета Cherry (#411018) при выборе и при нажатии в светлой теме
    navSelectionCircleSelected = SharyCherry.copy(alpha = 0.22f),
    navSelectionCirclePressed = SharyCherry.copy(alpha = 0.14f),
    addCircleContainer = SharyCherry,
    addCircleContainerPressed = SharyCherry.copy(alpha = 0.82f),
    addCircleIcon = SharyMilk
)

// Поставщик плоской полупрозрачной палитры вниз по дереву Compose
val LocalSharySurfacePalette = staticCompositionLocalOf {
    DarkCherrySurfacePalette
}
