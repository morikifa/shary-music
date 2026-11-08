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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyDimens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Универсальный отрисовщик значка нижней панели по типу вкладки
@Composable
fun SharyBottomTabIcon(
    tab: SharyTab,
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.BottomNavIconSize)
) {
    when (tab) {
        SharyTab.LIBRARY -> SharyLibraryIcon(tint = tint, modifier = modifier)
        SharyTab.ROOM -> SharyRoomIcon(tint = tint, modifier = modifier)
        SharyTab.SETTINGS -> SharySettingsIcon(tint = tint, modifier = modifier)
        SharyTab.PROFILE -> SharyProfileIcon(tint = tint, modifier = modifier)
    }
}

// Иконка 1 (Библиотека): 2 прямые вертикальные книги + 1 наклонённая вправо книга
@Composable
fun SharyLibraryIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.BottomNavIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.9f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        drawLine(
            color = tint,
            start = Offset(4.8f * u, 4.5f * u),
            end = Offset(4.8f * u, 19.5f * u),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(9.5f * u, 4.5f * u),
            end = Offset(9.5f * u, 19.5f * u),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )

        val tiltedBook = Path().apply {
            moveTo(13.2f * u, 5.4f * u)
            lineTo(16.9f * u, 4.4f * u)
            lineTo(20.1f * u, 18.5f * u)
            lineTo(16.4f * u, 19.5f * u)
            close()
        }
        drawPath(path = tiltedBook, color = tint, style = stroke)
    }
}

// Иконка 2 (Комната): два человека рядом — основной силуэт впереди и второй справа позади
@Composable
fun SharyRoomIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.BottomNavIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.85f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        drawCircle(
            color = tint,
            radius = 3.2f * u,
            center = Offset(9.0f * u, 8.2f * u),
            style = stroke
        )
        val frontShoulders = Path().apply {
            moveTo(3.2f * u, 19.2f * u)
            cubicTo(
                3.6f * u, 14.8f * u,
                6.0f * u, 13.5f * u,
                9.0f * u, 13.5f * u
            )
            cubicTo(
                12.0f * u, 13.5f * u,
                14.4f * u, 14.8f * u,
                14.8f * u, 19.2f * u
            )
        }
        drawPath(path = frontShoulders, color = tint, style = stroke)

        val secondaryHead = Path().apply {
            addArc(
                oval = androidx.compose.ui.geometry.Rect(
                    left = 13.3f * u,
                    top = 5.6f * u,
                    right = 18.7f * u,
                    bottom = 11.0f * u
                ),
                startAngleDegrees = -115f,
                sweepAngleDegrees = 230f
            )
        }
        drawPath(path = secondaryHead, color = tint, style = stroke)

        val backShoulders = Path().apply {
            moveTo(16.2f * u, 13.7f * u)
            cubicTo(
                18.7f * u, 13.9f * u,
                20.5f * u, 15.4f * u,
                21.0f * u, 19.0f * u
            )
        }
        drawPath(path = backShoulders, color = tint, style = stroke)
    }
}

// Иконка 3 (Настройки): вертикальная шестигранная гайка с круглым отверстием внутри
@Composable
fun SharySettingsIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.BottomNavIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.85f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.cornerPathEffect(1.6f * u)
        )

        val cx = 12f * u
        val cy = 12f * u
        val r = 8.4f * u

        val hex = Path().apply {
            for (i in 0 until 6) {
                val angle = (-PI / 2.0) + i * (PI / 3.0)
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(path = hex, color = tint, style = stroke)

        drawCircle(
            color = tint,
            radius = 2.8f * u,
            center = Offset(cx, cy),
            style = Stroke(width = 1.85f * u)
        )
    }
}

// Иконка 4 (Профиль): контур одного человека (голова и дуга плеч)
@Composable
fun SharyProfileIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.BottomNavIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.85f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        drawCircle(
            color = tint,
            radius = 3.6f * u,
            center = Offset(12f * u, 8.0f * u),
            style = stroke
        )
        val shoulders = Path().apply {
            moveTo(5.0f * u, 19.4f * u)
            cubicTo(
                5.5f * u, 14.8f * u,
                8.3f * u, 13.6f * u,
                12.0f * u, 13.6f * u
            )
            cubicTo(
                15.7f * u, 13.6f * u,
                18.5f * u, 14.8f * u,
                19.0f * u, 19.4f * u
            )
        }
        drawPath(path = shoulders, color = tint, style = stroke)
    }
}

