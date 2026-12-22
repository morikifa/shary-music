package com.example.sharedmusic.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyFontFamily
import com.example.sharedmusic.design.theme.SharyText
import com.example.sharedmusic.design.theme.SharyThemeTokens

// ============================================================================
// КОМИКС-КОМПОНЕНТЫ SHARY: общий визуальный язык для всех экранов.
// Бумага + жирный чёрный контур (2–3 dp) + жёсткая тень без размытия.
// ============================================================================

// Жёсткая «падающая» комикс-тень: контур формы дублируется со смещением вниз-вправо.
// Использует outline самой формы, поэтому одинаково работает для скруглений, кругов и вырезов.
@Composable
fun Modifier.comicShadow(
    shape: Shape,
    offset: Dp = SharyComic.ShadowOffset,
    color: Color = SharyThemeTokens.surfaces.comicShadow
): Modifier {
    val surfaces = SharyThemeTokens.surfaces
    return this.drawWithCache {
        val shift = offset.toPx()
        val outlined = !surfaces.isLight || color == Color.White
        val rim = Stroke(width = 3.dp.toPx())
        val outline = shape.createOutline(size, layoutDirection, this)
        val outlinePath = Path().apply {
            when (outline) {
                is Outline.Rectangle -> addRect(outline.rect)
                is Outline.Rounded -> addRoundRect(outline.roundRect)
                is Outline.Generic -> addPath(outline.path)
            }
        }
        onDrawBehind {
            // Cut out the foreground so translucent fills reveal the moving background.
            clipPath(outlinePath, clipOp = ClipOp.Difference) {
                translate(left = shift, top = shift) {
                    if (outlined) drawPath(outlinePath, Color.Black, style = rim)
                    drawPath(outlinePath, color)
                }
                if (outlined) drawPath(outlinePath, Color.Black, style = rim)
            }
        }
    }
}

// Рисует жёсткую тень и контур для канвасного прямоугольника (без зависимости от Shape)
fun DrawScope.drawComicPlate(
    topLeft: Offset,
    size: Size,
    radius: Float,
    fill: Color,
    contour: Color,
    contourWidth: Float,
    shadow: Color,
    shadowOffset: Float
) {
    // 1. Жёсткая тень
    drawRoundRect(
        color = shadow,
        topLeft = Offset(topLeft.x + shadowOffset, topLeft.y + shadowOffset),
        size = size,
        cornerRadius = CornerRadius(radius, radius)
    )
    // 2. Заливка
    drawRoundRect(
        color = fill,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(radius, radius)
    )
    // 3. Контур
    drawRoundRect(
        color = contour,
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = contourWidth)
    )
}

// Универсальная комикс-карточка: заливка + жирный контур + жёсткая тень
@Composable
fun SharyComicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(SharyComic.RadiusLarge),
    fill: Color = SharyThemeTokens.surfaces.songRowFill,
    contour: Color = SharyThemeTokens.surfaces.songRowBorder,
    contourWidth: Dp = SharyComic.ContourBold,
    shadowOffset: Dp = SharyComic.ShadowOffset,
    contentPadding: PaddingValues = PaddingValues(SharyComic.Space12),
    content: @Composable BoxScope.() -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    Box(
        modifier = modifier
            .comicShadow(shape = shape, offset = shadowOffset, color = surfaces.comicShadow)
            .clip(shape)
            .background(fill.copy(alpha = 0.88f))
            .inkBorder(contourWidth, contour, shape)
            .padding(contentPadding),
        content = content
    )
}

