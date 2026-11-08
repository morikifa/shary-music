package com.example.sharedmusic.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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

// Координаты 21 вертикальной капсулы фирменного логотипа SHARY (из logo-shary.jpg):
// (cx, yTop, yBottom, isSecondaryMilk)
private data class SharyLogoBar(
    val cx: Float,
    val yTop: Float,
    val yBottom: Float,
    val isSecondary: Boolean
)

private val SHARY_LOGO_BARS = listOf(
    SharyLogoBar(0.1683f, 0.4407f, 0.6208f, true),
    SharyLogoBar(0.2371f, 0.3315f, 0.5183f, false),
    SharyLogoBar(0.2371f, 0.5654f, 0.7284f, true),
    SharyLogoBar(0.3082f, 0.2611f, 0.5466f, false),
    SharyLogoBar(0.3082f, 0.6269f, 0.7932f, true),
    SharyLogoBar(0.3820f, 0.2195f, 0.3930f, false),
    SharyLogoBar(0.3820f, 0.4396f, 0.5771f, false),
    SharyLogoBar(0.3820f, 0.6657f, 0.8309f, true),
    SharyLogoBar(0.4569f, 0.1984f, 0.3775f, false),
    SharyLogoBar(0.4569f, 0.4706f, 0.5998f, false),
    SharyLogoBar(0.4569f, 0.6885f, 0.8509f, false),
    SharyLogoBar(0.5324f, 0.1990f, 0.3947f, false),
    SharyLogoBar(0.5324f, 0.4945f, 0.6242f, false),
    SharyLogoBar(0.5324f, 0.6790f, 0.8509f, false),
    SharyLogoBar(0.6085f, 0.2262f, 0.4202f, false),
    SharyLogoBar(0.6085f, 0.5100f, 0.8287f, false),
    SharyLogoBar(0.6840f, 0.2783f, 0.4590f, true),
    SharyLogoBar(0.6840f, 0.5344f, 0.7894f, false),
    SharyLogoBar(0.7556f, 0.3304f, 0.5177f, true),
    SharyLogoBar(0.7556f, 0.5649f, 0.7256f, false),
    SharyLogoBar(0.8244f, 0.4351f, 0.6170f, false)
)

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