// Иконка "+" внутри увеличенного в 1.8 раза центрального круга (на окнах кроме Комнаты)
@Composable
fun SharyPlusIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.CenterCircleIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val strokeWidth = 2.1f * u
        drawLine(
            color = tint,
            start = Offset(12f * u, 5.2f * u),
            end = Offset(12f * u, 18.8f * u),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(5.2f * u, 12f * u),
            end = Offset(18.8f * u, 12f * u),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

// Иконка Воспроизведения / Паузы внутри центрального круга на вкладке 2 (Комната, как на 1-м фото)
@Composable
fun SharyPlayPauseIcon(
    isPlaying: Boolean,
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.CenterCircleIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        if (isPlaying) {
            // Две аккуратные вертикальные планки паузы
            val barWidth = 3.2f * u
            val barHeight = 13.2f * u
            val radius = CornerRadius(1.5f * u, 1.5f * u)
            drawRoundRect(
                color = tint,
                topLeft = Offset(7.2f * u, 5.4f * u),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(13.6f * u, 5.4f * u),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )
        } else {
            // Сплошной скруглённый треугольник Play (чуть смещён вправо для оптического центра круга, как на 1-м фото)
            val playTriangle = Path().apply {
                moveTo(8.3f * u, 5.8f * u)
                lineTo(18.5f * u, 12.0f * u)
                lineTo(8.3f * u, 18.2f * u)
                close()
            }
            drawPath(path = playTriangle, color = tint, style = Fill)
            drawPath(
                path = playTriangle,
                color = tint,
                style = Stroke(
                    width = 1.8f * u,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

// Механика 1 (слева от Play): Перемешивание (Shuffle) — две перекрещивающиеся изогнутые стрелки (как на 1-м фото)
@Composable
fun SharyShuffleIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.RoomTransportIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.85f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Линия сверху-слева вниз-вправо со стрелкой
        val topToBottom = Path().apply {
            moveTo(3.5f * u, 7.2f * u)
            cubicTo(
                9.2f * u, 7.2f * u,
                11.6f * u, 16.8f * u,
                19.4f * u, 16.8f * u
            )
        }
        drawPath(path = topToBottom, color = tint, style = stroke)

        val bottomArrowHead = Path().apply {
            moveTo(16.9f * u, 14.4f * u)
            lineTo(19.8f * u, 16.8f * u)
            lineTo(16.9f * u, 19.2f * u)
        }
        drawPath(path = bottomArrowHead, color = tint, style = stroke)

        // Линия снизу-слева вверх-вправо со стрелкой
        val bottomToTop = Path().apply {
            moveTo(3.5f * u, 16.8f * u)
            cubicTo(
                9.2f * u, 16.8f * u,
                11.6f * u, 7.2f * u,
                19.4f * u, 7.2f * u
            )
        }
        drawPath(path = bottomToTop, color = tint, style = stroke)

        val topArrowHead = Path().apply {
            moveTo(16.9f * u, 4.8f * u)
            lineTo(19.8f * u, 7.2f * u)
            lineTo(16.9f * u, 9.6f * u)
        }
        drawPath(path = topArrowHead, color = tint, style = stroke)
    }
}

// Механика 2 (слева у круга Play): Предыдущий трек |◀ (как на 1-м фото)
@Composable
fun SharySkipPreviousIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.RoomTransportIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f

        // Левая вертикальная планка
        drawRoundRect(
            color = tint,
            topLeft = Offset(5.0f * u, 5.6f * u),
            size = Size(2.2f * u, 12.8f * u),
            cornerRadius = CornerRadius(1.1f * u, 1.1f * u)
        )

        // Сплошной скруглённый треугольник влево
        val triangle = Path().apply {
            moveTo(18.4f * u, 6.2f * u)
            lineTo(9.4f * u, 12.0f * u)
            lineTo(18.4f * u, 17.8f * u)
            close()
        }
        drawPath(path = triangle, color = tint, style = Fill)
        drawPath(
            path = triangle,
            color = tint,
            style = Stroke(
                width = 1.4f * u,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

// Механика 3 (справа у круга Play): Следующий трек ▶| (как на 1-м фото)
@Composable
fun SharySkipNextIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.RoomTransportIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f

        // Сплошной скруглённый треугольник вправо
        val triangle = Path().apply {
            moveTo(5.6f * u, 6.2f * u)
            lineTo(14.6f * u, 12.0f * u)
            lineTo(5.6f * u, 17.8f * u)
            close()
        }
        drawPath(path = triangle, color = tint, style = Fill)
        drawPath(
            path = triangle,
            color = tint,
            style = Stroke(
                width = 1.4f * u,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Правая вертикальная планка
        drawRoundRect(
            color = tint,
            topLeft = Offset(16.8f * u, 5.6f * u),
            size = Size(2.2f * u, 12.8f * u),
            cornerRadius = CornerRadius(1.1f * u, 1.1f * u)
        )
    }
}

// Механика 4 (справа от Play): Повтор (Repeat) — петля из двух стрелок (как на 1-м фото)
@Composable
fun SharyRepeatIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.RoomTransportIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.85f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Верхняя скобка со стрелкой вправо
        val topLoop = Path().apply {
            moveTo(4.6f * u, 11.2f * u)
            lineTo(4.6f * u, 8.8f * u)
            cubicTo(
                4.6f * u, 7.4f * u,
                5.4f * u, 6.6f * u,
                6.8f * u, 6.6f * u
            )
            lineTo(18.8f * u, 6.6f * u)
        }
        drawPath(path = topLoop, color = tint, style = stroke)

        val topArrow = Path().apply {
            moveTo(16.4f * u, 4.3f * u)
            lineTo(19.2f * u, 6.6f * u)
            lineTo(16.4f * u, 8.9f * u)
        }
        drawPath(path = topArrow, color = tint, style = stroke)

        // Нижняя скобка со стрелкой влево
        val bottomLoop = Path().apply {
            moveTo(19.4f * u, 12.8f * u)
            lineTo(19.4f * u, 15.2f * u)
            cubicTo(
                19.4f * u, 16.6f * u,
                18.6f * u, 17.4f * u,
                17.2f * u, 17.4f * u
            )
            lineTo(5.2f * u, 17.4f * u)
        }
        drawPath(path = bottomLoop, color = tint, style = stroke)

        val bottomArrow = Path().apply {
            moveTo(7.6f * u, 15.1f * u)
            lineTo(4.8f * u, 17.4f * u)
            lineTo(7.6f * u, 19.7f * u)
        }
        drawPath(path = bottomArrow, color = tint, style = stroke)
    }
}
