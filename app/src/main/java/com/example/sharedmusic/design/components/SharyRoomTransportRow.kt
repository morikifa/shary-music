package com.example.sharedmusic.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Полоса из 4 значков перелистывания и механики музыки для вкладки «Комната» (между средней и нижней областями):
// [Перемешивание]  [Предыдущий]    (Центральный круг Play)    [Следующий]  [Повтор]
@Composable
fun SharyRoomTransportRow(
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    onShuffleClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SharyDimens.ScreenOuterMargin)
            .height(SharyDimens.RoomTransportBandHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Левая пара значков: Перемешивание (Shuffle) и Предыдущий трек (|◀)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoomTransportButton(
                label = stringResource(R.string.action_shuffle),
                isToggled = isShuffleEnabled,
                isPrimary = false,
                onClick = onShuffleClick
            ) { tint ->
                SharyShuffleIcon(tint = tint)
            }

            RoomTransportButton(
                label = stringResource(R.string.action_previous),
                isToggled = false,
                isPrimary = true,
                onClick = onPreviousClick
            ) { tint ->
                SharySkipPreviousIcon(tint = tint)
            }
        }

        // Окно под центральный круг воспроизведения (94.dp + аккуратный боковой зазор)
        Spacer(modifier = Modifier.width(SharyDimens.BottomNotchHorizontalSpan))

        // Правая пара значков: Следующий трек (▶|) и Повтор (Repeat)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoomTransportButton(
                label = stringResource(R.string.action_next),
                isToggled = false,
                isPrimary = true,
                onClick = onNextClick
            ) { tint ->
                SharySkipNextIcon(tint = tint)
            }

            RoomTransportButton(
                label = stringResource(R.string.action_repeat),
                isToggled = isRepeatEnabled,
                isPrimary = false,
                onClick = onRepeatClick
            ) { tint ->
                SharyRepeatIcon(tint = tint)
            }
        }
    }
}

// Отдельная кнопка перелистывания / механики с полупрозрачным кругом Cherry при нажатии или активном режиме
@Composable
private fun RoomTransportButton(
    label: String,
    isToggled: Boolean,
    isPrimary: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable (tint: Color) -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val circleColor by animateColorAsState(
        targetValue = when {
            isToggled -> surfaces.navSelectionCircleSelected
            isPressed -> surfaces.navSelectionCirclePressed
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 150),
        label = "roomTransportCircle"
    )

    val iconTint by animateColorAsState(
        targetValue = when {
            isToggled || isPrimary || isPressed -> surfaces.transportPrimaryIcon
            else -> surfaces.transportSecondaryIcon
        },
        animationSpec = tween(durationMillis = 150),
        label = "roomTransportTint"
    )

    Box(
        modifier = Modifier
            .size(SharyDimens.RoomTransportTouchTargetSize)
            .semantics {
                contentDescription = label
                role = Role.Button
                selected = isToggled
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(SharyDimens.RoomTransportSelectionCircleSize)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            iconContent(iconTint)
        }
    }
}
