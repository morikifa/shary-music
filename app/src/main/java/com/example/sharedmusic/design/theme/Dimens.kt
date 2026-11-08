package com.example.sharedmusic.design.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Единая система отступов (сетка кратная 4 / 8 dp) и концентрических радиусов:
// правило: outerRadius = innerRadius + padding (значит innerRadius = outerRadius - padding)
object SharyDimens {

    // Вычисляет внешний радиус оболочки по внутреннему радиусу и отступу
    fun outerRadius(innerRadius: Dp, padding: Dp): Dp = innerRadius + padding

    // Вычисляет внутренний радиус вложенного блока по внешнему радиусу и отступу
    fun innerRadius(outerRadius: Dp, padding: Dp): Dp =
        (outerRadius - padding).coerceAtLeast(0.dp)

    // Внешний margin каждой из 3 областей от краёв экрана телефона
    val ScreenOuterMargin: Dp = 12.dp

    // Эталонный радиус скругления угла экрана телефона: 28.dp + 12.dp = 40.dp
    val PhoneBezelRadius: Dp = 40.dp

    // Внешний радиус скругления панелей у краёв телефона: 40.dp - 12.dp = 28.dp
    val PanelOuterRadius: Dp = innerRadius(
        outerRadius = PhoneBezelRadius,
        padding = ScreenOuterMargin
    )

    // Внутренний отступ внутри областей под будущие карточки и кнопки
    val PanelInnerPadding: Dp = 12.dp

    // Внутренний радиус элементов внутри панелей: 28.dp - 12.dp = 16.dp
    val PanelInnerElementRadius: Dp = innerRadius(
        outerRadius = PanelOuterRadius,
        padding = PanelInnerPadding
    )

    // Скругление внутренних стыков между соседними областями (чуть мягче углов рамки)
    val PanelAdjacentRadius: Dp = 24.dp

    // Вертикальные зазоры (margin) между 3 областями по сетке 4/8 dp
    val TopToMiddleGap: Dp = 12.dp
    val MiddleToBottomGap: Dp = 16.dp

    // Высоты верхней и нижней областей
    val TopAreaHeight: Dp = 64.dp
    val BottomAreaHeight: Dp = 68.dp

    // Геометрия выреза нижней области по правилу outerRadius = innerRadius + padding:
    // будущая круглая кнопка внутри выреза имеет радиус 20.dp (диаметр 40–44.dp) + зазор 8.dp = 28.dp
    val BottomNotchInnerRadius: Dp = 20.dp
    val BottomNotchPadding: Dp = 8.dp
    val BottomNotchOuterRadius: Dp = outerRadius(
        innerRadius = BottomNotchInnerRadius,
        padding = BottomNotchPadding
    )

    // Радиус плавного плеча перехода верхней грани нижней панели в полукруглый вырез
    val BottomNotchShoulderRadius: Dp = 12.dp

    // Смещение центра окружности выреза относительно верхнего края нижней панели
    val BottomNotchCenterOffsetY: Dp = (-2).dp

    // Параметры размытия и контура One UI
    val OneUiBlurRadius: Dp = 28.dp
    val AmbientGlowBlurRadius: Dp = 48.dp
    val GlassBorderWidth: Dp = 1.dp
    val GlassShadowElevation: Dp = 8.dp
}
