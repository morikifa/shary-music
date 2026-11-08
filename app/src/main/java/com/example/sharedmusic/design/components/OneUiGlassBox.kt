package com.example.sharedmusic.design.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Единая пружинящая анимация лёгкого увеличения значков при выборе и при зажиме пальцем
@Composable
fun rememberSharyInteractiveScale(
    isSelected: Boolean = false,
    isPressed: Boolean = false,
    selectedScale: Float = 1.12f,
    pressedScale: Float = 1.16f
): Float {
    val target = when {
        isPressed && isSelected -> max(selectedScale, pressedScale) + 0.04f
        isPressed -> pressedScale
        isSelected -> selectedScale
        else -> 1.0f
    }
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "sharyInteractiveScale"
    )
    return scale
}

// Полупрозрачный матовый контейнер для всех 3 серых областей:
// 1) размывает (blur) векторную анимацию позади себя, делая волны и лучи внутри области мутнее;
// 2) сохраняет честную полупрозрачность (fillColor);
// 3) добавляет почти незаметное живое переливание цветом Milk в разных участках области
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
    val vibeState = LocalSharyVibeState.current
    val rootSize = LocalSharyRootSize.current
    var panelOffsetInRoot by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                panelOffsetInRoot = coords.positionInRoot()
            }
            .clip(shape)
            .border(
                width = SharyDimens.GlassBorderWidth,
                color = borderColor,
                shape = shape
            )
    ) {
        // 1. Размытая (мутная) проекция фоновой векторной анимации строго внутри контура серой области
        SharyFrostedPanelBackdrop(
            state = vibeState,
            rootSize = rootSize,
            panelOffsetInRoot = panelOffsetInRoot,
            modifier = Modifier.matchParentSize()
        )

        // 2. Полупрозрачный серый матовый слой
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(fillColor)
        )

        // 3. Едва заметное переливание цветом Milk в разных участках зоны с сохранением полупрозрачности
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val r = max(w, h).coerceAtLeast(1f) * 0.58f
            val zoneSeed = (panelOffsetInRoot.y * 0.004f)
            val p = vibeState.shimmerPhaseRad + zoneSeed

            val spot1 = Offset(
                x = w * (0.24f + 0.18f * sin(p)),
                y = h * (0.32f + 0.22f * cos(p * 1.3f))
            )
            val spot2 = Offset(
                x = w * (0.78f + 0.16f * cos(p + 2.1f)),
                y = h * (0.68f + 0.20f * sin(p + 1.4f))
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(surfaces.milkShimmerSpot, Color.Transparent),
                    center = spot1,
                    radius = r
                ),
                radius = r,
                center = spot1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(surfaces.milkShimmerSpot, Color.Transparent),
                    center = spot2,
                    radius = r * 0.85f
                ),
                radius = r * 0.85f,
                center = spot2
            )
        }

        // 4. Чёткое содержимое области (иконки, списки, текст без размытия)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            content = content
        )
    }
}
