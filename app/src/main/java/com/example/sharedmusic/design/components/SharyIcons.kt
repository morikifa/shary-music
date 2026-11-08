package com.example.sharedmusic.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyDimens
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// Отрисовка векторного значка вкладки нижней панели строго по референсу
@Composable
fun SharyTabIcon(
    tab: SharyTab,
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.BottomNavIconSize)
) {
    Canvas(modifier = modifier) {
        val unit = min(size.width, size.height) / 24f
        val stroke = Stroke(
            width = 1.85f * unit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (tab) {
            SharyTab.LIBRARY -> drawLibraryIcon(unit, tint, stroke)
            SharyTab.ROOM -> drawRoomIcon(unit, tint, stroke)
            SharyTab.SETTINGS -> drawSettingsIcon(unit, tint, stroke)
            SharyTab.PROFILE -> drawProfileIcon(unit, tint, stroke)
        }
    }
}

// Векторный знак «+» для центральной круглой кнопки добавления песен
@Composable
fun SharyPlusIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.AddButtonIconSize)
) {
    Canvas(modifier = modifier) {
        val unit = min(size.width, size.height) / 24f
        val strokeWidth = 2.1f * unit

        // Горизонтальная перекладина плюса
        drawLine(
            color = tint,
            start = Offset(6.2f * unit, 12f * unit),
            end = Offset(17.8f * unit, 12f * unit),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        // Вертикальная перекладина плюса
        drawLine(
            color = tint,
            start = Offset(12f * unit, 6.2f * unit),
            end = Offset(12f * unit, 17.8f * unit),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

// 1. Значок «Библиотека»: скруглённый квадрат спереди и Г-образный контур карточки позади слева-снизу
private fun DrawScope.drawLibraryIcon(
    unit: Float,
    tint: Color,
    stroke: Stroke
) {
    drawRoundRect(
        color = tint,
        topLeft = Offset(7.0f * unit, 3.5f * unit),
        size = Size(13.5f * unit, 13.5f * unit),
        cornerRadius = CornerRadius(2.0f * unit, 2.0f * unit),
        style = stroke
    )

    val backCardPath = Path().apply {
        moveTo(3.5f * unit, 8.2f * unit)
        lineTo(3.5f * unit, 18.5f * unit)
        quadraticTo(
            3.5f * unit,
            20.5f * unit,
            5.5f * unit,
            20.5f * unit
        )
        lineTo(15.8f * unit, 20.5f * unit)
    }
    drawPath(
        path = backCardPath,
        color = tint,
        style = stroke
    )
}

// 2. Значок «Комната»: два человека рядом (слева крупнее, справа чуть меньше)
private fun DrawScope.drawRoomIcon(
    unit: Float,
    tint: Color,
    stroke: Stroke
) {
    // Голова и плечи основного человека слева
    drawCircle(
        color = tint,
        radius = 3.1f * unit,
        center = Offset(8.8f * unit, 8.2f * unit),
        style = stroke
    )
    drawArc(
        color = tint,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(3.0f * unit, 14.0f * unit),
        size = Size(11.6f * unit, 10.8f * unit),
        style = stroke
    )

    // Голова и дуга правого плеча второго участника
    drawCircle(
        color = tint,
        radius = 2.35f * unit,
        center = Offset(16.6f * unit, 9.4f * unit),
        style = stroke
    )
    drawArc(
        color = tint,
        startAngle = 248f,
        sweepAngle = 112f,
        useCenter = false,
        topLeft = Offset(12.6f * unit, 14.6f * unit),
        size = Size(8.4f * unit, 9.6f * unit),
        style = stroke
    )
}

// 3. Значок «Настройки»: вертикальный шестигранник с кружком в центре
private fun DrawScope.drawSettingsIcon(
    unit: Float,
    tint: Color,
    stroke: Stroke
) {
    val cx = 12f * unit
    val cy = 12f * unit
    val radius = 9.0f * unit
    val trimRatio = 0.15f

    val vertices = List(6) { index ->
        val angleRad = Math.toRadians((-90.0 + index * 60.0))
        Offset(
            x = cx + (radius * cos(angleRad)).toFloat(),
            y = cy + (radius * sin(angleRad)).toFloat()
        )
    }

    val hexPath = Path().apply {
        for (i in 0 until 6) {
            val prev = vertices[(i + 5) % 6]
            val curr = vertices[i]
            val next = vertices[(i + 1) % 6]

            val enter = Offset(
                x = curr.x + (prev.x - curr.x) * trimRatio,
                y = curr.y + (prev.y - curr.y) * trimRatio
            )
            val exit = Offset(
                x = curr.x + (next.x - curr.x) * trimRatio,
                y = curr.y + (next.y - curr.y) * trimRatio
            )

            if (i == 0) {
                moveTo(enter.x, enter.y)
            } else {
                lineTo(enter.x, enter.y)
            }
            quadraticTo(curr.x, curr.y, exit.x, exit.y)
        }
        close()
    }

    drawPath(
        path = hexPath,
        color = tint,
        style = stroke
    )

    drawCircle(
        color = tint,
        radius = 3.0f * unit,
        center = Offset(cx, cy),
        style = stroke
    )
}

// 4. Значок «Профиль»: контур одного человека (голова и дуга плеч)
private fun DrawScope.drawProfileIcon(
    unit: Float,
    tint: Color,
    stroke: Stroke
) {
    drawCircle(
        color = tint,
        radius = 3.5f * unit,
        center = Offset(12f * unit, 8.0f * unit),
        style = stroke
    )
    drawArc(
        color = tint,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(5.2f * unit, 14.2f * unit),
        size = Size(13.6f * unit, 11.2f * unit),
        style = stroke
    )
}
