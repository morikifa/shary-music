package com.example.sharedmusic.design.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Единая система отступов (сетка 4 / 8 dp) и правило концентрических радиусов:
// outerRadius = innerRadius + padding (значит innerRadius = outerRadius - padding)
object SharyDimens {

    // Вычисляет внешний радиус оболочки по внутреннему радиусу и отступу
    fun outerRadius(innerRadius: Dp, padding: Dp): Dp = innerRadius + padding

    // Вычисляет внутренний радиус вложенного блока по внешнему радиусу и отступу
    fun innerRadius(outerRadius: Dp, padding: Dp): Dp =
        (outerRadius - padding).coerceAtLeast(0.dp)

    // Внешний margin каждой из 3 серых областей от краёв экрана телефона
    val ScreenOuterMargin: Dp = 12.dp

    // Умеренное скругление областей: 28.dp - 12.dp = 16.dp (не слишком сильное, спокойное)
    val PhoneFrameReferenceRadius: Dp = 28.dp
    val PanelOuterRadius: Dp = innerRadius(
        outerRadius = PhoneFrameReferenceRadius,
        padding = ScreenOuterMargin
    )

    // Внутренний отступ внутри областей и соответствующий внутренний радиус (16.dp - 8.dp = 8.dp)
    val PanelInnerPadding: Dp = 8.dp
    val PanelInnerElementRadius: Dp = innerRadius(
        outerRadius = PanelOuterRadius,
        padding = PanelInnerPadding
    )

    // Вертикальные зазоры между областями
    val TopToMiddleGap: Dp = 12.dp

    // Круг со знаком плюс: диаметр 52.dp (радиус 26.dp) + концентрический зазор 8.dp = вырез радиусом 34.dp
    val AddButtonSize: Dp = 52.dp
    val BottomNotchInnerRadius: Dp = AddButtonSize / 2
    val BottomNotchPadding: Dp = 8.dp
    val BottomNotchOuterRadius: Dp = outerRadius(
        innerRadius = BottomNotchInnerRadius,
        padding = BottomNotchPadding
    )

    // Зазор над верхней точкой круга «+» до нижней грани средней серой области (равен зазору внутри выреза — 8.dp);
    // общее расстояние между средней и нижней серыми областями при этом составляет 26.dp + 8.dp = 34.dp
    val MiddleToAddButtonGap: Dp = BottomNotchPadding

    // Плавность плеча входа в центральный вырез нижней панели
    val BottomNotchShoulderRadius: Dp = 10.dp
    val BottomNotchCenterOffsetY: Dp = 0.dp

    // Высоты верхней и нижней серых областей
    val TopAreaHeight: Dp = 60.dp
    val BottomAreaBarHeight: Dp = 68.dp

    // Размеры значков вкладок и полупрозрачного круга выбора Cherry (цель касания >= 48.dp)
    val BottomNavTouchTargetSize: Dp = 48.dp
    val BottomNavSelectionCircleSize: Dp = 44.dp
    val BottomNavIconSize: Dp = 24.dp
    val AddButtonIconSize: Dp = 24.dp

    // Толщина тонкой плоской рамки полупрозрачных областей
    val GlassBorderWidth: Dp = 1.dp
}
