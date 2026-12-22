package com.example.sharedmusic.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.max

// Быстрая и отзывчивая пружина масштабирования значков при нажатии/выборе.
// Возвращает State<Float>, чтобы читать значение внутри graphicsLayer { ... } БЕЗ рекомпозиции иконки!
@Composable
fun rememberSharyInteractiveScaleState(
    isSelected: Boolean = false,
    isPressed: Boolean = false,
    selectedScale: Float = 1.11f,
    pressedScale: Float = 1.15f
): State<Float> {
    val target = when {
        isPressed && isSelected -> max(selectedScale, pressedScale) + 0.03f
        isPressed -> pressedScale
        isSelected -> selectedScale
        else -> 1.0f
    }
    return animateFloatAsState(
        targetValue = target,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 1100f
        ),
        label = "sharyInteractiveScale"
    )
}

// Комикс-панель (бывшая стеклянная область One UI):
// плотная бумажная заливка, жирный чёрный контур 2.5 dp и жёсткая тень без размытия.
// Рисуется без рекомпозиций: всё оформление — обычные modifiers.
@Composable
fun OneUiGlassBox(
    shape: Shape,
    fillColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(SharyDimens.PanelInnerPadding),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces
    Box(
        modifier = modifier
            .comicShadow(shape = shape, offset = SharyComic.ShadowOffset, color = surfaces.comicShadow)
            .clip(shape)
            .background(fillColor.copy(alpha = 0.88f))
            .drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val stroke = Stroke(width = 2 * SharyComic.ContourBold.toPx())
                onDrawWithContent {
                    drawContent()
                    drawOutline(outline, borderColor, style = stroke)
                }
            }
            .padding(contentPadding),
        content = content
    )
}
