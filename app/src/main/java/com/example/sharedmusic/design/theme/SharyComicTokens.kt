package com.example.sharedmusic.design.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ============================================================================
// Токены комикс-редизайна SHARY
// Радиусы: small 10–12 / medium 16–18 / large 22–26 / XL 28–32
// Контуры: 2–3 dp (крупные карточки/кнопки), 2 dp — мелкие чипы
// Тень: жёсткая, смещение 3–5 dp, без размытия
// ============================================================================

object SharyComic {
    // Обводки
    val ContourThin: Dp = 2.dp
    val ContourBold: Dp = 2.5.dp
    val ContourHero: Dp = 3.dp

    // Жёсткая «падающая» комикс-тень
    val ShadowOffset: Dp = 4.dp
    val ShadowOffsetSmall: Dp = 2.5.dp
    val ShadowOffsetLarge: Dp = 5.dp

    // Радиусы по шкале
    val RadiusSmall: Dp = 12.dp
    val RadiusMedium: Dp = 18.dp
    val RadiusLarge: Dp = 24.dp
    val RadiusXLarge: Dp = 30.dp
    val RadiusPill: Dp = 999.dp

    // Отступы (8-точечная сетка с шагом 4)
    val Space2: Dp = 2.dp
    val Space4: Dp = 4.dp
    val Space6: Dp = 6.dp
    val Space8: Dp = 8.dp
    val Space10: Dp = 10.dp
    val Space12: Dp = 12.dp
    val Space16: Dp = 16.dp
    val Space20: Dp = 20.dp
    val Space24: Dp = 24.dp
}
