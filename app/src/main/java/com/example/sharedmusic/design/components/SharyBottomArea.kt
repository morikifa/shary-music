package com.example.sharedmusic.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.sqrt

// Область 4 (из 4): Нижняя полупрозрачная панель навигации с увеличенным вырезом под круг «+»,
// четырьмя значками переключения вкладок и центральной круглой кнопкой добавления песен
@Composable
fun SharyBottomArea(
    selectedTab: SharyTab,
    onTabSelect: (SharyTab) -> Unit,
    onAddSongsClick: () -> Unit,
    modifier: Modifier = Modifier,
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = 0.dp,
        end = SharyDimens.ScreenOuterMargin,
        bottom = SharyDimens.ScreenOuterMargin
    )
) {
    val surfaces = SharyThemeTokens.surfaces

    // Форма нижней серой области с умеренным скруглением (16.dp) и увеличенным вырезом (радиус 34.dp)
    val bottomDockShape = BottomDockNotchShape(
        topCornerRadius = SharyDimens.PanelOuterRadius,
        bottomCornerRadius = SharyDimens.PanelOuterRadius,
        cutoutOuterRadius = SharyDimens.BottomNotchOuterRadius,
        shoulderRadius = SharyDimens.BottomNotchShoulderRadius,
        cutoutCenterOffsetY = SharyDimens.BottomNotchCenterOffsetY
    )

    // Общая высота контейнера включает верхнюю половину круга «+», выступающую над панелью на 26.dp
    val totalWrapperHeight = SharyDimens.BottomAreaBarHeight + SharyDimens.BottomNotchInnerRadius

    // Ширина свободного окна между левой и правой парами иконок под центральный вырез
    val centerCutoutSpan = (SharyDimens.BottomNotchOuterRadius + SharyDimens.BottomNotchShoulderRadius) * 2

    Box(
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth()
            .height(totalWrapperHeight)
    ) {
        // Сама полупрозрачная серая панель навигации в нижней части контейнера
        OneUiGlassBox(
            shape = bottomDockShape,
            fillColor = surfaces.barFill,
            borderColor = surfaces.barBorder,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(SharyDimens.BottomAreaBarHeight)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Левое крыло: Библиотека и Комната
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SharyBottomTabItem(
                        tab = SharyTab.LIBRARY,
                        isSelected = selectedTab == SharyTab.LIBRARY,
                        onClick = { onTabSelect(SharyTab.LIBRARY) }
                    )
                    SharyBottomTabItem(
                        tab = SharyTab.ROOM,
                        isSelected = selectedTab == SharyTab.ROOM,
                        onClick = { onTabSelect(SharyTab.ROOM) }
                    )
                }

                // Пространство под центральный полукруглый вырез и кнопку «+»
                Spacer(modifier = Modifier.width(centerCutoutSpan))

                // Правое крыло: Настройки и Профиль
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SharyBottomTabItem(
                        tab = SharyTab.SETTINGS,
                        isSelected = selectedTab == SharyTab.SETTINGS,
                        onClick = { onTabSelect(SharyTab.SETTINGS) }
                    )
                    SharyBottomTabItem(
                        tab = SharyTab.PROFILE,
                        isSelected = selectedTab == SharyTab.PROFILE,
                        onClick = { onTabSelect(SharyTab.PROFILE) }
                    )
                }
            }
        }

        // Круг со знаком «+», центр которого точно совпадает с центром полукруглого выреза панели
        SharyAddSongsButton(
            onClick = onAddSongsClick,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

// Отдельная кнопка вкладки: при нажатии или активном выборе за иконкой появляется полупрозрачный круг Cherry
@Composable
private fun SharyBottomTabItem(
    tab: SharyTab,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val label = stringResource(tab.labelResId)

    // Плавное появление полупрозрачного круга Cherry (#411018) при нажатии и выборе вкладки
    val targetCircleColor = when {
        isSelected -> surfaces.navSelectionCircleSelected
        isPressed -> surfaces.navSelectionCirclePressed
        else -> Color.Transparent
    }
    val circleColor by animateColorAsState(
        targetValue = targetCircleColor,
        animationSpec = tween(durationMillis = 160),
        label = "navCherryCircle"
    )

    val targetIconTint = if (isSelected || isPressed) {
        surfaces.navIconSelected
    } else {
        surfaces.navIconInactive
    }
    val iconTint by animateColorAsState(
        targetValue = targetIconTint,
        animationSpec = tween(durationMillis = 160),
        label = "navIconTint"
    )

    Box(
        modifier = Modifier
            .size(SharyDimens.BottomNavTouchTargetSize)
            .semantics {
                contentDescription = label
                role = Role.Tab
                selected = isSelected
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Полупрозрачный круг цвета Cherry позади выбранного или нажатого значка
        Box(
            modifier = Modifier
                .size(SharyDimens.BottomNavSelectionCircleSize)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            SharyTabIcon(
                tab = tab,
                tint = iconTint
            )
        }
    }
}

// Центральная круглая кнопка со знаком «+» для добавления одной или сразу нескольких песен
@Composable
private fun SharyAddSongsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val label = stringResource(R.string.action_add_songs)

    val backgroundColor by animateColorAsState(
        targetValue = if (isPressed) {
            surfaces.addCircleContainerPressed
        } else {
            surfaces.addCircleContainer
        },
        animationSpec = tween(durationMillis = 140),
        label = "addCircleColor"
    )

    Box(
        modifier = modifier
            .size(SharyDimens.AddButtonSize)
            .clip(CircleShape)
            .background(backgroundColor)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        SharyPlusIcon(tint = surfaces.addCircleIcon)
    }
}

// Векторная форма нижней панели с умеренным скруглением и увеличенным вырезом под круг «+»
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
            .coerceIn(1f, min(w * 0.34f, h * 0.78f))
        val rs = with(density) { shoulderRadius.toPx() }
            .coerceIn(1f, w * 0.12f)
        val yc = with(density) { cutoutCenterOffsetY.toPx() }
            .coerceIn(-rc + 2f, rs - 1f)

        // Точный расчёт точек сопряжения плечевых дуг (rs) с центральной дугой выреза (rc)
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

            // 2. Прямой участок до левого плеча и плавный вход в центральный вырез под круг «+»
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
