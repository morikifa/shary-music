package com.example.sharedmusic.design.components

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyDimens
import kotlin.math.asin
import kotlin.math.min
import kotlin.math.sqrt

internal val RoomSliderWidth = 116.dp
internal val RoomActionSize = 42.dp
internal val RoomActionSpacing = 18.dp
internal val RoomActionsBottom = 12.dp
internal val RoomActionsEnd = 16.dp

internal data class RoomVinylGeometry(
    val centerX: Float,
    val centerY: Float,
    val radius: Float,
    val arcGap: Float,
    val halfSweep: Float
)

/** Canvas coordinates in pixels, relative to the area below the track title and time. */
internal fun Density.roomVinylGeometry(width: Float, height: Float, actionCount: Int): RoomVinylGeometry {
    val margin = 4.dp.toPx()
    val thumb = 12.5.dp.toPx() // Pressed thumb including its outline.
    val gap = 14.dp.toPx()
    val cardLeft = width - (RoomSliderWidth + 6.dp + SharyDimens.RoomMiniPlateSize).toPx() / 2f
    val centerFraction = 0.14f
    val widthLimit = (cardLeft - margin - thumb - gap) / (1f + centerFraction)

    // Extend the bottom of the disc alongside the buttons only if the entire
    // chord at the top of that row clears the leftmost action.
    val controlsTop = height - (RoomActionsBottom + RoomActionSize).toPx() - margin
    val controlsLeft = width - margin - (
        RoomActionsEnd + RoomActionSize * actionCount + RoomActionSpacing * (actionCount - 1)
    ).toPx()
    val extra = 16.dp.toPx()
    val limit = min(widthLimit, (controlsTop + extra) / 2f).coerceAtLeast(0f)
    val chordExtent = sqrt(2f * limit * extra)
    val fits = centerFraction * limit + chordExtent < controlsLeft
    val centerY = (if (fits) controlsTop + extra else controlsTop) / 2f
    val radius = min(centerY - margin, widthLimit).coerceAtLeast(1f)

    // Limit both ends of the arc so even the pressed thumb clears the controls.
    val reach = min(centerY, controlsTop - centerY) - thumb - margin
    val angle = asin((reach / (radius + gap)).coerceIn(0f, 1f))
    val halfSweep = Math.toDegrees(angle.toDouble()).toFloat().coerceIn(1f, 66f)
    return RoomVinylGeometry(radius * centerFraction, centerY, radius, gap, halfSweep)
}
