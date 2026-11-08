package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.example.sharedmusic.design.theme.SharyDimens

// Базовый контейнер с эффектом матового стекла Samsung One UI:
// 1) плотная полупрозрачная матовая подложка без провалов прозрачности по краям;
// 2) внутренний размытый слой рассеянного света (иней One UI), не затрагивающий чёткость контента;
// 3) тонкая световая грань 1.dp по контуру формы
@Composable
fun OneUiGlassBox(
    shape: Shape,
    fillColor: Color,
    frostTopColor: Color,
    frostBottomColor: Color,
    borderTopColor: Color,
    borderBottomColor: Color,
    shadowTintColor: Color,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(SharyDimens.PanelInnerPadding),
    blurRadius: Dp = SharyDimens.OneUiBlurRadius,
    content: @Composable BoxScope.() -> Unit = {}
) {
    // Плавный вертикальный градиент матового покрытия стекла
    val frostSurfaceBrush = Brush.verticalGradient(
        colors = listOf(frostTopColor, frostBottomColor)
    )

    // Диагональное рассеяние света внутри матового слоя One UI
    val innerDispersionBrush = Brush.linearGradient(
        colors = listOf(
            frostTopColor,
            Color.Transparent,
            frostBottomColor
        ),
        start = Offset.Zero,
        end = Offset(900f, 1200f)
    )

    // Тонкий контур One UI: верхняя кромка ловит свет, нижняя мягко растворяется
    val borderBrush = Brush.verticalGradient(
        colors = listOf(borderTopColor, borderBottomColor)
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = SharyDimens.GlassShadowElevation,
                shape = shape,
                clip = false,
                ambientColor = shadowTintColor,
                spotColor = shadowTintColor
            )
            .clip(shape)
            .background(fillColor)
            .background(frostSurfaceBrush)
            .border(
                width = SharyDimens.GlassBorderWidth,
                brush = borderBrush,
                shape = shape
            )
    ) {
        // Внутренний размытый слой рассеянного свечения (иней), изолированный под слотом content
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(
                    radius = blurRadius,
                    edgeTreatment = BlurredEdgeTreatment.Unbounded
                )
                .background(innerDispersionBrush)
        )

        // Чистая область для будущих кнопок и элементов (внутренний padding формирует innerRadius)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            content = content
        )
    }
}
