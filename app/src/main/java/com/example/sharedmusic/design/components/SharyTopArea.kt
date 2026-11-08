package com.example.sharedmusic.design.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 2 (из 4): Верхняя панель One UI Blur со своим внешним margin от краёв телефона
@Composable
fun SharyTopArea(
    modifier: Modifier = Modifier,
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = SharyDimens.ScreenOuterMargin,
        end = SharyDimens.ScreenOuterMargin,
        bottom = 0.dp
    ),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val glass = SharyThemeTokens.glass

    // Верхние углы повторяют радиус рамки телефона минус margin (40 - 12 = 28.dp)
    val topShape = RoundedCornerShape(
        topStart = SharyDimens.PanelOuterRadius,
        topEnd = SharyDimens.PanelOuterRadius,
        bottomStart = SharyDimens.PanelAdjacentRadius,
        bottomEnd = SharyDimens.PanelAdjacentRadius
    )

    OneUiGlassBox(
        shape = topShape,
        fillColor = glass.barFill,
        frostTopColor = glass.barFrostTop,
        frostBottomColor = glass.barFrostBottom,
        borderTopColor = glass.barBorderTop,
        borderBottomColor = glass.barBorderBottom,
        shadowTintColor = glass.shadowTint,
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth()
            .height(SharyDimens.TopAreaHeight),
        content = content
    )
}
