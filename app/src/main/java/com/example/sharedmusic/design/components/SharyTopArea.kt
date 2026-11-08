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

// Область 2 (из 4): Верхняя полупрозрачная серая область с умеренным скруглением (16.dp)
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
    val surfaces = SharyThemeTokens.surfaces
    val topShape = RoundedCornerShape(SharyDimens.PanelOuterRadius)

    OneUiGlassBox(
        shape = topShape,
        fillColor = surfaces.barFill,
        borderColor = surfaces.barBorder,
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth()
            .height(SharyDimens.TopAreaHeight),
        content = content
    )
}
