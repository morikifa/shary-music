package com.example.sharedmusic.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.min

// Область 2 (из 4): Верхняя полупрозрачная серая панель со слегка заметным скруглённым проёмом
// сверху посередине под камеру и разговорный динамик, логотипом SHARY слева и лупой поиска справа
@Composable
fun SharyTopArea(
    modifier: Modifier = Modifier,
    isSearchActive: Boolean = false,
    onLogoClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = SharyDimens.ScreenOuterMargin,
        end = SharyDimens.ScreenOuterMargin,
        bottom = 0.dp
    ),
    centerContent: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces

    val topShape = remember {
        TopCameraNotchShape(
            cornerRadius = SharyDimens.PanelOuterRadius,
            notchWidth = SharyDimens.TopCameraNotchWidth,
            notchDepth = SharyDimens.TopCameraNotchDepth,
            curveSpan = SharyDimens.TopCameraNotchCurveSpan
        )
    }

    OneUiGlassBox(
        shape = topShape,
        fillColor = surfaces.barFill,
        borderColor = surfaces.barBorder,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth()
            .height(SharyDimens.TopAreaHeight)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Слева: фирменный логотип SHARY с увеличением при нажатии/зажиме
            TopBarActionButton(
                label = stringResource(R.string.action_app_logo),
                isSelected = false,
                onClick = onLogoClick
            ) {
                SharyLogoMark(
                    primaryColor = surfaces.logoPrimaryBar,
                    secondaryColor = surfaces.logoSecondaryBar,
                    modifier = Modifier.size(SharyDimens.TopBarIconSize)
                )
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
                content = centerContent
            )

            // Справа: лупа поиска (слегка увеличивается при активном поиске и при зажиме)
            TopBarActionButton(
                label = stringResource(R.string.action_search),
                isSelected = isSearchActive,
                onClick = onSearchClick
            ) {
                SharySearchIcon(
                    tint = surfaces.navIconSelected,
                    modifier = Modifier.size(SharyDimens.TopBarIconSize)
                )
            }
        }
    }
}

@Composable
private fun TopBarActionButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = rememberSharyInteractiveScale(isSelected = isSelected, isPressed = isPressed)

    val circleColor by animateColorAsState(
        targetValue = when {
            isSelected -> surfaces.navSelectionCircleSelected
            isPressed -> surfaces.navSelectionCirclePressed
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 140),
        label = "topBarPressCircle"
    )

    Box(
        modifier = Modifier
            .size(SharyDimens.TopBarTouchTargetSize)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .drawBehind {
                drawCircle(
                    color = circleColor,
                    radius = size.minDimension / 2f
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
    }
}

// Форма верхней панели со скруглёнными углами (16.dp) и небольшим плавным проёмом сверху посередине под камеру и динамик
class TopCameraNotchShape(
    private val cornerRadius: Dp,
    private val notchWidth: Dp,
    private val notchDepth: Dp,
    private val curveSpan: Dp
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = with(density) {
        val w = size.width
        val h = size.height
        val corner = min(cornerRadius.toPx(), min(w, h) / 2f)
        val flatHalfW = (notchWidth.toPx() / 2f).coerceAtLeast(4f)
        val depth = notchDepth.toPx().coerceIn(0f, h * 0.35f)
        val span = curveSpan.toPx().coerceAtLeast(4f)
        val cx = w / 2f

        val leftStart = cx - flatHalfW - span
        val leftFloor = cx - flatHalfW
        val rightFloor = cx + flatHalfW
        val rightEnd = cx + flatHalfW + span

        if (leftStart <= corner + 4f || rightEnd >= w - corner - 4f || depth <= 0.5f) {
            val simple = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = Rect(0f, 0f, w, h),
                        radiusX = corner,
                        radiusY = corner
                    )
                )
            }
            return Outline.Generic(simple)
        }

        val path = Path().apply {
            moveTo(corner, 0f)
            lineTo(leftStart, 0f)

            // Плавный скруглённый спуск в проём под камеру и динамик
            cubicTo(
                leftStart + span * 0.52f, 0f,
                leftFloor - span * 0.48f, depth,
                leftFloor, depth
            )

            // Горизонтальное дно небольшого выреза
            lineTo(rightFloor, depth)

            // Плавный скруглённый подъём обратно к верхнему краю
            cubicTo(
                rightFloor + span * 0.48f, depth,
                rightEnd - span * 0.52f, 0f,
                rightEnd, 0f
            )

            lineTo(w - corner, 0f)

            arcTo(
                rect = Rect(w - 2f * corner, 0f, w, 2f * corner),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(w, h - corner)

            arcTo(
                rect = Rect(w - 2f * corner, h - 2f * corner, w, h),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(corner, h)

            arcTo(
                rect = Rect(0f, h - 2f * corner, 2f * corner, h),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(0f, corner)

            arcTo(
                rect = Rect(0f, 0f, 2f * corner, 2f * corner),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            close()
        }

        Outline.Generic(path)
    }
}