// Иконка 1 (Библиотека — возвращённый изначальный значок с 1-го макета):
// скруглённый квадрат альбома с восьмой нотой внутри и второй подложкой-уголком снизу слева
@Composable
fun SharyLibraryIcon(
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

        // Нижний левый уголок второго альбома в стопке
        val backLayer = Path().apply {
            moveTo(4.0f * u, 8.2f * u)
            lineTo(4.0f * u, 17.4f * u)
            cubicTo(
                4.0f * u, 19.0f * u,
                5.0f * u, 20.0f * u,
                6.6f * u, 20.0f * u
            )
            lineTo(15.8f * u, 20.0f * u)
        }
        drawPath(path = backLayer, color = tint, style = stroke)

        // Передний скруглённый квадрат альбома
        drawRoundRect(
            color = tint,
            topLeft = Offset(7.4f * u, 4.0f * u),
            size = Size(12.6f * u, 12.6f * u),
            cornerRadius = CornerRadius(2.6f * u, 2.6f * u),
            style = stroke
        )

        // Восьмая нота внутри переднего квадрата
        drawCircle(
            color = tint,
            radius = 1.7f * u,
            center = Offset(12.3f * u, 12.7f * u),
            style = Fill
        )
        val noteStemAndFlag = Path().apply {
            moveTo(13.8f * u, 12.6f * u)
            lineTo(13.8f * u, 7.3f * u)
            lineTo(16.6f * u, 8.0f * u)
        }
        drawPath(
            path = noteStemAndFlag,
            color = tint,
            style = Stroke(
                width = 1.65f * u,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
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
                oval = Rect(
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

// Векторный логотип SHARY (21 капсула с буквой "S"):
// используется слева в верхней панели в фирменных цветах и в виде серой заглушки обложки песни
@Composable
fun SharyLogoMark(
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier.size(SharyDimens.TopBarIconSize)
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f

        // Нормализуем эмблему (исходный размах ~0.70) так, чтобы она заполняла 88% квадрата иконки
        val scale = (s * 0.88f) / 0.70f
        val barWidth = 0.041f * scale
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        for (bar in SHARY_LOGO_BARS) {
            val xc = ox + s * 0.5f + (bar.cx - 0.49635f) * scale
            val yt = oy + s * 0.5f + (bar.yTop - 0.52465f) * scale
            val yb = oy + s * 0.5f + (bar.yBottom - 0.52465f) * scale
            val barColor = if (bar.isSecondary) secondaryColor else primaryColor

            drawRoundRect(
                color = barColor,
                topLeft = Offset(xc - barWidth / 2f, yt),
                size = Size(barWidth, (yb - yt).coerceAtLeast(barWidth)),
                cornerRadius = radius
            )
        }
    }
}

// Иконка лупы поиска справа в верхней панели (такого же размера, как логотип SHARY слева)
@Composable
fun SharySearchIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.TopBarIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val strokeWidth = 2.0f * u

        drawCircle(
            color = tint,
            radius = 6.8f * u,
            center = Offset(10.6f * u, 10.6f * u),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(15.6f * u, 15.6f * u),
            end = Offset(20.2f * u, 20.2f * u),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

// Иконка 1-й подвкладки в Библиотеке: нота + справа снизу значок загрузки (загруженная музыка)
@Composable
fun SharyNoteDownloadedIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.SubTabIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f

        // Основная восьмая нота слева/вверху
        drawCircle(
            color = tint,
            radius = 2.8f * u,
            center = Offset(7.4f * u, 16.5f * u),
            style = Fill
        )
        val stemAndFlag = Path().apply {
            moveTo(9.9f * u, 16.4f * u)
            lineTo(9.9f * u, 4.6f * u)
            cubicTo(
                13.0f * u, 5.0f * u,
                15.0f * u, 6.5f * u,
                15.4f * u, 9.0f * u
            )
        }
        drawPath(
            path = stemAndFlag,
            color = tint,
            style = Stroke(
                width = 1.9f * u,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Значок загрузки справа снизу (стрелка вниз + полочка)
        val badgeStroke = 1.75f * u
        drawLine(
            color = tint,
            start = Offset(17.5f * u, 12.0f * u),
            end = Offset(17.5f * u, 18.2f * u),
            strokeWidth = badgeStroke,
            cap = StrokeCap.Round
        )
        val arrowHead = Path().apply {
            moveTo(15.0f * u, 15.9f * u)
            lineTo(17.5f * u, 18.5f * u)
            lineTo(20.0f * u, 15.9f * u)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(
                width = badgeStroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        drawLine(
            color = tint,
            start = Offset(14.6f * u, 20.6f * u),
            end = Offset(20.4f * u, 20.6f * u),
            strokeWidth = badgeStroke,
            cap = StrokeCap.Round
        )
    }
}

// Иконка сердечка (для 2-й подвкладки «Понравившиеся» и для кнопки лайка у каждой песни)
@Composable
fun SharyHeartIcon(
    filled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.SongActionIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val heartPath = Path().apply {
            moveTo(12.0f * u, 20.1f * u)
            cubicTo(
                6.8f * u, 16.0f * u,
                3.3f * u, 12.7f * u,
                3.3f * u, 8.7f * u
            )
            cubicTo(
                3.3f * u, 5.8f * u,
                5.5f * u, 3.8f * u,
                8.2f * u, 3.8f * u
            )
            cubicTo(
                9.9f * u, 3.8f * u,
                11.3f * u, 4.6f * u,
                12.0f * u, 5.9f * u
            )
            cubicTo(
                12.7f * u, 4.6f * u,
                14.1f * u, 3.8f * u,
                15.8f * u, 3.8f * u
            )
            cubicTo(
                18.5f * u, 3.8f * u,
                20.7f * u, 5.8f * u,
                20.7f * u, 8.7f * u
            )
            cubicTo(
                20.7f * u, 12.7f * u,
                17.2f * u, 16.0f * u,
                12.0f * u, 20.1f * u
            )
            close()
        }

        if (filled) {
            drawPath(path = heartPath, color = tint, style = Fill)
        } else {
            drawPath(
                path = heartPath,
                color = tint,
                style = Stroke(
                    width = 1.85f * u,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

// Иконка корзины для удаления песни из приложения
@Composable
fun SharyTrashIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.SongActionIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f
        val stroke = Stroke(
            width = 1.75f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Верхняя крышка и ручка корзины
        drawLine(
            color = tint,
            start = Offset(4.4f * u, 6.6f * u),
            end = Offset(19.6f * u, 6.6f * u),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        val handle = Path().apply {
            moveTo(9.2f * u, 6.5f * u)
            lineTo(9.2f * u, 4.7f * u)
            cubicTo(9.2f * u, 4.0f * u, 9.8f * u, 3.6f * u, 10.6f * u, 3.6f * u)
            lineTo(13.4f * u, 3.6f * u)
            cubicTo(14.2f * u, 3.6f * u, 14.8f * u, 4.0f * u, 14.8f * u, 4.7f * u)
            lineTo(14.8f * u, 6.5f * u)
        }
        drawPath(path = handle, color = tint, style = stroke)

        // Корпус корзины
        val body = Path().apply {
            moveTo(6.4f * u, 6.8f * u)
            lineTo(7.3f * u, 18.6f * u)
            cubicTo(7.4f * u, 19.7f * u, 8.2f * u, 20.4f * u, 9.3f * u, 20.4f * u)
            lineTo(14.7f * u, 20.4f * u)
            cubicTo(15.8f * u, 20.4f * u, 16.6f * u, 19.7f * u, 16.7f * u, 18.6f * u)
            lineTo(17.6f * u, 6.8f * u)
        }
        drawPath(path = body, color = tint, style = stroke)

        // Внутренние грани корзины
        drawLine(
            color = tint,
            start = Offset(10.3f * u, 10.2f * u),
            end = Offset(10.6f * u, 16.8f * u),
            strokeWidth = 1.55f * u,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(13.7f * u, 10.2f * u),
            end = Offset(13.4f * u, 16.8f * u),
            strokeWidth = 1.55f * u,
            cap = StrokeCap.Round
        )
    }
}

// Крупный центральный значок пустого плейлиста:
// карточка с вопросительным знаком / крестиком и стрелкой, указывающей вниз на кнопку "+"
@Composable
fun SharyEmptyPlaylistEmblem(
    primaryTint: Color,
    accentTint: Color,
    showArrowToPlus: Boolean = true,
    modifier: Modifier = Modifier.size(SharyDimens.EmptyStateIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 96f
        val cardStroke = Stroke(
            width = 2.6f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Скруглённая карточка трека сверху
        drawRoundRect(
            color = primaryTint,
            topLeft = Offset(22f * u, 8f * u),
            size = Size(52f * u, 48f * u),
            cornerRadius = CornerRadius(12f * u, 12f * u),
            style = cardStroke
        )

        // Знак вопроса внутри карточки («песен пока нет?»)
        val questionArc = Path().apply {
            moveTo(41.5f * u, 24.5f * u)
            cubicTo(
                41.5f * u, 19.2f * u,
                54.5f * u, 19.2f * u,
                54.5f * u, 25.5f * u
            )
            cubicTo(
                54.5f * u, 29.8f * u,
                48.0f * u, 30.6f * u,
                48.0f * u, 35.6f * u
            )
        }
        drawPath(path = questionArc, color = primaryTint, style = cardStroke)
        drawCircle(
            color = primaryTint,
            radius = 1.9f * u,
            center = Offset(48f * u, 42.2f * u)
        )

        // Небольшой значок-крестик в правом верхнем углу карточки («список пуст»)
        drawCircle(
            color = accentTint,
            radius = 9.5f * u,
            center = Offset(72f * u, 14f * u)
        )
        val crossStroke = 2.2f * u
        drawLine(
            color = primaryTint,
            start = Offset(68.6f * u, 10.6f * u),
            end = Offset(75.4f * u, 17.4f * u),
            strokeWidth = crossStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primaryTint,
            start = Offset(75.4f * u, 10.6f * u),
            end = Offset(68.6f * u, 17.4f * u),
            strokeWidth = crossStroke,
            cap = StrokeCap.Round
        )

        // Направляющая стрелка вниз на кнопку добавления песен "+"
        if (showArrowToPlus) {
            drawLine(
                color = primaryTint,
                start = Offset(48f * u, 63f * u),
                end = Offset(48f * u, 87f * u),
                strokeWidth = 2.8f * u,
                cap = StrokeCap.Round
            )
            val downArrow = Path().apply {
                moveTo(39f * u, 78.5f * u)
                lineTo(48f * u, 88.0f * u)
                lineTo(57f * u, 78.5f * u)
            }
            drawPath(
                path = downArrow,
                color = primaryTint,
                style = cardStroke
            )
        }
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

// Механика 1 (слева от Play): Перемешивание (Shuffle) — две перекрещивающиеся изогнутые стрелки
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

// Механика 2 (слева у круга Play): Предыдущий трек |◀
@Composable
fun SharySkipPreviousIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.RoomTransportIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f

        drawRoundRect(
            color = tint,
            topLeft = Offset(5.0f * u, 5.6f * u),
            size = Size(2.2f * u, 12.8f * u),
            cornerRadius = CornerRadius(1.1f * u, 1.1f * u)
        )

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

// Механика 3 (справа у круга Play): Следующий трек ▶|
@Composable
fun SharySkipNextIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(SharyDimens.RoomTransportIconSize)
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 24f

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

        drawRoundRect(
            color = tint,
            topLeft = Offset(16.8f * u, 5.6f * u),
            size = Size(2.2f * u, 12.8f * u),
            cornerRadius = CornerRadius(1.1f * u, 1.1f * u)
        )
    }
}

// Механика 4 (справа от Play): Повтор (Repeat) — петля из двух стрелок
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