// Комикс-кнопка с эффектом «вжатия» в собственную тень
@Composable
fun SharyComicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    shape: Shape = RoundedCornerShape(SharyComic.RadiusMedium),
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()

    val fill = when {
        !enabled -> surfaces.songRowFill.copy(alpha = 0.55f)
        filled -> surfaces.playerAccent
        else -> surfaces.songRowFill
    }
    val contentColor = when {
        !enabled -> surfaces.textSecondary.copy(alpha = 0.6f)
        filled -> surfaces.onAccent
        else -> surfaces.textPrimary
    }
    val contour = if (enabled) surfaces.songRowBorder else surfaces.textSecondary.copy(alpha = 0.45f)
    val shadowOffset by animateDpAsState(
        targetValue = if (isPressed) 1.dp else SharyComic.ShadowOffset,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 1400f),
        label = "comicButtonShadow"
    )
    val pressShift by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 1400f),
        label = "comicButtonShift"
    )

    Box(
        modifier = modifier
            .height(height)
            .comicShadow(shape = shape, offset = shadowOffset, color = surfaces.comicShadow)
            .graphicsLayer {
                translationX = pressShift.toPx()
                translationY = pressShift.toPx()
            }
            .clip(shape)
            .background(fill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourBold, contour, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = SharyComic.Space16),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(SharyComic.Space8))
            }
            Text(modifier = Modifier.songMarquee(),
                text = text,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = SharyFontFamily,
                maxLines = 1
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(SharyComic.Space8))
                trailingIcon()
            }
        }
    }
}

// Комикс-чип (сортировка, фильтры, пресеты)
@Composable
fun SharyComicChip(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    height: Dp = 36.dp,
    shape: Shape = RoundedCornerShape(SharyComic.RadiusSmall),
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val fill by animateColorAsState(
        targetValue = if (selected) surfaces.playerAccent else surfaces.songRowFill,
        animationSpec = tween(120),
        label = "comicChipFill"
    )
    val shadow by animateDpAsState(
        targetValue = if (isPressed) 1.dp else SharyComic.ShadowOffsetSmall,
        animationSpec = tween(90),
        label = "comicChipShadow"
    )
    val shift by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = tween(90),
        label = "comicChipShift"
    )

    Box(
        modifier = modifier
            .height(height)
            .comicShadow(shape = shape, offset = shadow, color = surfaces.comicShadow)
            .graphicsLayer {
                translationX = shift.toPx()
                translationY = shift.toPx()
            }
            .clip(shape)
            .background(fill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourThin, surfaces.songRowBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = SharyComic.Space12),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// Комикс-кружок для иконки (кнопки в панелях, плеере, комнате)
@Composable
fun SharyComicIconCircle(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    selected: Boolean = false,
    filled: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val fill by animateColorAsState(
        targetValue = when {
            !enabled -> surfaces.songRowFill.copy(alpha = 0.55f)
            filled || selected -> surfaces.playerAccent
            else -> surfaces.songRowFill
        },
        animationSpec = tween(130),
        label = "comicCircleFill"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 1300f),
        label = "comicCircleScale"
    )
    val shadow by animateDpAsState(
        targetValue = if (isPressed) 1.dp else SharyComic.ShadowOffsetSmall,
        animationSpec = tween(90),
        label = "comicCircleShadow"
    )
    val shift by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = tween(90),
        label = "comicCircleShift"
    )
    val contour = if (enabled) surfaces.songRowBorder else surfaces.textSecondary.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .size(size)
            .comicShadow(shape = CircleShape, offset = shadow, color = surfaces.comicShadow)
            .graphicsLayer {
                translationX = shift.toPx()
                translationY = shift.toPx()
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(fill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourBold, contour, CircleShape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

// Комикс-переключатель (тумблер): толстый контур + шарик с тенью
@Composable
fun SharyComicSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val trackFill by animateColorAsState(
        targetValue = if (checked) surfaces.playerAccent else surfaces.fieldFill,
        animationSpec = tween(140),
        label = "comicSwitchTrack"
    )
    val thumbColor = if (checked) surfaces.onAccent else surfaces.textPrimary
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 1200f),
        label = "comicSwitchThumb"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .width(50.dp)
            .height(30.dp)
            .comicShadow(shape = shape, offset = SharyComic.ShadowOffsetSmall, color = surfaces.comicShadow)
            .clip(shape)
            .background(trackFill)
            .inkBorder(SharyComic.ContourBold, surfaces.songRowBorder, shape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor)
                .inkBorder(SharyComic.ContourThin, surfaces.songRowBorder, CircleShape)
        )
    }
}

// Комикс-тост (всплывающее уведомление внизу/сверху экрана)
@Composable
fun SharyComicToast(
    text: String,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(SharyComic.RadiusMedium)
    Box(
        modifier = modifier
            .comicShadow(shape = shape, offset = SharyComic.ShadowOffsetSmall, color = surfaces.comicShadow)
            .clip(shape)
            .background(surfaces.dialogFill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourBold, surfaces.dialogBorder, shape)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = surfaces.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = SharyFontFamily,
            textAlign = TextAlign.Center
        )
    }
}

