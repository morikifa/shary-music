package com.example.sharedmusic.design.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 3 (из 4): Средняя комикс-панель с бумажной заливкой, жирным контуром и жёсткой тенью.
@Composable
fun SharyMiddleArea(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SharyComic.RadiusLarge,
    contentPadding: PaddingValues = PaddingValues(SharyDimens.PanelInnerPadding),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(cornerRadius)

    OneUiGlassBox(
        modifier = modifier
            .padding(horizontal = SharyDimens.ScreenOuterMargin)
            .fillMaxWidth(),
        shape = shape,
        fillColor = surfaces.middleFill,
        borderColor = surfaces.middleBorder,
        contentPadding = contentPadding,
        content = content
    )
}
