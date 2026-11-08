package com.example.sharedmusic.design.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 3 (из 4): Средняя основная область One UI Blur со своим margin от краёв экрана и соседних панелей
@Composable
fun SharyMiddleArea(
    modifier: Modifier = Modifier,
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = SharyDimens.TopToMiddleGap,
        end = SharyDimens.ScreenOuterMargin,
        bottom = SharyDimens.MiddleToBottomGap
    ),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val glass = SharyThemeTokens.glass

    // Внешний радиус 28.dp = внутренний радиус будущих карточек (16.dp) + внутренний padding (12.dp)
    val middleShape = RoundedCornerShape(SharyDimens.PanelOuterRadius)

    OneUiGlassBox(
        shape = middleShape,
        fillColor = glass.middleFill,
        frostTopColor = glass.middleFrostTop,
        frostBottomColor = glass.middleFrostBottom,
        borderTopColor = glass.middleBorderTop,
        borderBottomColor = glass.middleBorderBottom,
        shadowTintColor = glass.shadowTint,
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth(),
        content = content
    )
}