// Комикс-заголовок секции: жирный текст + короткое подчёркивание-штрих
@Composable
fun SharyComicSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    accentUnderline: Boolean = true
) {
    val surfaces = SharyThemeTokens.surfaces
    Column(modifier = modifier) {
        Text(
            text = text,
            style = SharyText.Title,
            color = surfaces.textPrimary
        )
        if (accentUnderline) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaces.textPrimary)
            )
        }
    }
}

// Комикс-подложка диалога: бумажная карточка с толстым контуром и жёсткой тенью
@Composable
fun SharyComicDialogCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(SharyComic.RadiusLarge)
    Box(
        modifier = modifier
            .comicShadow(shape = shape, offset = SharyComic.ShadowOffsetLarge, color = surfaces.comicShadow)
            .clip(shape)
            .background(surfaces.dialogFill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourHero, surfaces.dialogBorder, shape)
            .padding(contentPadding),
        content = content
    )
}

// Декоративные «лучи-вспышки» комикса (для пустых состояний и загрузки)
fun DrawScope.drawComicBurst(
    center: Offset,
    radius: Float,
    rays: Int,
    color: Color,
    strokeWidth: Float
) {
    if (radius <= 1f || rays < 3) return
    val step = (Math.PI * 2 / rays).toFloat()
    val inner = radius * 0.62f
    for (i in 0 until rays) {
        val a = step * i
        val cos = kotlin.math.cos(a)
        val sin = kotlin.math.sin(a)
        drawLine(
            color = color,
            start = Offset(center.x + cos * inner, center.y + sin * inner),
            end = Offset(center.x + cos * radius, center.y + sin * radius),
            strokeWidth = strokeWidth,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

// Лёгкий полутоновый узор бумаги (точки), рисуется в фазе draw без рекомпозиций
fun DrawScope.drawHalftoneDots(
    color: Color,
    stepPx: Float,
    dotRadius: Float,
    offset: Float = 0f
) {
    if (stepPx <= 2f) return
    val w = size.width
    val h = size.height
    var y = -stepPx + (offset % stepPx)
    var row = 0
    while (y < h + stepPx) {
        var x = -stepPx + if (row % 2 == 0) 0f else stepPx / 2f
        while (x < w + stepPx) {
            drawCircle(color = color, radius = dotRadius, center = Offset(x, y))
            x += stepPx
        }
        y += stepPx
        row += 1
    }
}

// Декоративная комикс-звезда/искра (для акцентов)
@Composable
fun SharyComicSparkle(
    modifier: Modifier = Modifier,
    tint: Color = SharyThemeTokens.surfaces.textPrimary
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.26f, cy - r * 0.26f)
            lineTo(cx + r, cy)
            lineTo(cx + r * 0.26f, cy + r * 0.26f)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.26f, cy + r * 0.26f)
            lineTo(cx - r, cy)
            lineTo(cx - r * 0.26f, cy - r * 0.26f)
            close()
        }
        drawPath(path = p, color = tint)
    }
}

// Полутоновый фон бумаги (для экранов-заглушек и пустых состояний)
@Composable
fun SharyComicPaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaces.backgroundBase)
            .drawWithCache {
                val dotColor = surfaces.textPrimary.copy(alpha = 0.06f)
                val step = 18.dp.toPx()
                val dot = 1.4.dp.toPx()
                onDrawBehind {
                    drawHalftoneDots(color = dotColor, stepPx = step, dotRadius = dot)
                }
            },
        content = content
    )
}

// For controls without an offset shadow, keep the outside black keyline inside
// the measured bounds. Drawing the black ring last also works on clipped chips.
internal fun Modifier.inkBorder(width: Dp, color: Color, shape: Shape): Modifier {
    if (color.red < .85f || color.green < .85f || color.blue < .85f) {
        return border(width, color, shape)
    }
    val rim = 1.dp
    return border(rim, Color.Black.copy(alpha = color.alpha), shape)
        .border(width + rim, color, shape)
}
