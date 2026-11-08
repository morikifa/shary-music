package com.example.sharedmusic.design.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.sqrt

// Область 4 (из 4): Нижняя док-область One UI Blur со своим margin от экрана и плавным центральным вырезом
@Composable
fun SharyBottomArea(
    modifier: Modifier = Modifier,
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = 0.dp,
        end = SharyDimens.ScreenOuterMargin,
        bottom = SharyDimens.ScreenOuterMargin
    ),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val glass = SharyThemeTokens.glass

    // Нижние внешние углы концентричны углу телефона (40 - 12 = 28.dp),
    // а вырез сверху построен по правилу outerRadius (28.dp) = innerRadius (20.dp) + padding (8.dp)
    val bottomDockShape = BottomDockNotchShape(
        topCornerRadius = SharyDimens.PanelAdjacentRadius,
        bottomCornerRadius = SharyDimens.PanelOuterRadius,
        cutoutOuterRadius = SharyDimens.BottomNotchOuterRadius,
        shoulderRadius = SharyDimens.BottomNotchShoulderRadius,
        cutoutCenterOffsetY = SharyDimens.BottomNotchCenterOffsetY
    )

    OneUiGlassBox(
        shape = bottomDockShape,
        fillColor = glass.barFill,
        frostTopColor = glass.barFrostTop,
        frostBottomColor = glass.barFrostBottom,
        borderTopColor = glass.barBorderTop,
        borderBottomColor = glass.barBorderBottom,
        shadowTintColor = glass.shadowTint,
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth()
            .height(SharyDimens.BottomAreaHeight),
        content = content
    )
}

// Векторная форма нижней панели с плавным касательным переходом в полукруглый вырез по центру
@Immutable
class BottomDockNotchShape(
    private val topCornerRadius: Dp,
    private val bottomCornerRadius: Dp,
    private val cutoutOuterRadius: Dp,
    private val shoulderRadius: Dp,
    private val cutoutCenterOffsetY: Dp
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) {
            return Outline.Generic(Path())
        }

        val rTop = with(density) { topCornerRadius.toPx() }
            .coerceIn(0f, min(w / 4f, h / 2f))
        val rBottom = with(density) { bottomCornerRadius.toPx() }
            .coerceIn(0f, min(w / 4f, h / 2f))
        val rc = with(density) { cutoutOuterRadius.toPx() }
            .coerceIn(1f, min(w * 0.28f, h * 0.65f))
        val rs = with(density) { shoulderRadius.toPx() }
            .coerceIn(1f, w * 0.12f)
        val yc = with(density) { cutoutCenterOffsetY.toPx() }
            .coerceIn(-rc + 2f, rs - 1f)

        // Точный расчёт точек касания плечевых дуг (rs) с центральной окружностью выреза (rc)
        val cx = w / 2f
        val dy = rs - yc
        val hypot = rc + rs
        val dx = sqrt((hypot * hypot - dy * dy).coerceAtLeast(0f))
        val alphaDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

        val path = Path().apply {
            // 1. Верхний левый угол
            moveTo(0f, rTop)
            arcTo(
                rect = Rect(0f, 0f, 2f * rTop, 2f * rTop),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // 2. Прямой участок до левого плеча и плавный вход в центральный вырез
            if (cx - dx > rTop) {
                lineTo(cx - dx, 0f)
                arcTo(
                    rect = Rect(cx - dx - rs, 0f, cx - dx + rs, 2f * rs),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 90f - alphaDeg,
                    forceMoveTo = false
                )
                arcTo(
                    rect = Rect(cx - rc, yc - rc, cx + rc, yc + rc),
                    startAngleDegrees = 180f - alphaDeg,
                    sweepAngleDegrees = -(180f - 2f * alphaDeg),
                    forceMoveTo = false
                )
                arcTo(
                    rect = Rect(cx + dx - rs, 0f, cx + dx + rs, 2f * rs),
                    startAngleDegrees = 180f + alphaDeg,
                    sweepAngleDegrees = 90f - alphaDeg,
                    forceMoveTo = false
                )
            }

            // 3. Верхний правый угол
            lineTo(w - rTop, 0f)
            arcTo(
                rect = Rect(w - 2f * rTop, 0f, w, 2f * rTop),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // 4. Правая грань и нижний правый угол
            lineTo(w, h - rBottom)
            arcTo(
                rect = Rect(w - 2f * rBottom, h - 2f * rBottom, w, h),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            // 5. Нижняя грань и нижний левый угол
            lineTo(rBottom, h)
            arcTo(
                rect = Rect(0f, h - 2f * rBottom, 2f * rBottom, h),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )

            close()
        }

        return Outline.Generic(path)
    }
}
