package com.example.sharedmusic.design.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Единая система отступов и правило концентрических радиусов:
// outerRadius = innerRadius + padding (значит innerRadius = outerRadius - padding)
object SharyDimens {

    // Вычисляет внешний радиус оболочки по внутреннему радиусу и отступу
    fun outerRadius(innerRadius: Dp, padding: Dp): Dp = innerRadius + padding

    // Вычисляет внутренний радиус вложенного блока по внешнему радиусу и отступу
    fun innerRadius(outerRadius: Dp, padding: Dp): Dp =
        (outerRadius - padding).coerceAtLeast(0.dp)

    // Внешний margin каждой из 3 серых областей от краёв экрана телефона
    val ScreenOuterMargin: Dp = 12.dp

    // Умеренное скругление областей: 28.dp - 12.dp = 16.dp
    val PhoneFrameReferenceRadius: Dp = 28.dp
    val PanelOuterRadius: Dp = innerRadius(
        outerRadius = PhoneFrameReferenceRadius,
        padding = ScreenOuterMargin
    )

    // Внутренний отступ внутри областей и внутренний радиус вложенных блоков (16 - 8 = 8.dp)
    val PanelInnerPadding: Dp = 8.dp
    val PanelInnerElementRadius: Dp = innerRadius(
        outerRadius = PanelOuterRadius,
        padding = PanelInnerPadding
    )

    // Отступ между верхней (1-й) и средней (2-й) серыми областями
    val TopToMiddleGap: Dp = 12.dp

    // Высоты верхней и нижней серых панелей
    val TopAreaHeight: Dp = 60.dp
    val BottomAreaBarHeight: Dp = 72.dp

    // Диаметр центрального круга увеличен в 1.8 раза (было 52.dp -> 52 * 1.8 = 93.6.dp -> 94.dp)
    val AddButtonSize: Dp = 60.dp
    val BottomNotchInnerRadius: Dp = AddButtonSize / 2 // 47.dp
    val BottomNotchPadding: Dp = 8.dp

    // Внешний радиус полукруглого выреза: 47.dp + 8.dp = 55.dp
    val BottomNotchOuterRadius: Dp = outerRadius(
        innerRadius = BottomNotchInnerRadius,
        padding = BottomNotchPadding
    )

    // Смещение центра круга относительно верхней грани нижней панели (-14.dp = на 14.dp выше грани),
    // благодаря чему круг выступает вверх на 61.dp и аккуратно уходит в вырез панели на 33.dp
    val BottomNotchCenterOffsetY: Dp = (-14).dp
    val BottomNotchShoulderRadius: Dp = 10.dp

    // На сколько верхняя точка круга выступает над верхней гранью нижней серой панели (47 + 14 = 61.dp)
    val CircleProtrusionAboveBar: Dp = BottomNotchInnerRadius - BottomNotchCenterOffsetY

    // Ширина центрального проёма между левой и правой парами иконок вкладок
    val BottomNotchHorizontalSpan: Dp = 120.dp

    // Нижняя граница средней серой области от низа экрана:
    // 1) На остальных окнах (Библиотека, Настройки, Профиль) средняя область опущена так,
    //    чтобы слегка заходить за верхнюю часть круга (на 19.dp, как на 2-м фото)
    val MiddleAreaOverlapBehindCircle: Dp = 19.dp
    val MiddleBottomInsetDefault: Dp =
        ScreenOuterMargin + BottomAreaBarHeight + CircleProtrusionAboveBar - MiddleAreaOverlapBehindCircle

    // 2) В Комнате (значок 2) средняя область приподнята над кругом и открывает полосу
    //    для 4 значков перелистывания и механики музыки (как на 1-м фото)
    val RoomTransportBandHeight: Dp = 74.dp
    val MiddleBottomInsetRoom: Dp =
        ScreenOuterMargin + BottomAreaBarHeight + RoomTransportBandHeight

    // Размеры значков и зон нажатия (не меньше 48.dp для удобства касания пальцем)
    val BottomNavTouchTargetSize: Dp = 48.dp
    val BottomNavSelectionCircleSize: Dp = 44.dp
    val BottomNavIconSize: Dp = 28.dp
    val CenterCircleIconSize: Dp = 40.dp
    val RoomTransportTouchTargetSize: Dp = 48.dp
    val RoomTransportSelectionCircleSize: Dp = 40.dp
    val RoomTransportIconSize: Dp = 24.dp

    // Толщина тонкой плоской рамки полупрозрачных областей
    val GlassBorderWidth: Dp = 0.5.dp
}
