package com.example.sharedmusic.design.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 3 (из 4): Средняя полупрозрачная серая область с умеренным скруглением (16.dp)
// и острым правым верхним углом (topEnd = 0.dp), как на референсе
@Composable
fun SharyMiddleArea(
    modifier: Modifier = Modifier,
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = SharyDimens.TopToMiddleGap,
        end = SharyDimens.ScreenOuterMargin,
        bottom = SharyDimens.MiddleToAddButtonGap
    ),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces

    // Три угла скруглены на 16.dp, правый верхний угол заострён (0.dp)
    val middleShape = RoundedCornerShape(
        topStart = SharyDimens.PanelOuterRadius,
        topEnd = 3.dp,
        bottomEnd = SharyDimens.PanelOuterRadius,
        bottomStart = SharyDimens.PanelOuterRadius
    )

    OneUiGlassBox(
        shape = middleShape,
        fillColor = surfaces.middleFill,
        borderColor = surfaces.middleBorder,
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth(),
        content = content
    )
}
