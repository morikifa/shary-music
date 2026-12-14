package com.example.sharedmusic.design.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 4 (из 4): Нижняя комикс-панель навигации.
// На вкладке «Комната» ДО создания/входа в комнату (showCenterButtonAndNotch = false)
// впадина и центральная кнопка полностью убраны.
@Composable
fun SharyBottomArea(
    selectedTab: SharyTab,
    onTabSelect: (SharyTab) -> Unit,
    onAddSongsClick: () -> Unit,
    onPlayPauseClick: () -> Unit = {},
    isPlaying: Boolean = false,
    showCenterButtonAndNotch: Boolean = true,
    modifier: Modifier = Modifier,
    barHeight: Dp = SharyDimens.BottomAreaBarHeight,
    outerCornerRadius: Dp = SharyComic.RadiusLarge,
    addButtonSize: Dp = SharyDimens.AddButtonSize,
    cutoutOuterRadius: Dp = SharyDimens.BottomNotchOuterRadius,
    cutoutShoulderRadius: Dp = SharyDimens.BottomNotchShoulderRadius,
    cutoutCenterOffsetY: Dp = SharyDimens.BottomNotchCenterOffsetY
) {
    val surfaces = SharyThemeTokens.surfaces
    val isRoomTab = selectedTab == SharyTab.ROOM

    val circleProtrusionAboveBar = if (showCenterButtonAndNotch) {
        (addButtonSize / 2) - cutoutCenterOffsetY
    } else {
        0.dp
    }
    val totalWrapperHeight = barHeight + circleProtrusionAboveBar

    val centerInteraction = remember { MutableInteractionSource() }
    val isCenterPressed by centerInteraction.collectIsPressedAsState()
    val centerScaleState = rememberSharyInteractiveScaleState(
        isSelected = isRoomTab && isPlaying,
        isPressed = isCenterPressed,
        selectedScale = 1.05f,
        pressedScale = 1.10f
    )
    val centerContainerColorState = animateColorAsState(
        targetValue = if (isCenterPressed) {
            surfaces.addCircleContainerPressed
        } else {
            surfaces.addCircleContainer
        },
        animationSpec = tween(durationMillis = 110),
        label = "centerActionCircleColor"
    )
    val centerShadowBy = animateDpAsState(
        targetValue = if (isCenterPressed) 1.dp else SharyComic.ShadowOffset,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 1400f),
        label = "centerButtonShadow"
    )
    val centerShift by animateDpAsState(
        targetValue = if (isCenterPressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 1400f),
        label = "centerButtonShift"
    )

    val centerActionLabel = when {
        !isRoomTab -> stringResource(R.string.action_add_songs)
        isPlaying -> stringResource(R.string.action_pause)
        else -> stringResource(R.string.action_play)
    }

    Box(
        modifier = modifier
            .padding(
                start = SharyDimens.ScreenOuterMargin,
                end = SharyDimens.ScreenOuterMargin,
                bottom = SharyDimens.ScreenOuterMargin
            )
            .fillMaxWidth()
            .height(totalWrapperHeight)
    ) {
        OneUiGlassBox(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight),
            shape = RoundedCornerShape(outerCornerRadius),
            fillColor = surfaces.barFill,
            borderColor = surfaces.barBorder,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        ) {
            if (showCenterButtonAndNotch) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(
                            SharyDimens.BottomNavIconSpacing,
                            Alignment.CenterHorizontally
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomTabItem(
                            tab = SharyTab.LIBRARY,
                            isSelected = selectedTab == SharyTab.LIBRARY,
                            onClick = { onTabSelect(SharyTab.LIBRARY) }
                        )
                        BottomTabItem(
                            tab = SharyTab.ROOM,
                            isSelected = selectedTab == SharyTab.ROOM,
                            onClick = { onTabSelect(SharyTab.ROOM) }
                        )
                    }

                    Spacer(modifier = Modifier.width(SharyDimens.BottomNotchHorizontalSpan))

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(
                            SharyDimens.BottomNavIconSpacing,
                            Alignment.CenterHorizontally
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomTabItem(
                            tab = SharyTab.SETTINGS,
                            isSelected = selectedTab == SharyTab.SETTINGS,
                            onClick = { onTabSelect(SharyTab.SETTINGS) }
                        )
                        BottomTabItem(
                            tab = SharyTab.PROFILE,
                            isSelected = selectedTab == SharyTab.PROFILE,
                            onClick = { onTabSelect(SharyTab.PROFILE) }
                        )
                    }
                }
            } else {
                // До создания комнаты: без центральной впадины, 4 иконки аккуратно выстроены в ряд
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomTabItem(
                        tab = SharyTab.LIBRARY,
                        isSelected = selectedTab == SharyTab.LIBRARY,
                        onClick = { onTabSelect(SharyTab.LIBRARY) }
                    )
                    BottomTabItem(
                        tab = SharyTab.ROOM,
                        isSelected = selectedTab == SharyTab.ROOM,
                        onClick = { onTabSelect(SharyTab.ROOM) }
                    )
                    BottomTabItem(
                        tab = SharyTab.SETTINGS,
                        isSelected = selectedTab == SharyTab.SETTINGS,
                        onClick = { onTabSelect(SharyTab.SETTINGS) }
                    )
                    BottomTabItem(
                        tab = SharyTab.PROFILE,
                        isSelected = selectedTab == SharyTab.PROFILE,
                        onClick = { onTabSelect(SharyTab.PROFILE) }
                    )
                }
            }
        }

        // Центральный круг: жирный контур, жёсткая тень и «вжатие» при нажатии
        if (showCenterButtonAndNotch) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(addButtonSize)
                    .comicShadow(shape = CircleShape, offset = centerShadowBy.value, color = surfaces.comicShadow)
                    .graphicsLayer {
                        val s = centerScaleState.value
                        scaleX = s
                        scaleY = s
                        translationX = centerShift.toPx()
                        translationY = centerShift.toPx()
                    }
                    .semantics {
                        contentDescription = centerActionLabel
                        role = Role.Button
                    }
                    .clip(CircleShape)
                    .background(centerContainerColorState.value)
                    .border(SharyComic.ContourHero, surfaces.barBorder, CircleShape)
                    .clickable(
                        interactionSource = centerInteraction,
                        indication = null,
                        onClick = {
                            if (isRoomTab) {
                                onPlayPauseClick()
                            } else {
                                onAddSongsClick()
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = isRoomTab,
                    animationSpec = tween(durationMillis = 150),
                    label = "centerIconMode"
                ) { roomMode ->
                    if (roomMode) {
                        SharyPlayPauseIcon(
                            isPlaying = isPlaying,
                            tint = surfaces.addCircleIcon
                        )
                    } else {
                        SharyPlusIcon(tint = surfaces.addCircleIcon)
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    tab: SharyTab,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val label = stringResource(tab.labelResId)
    val iconScaleState = rememberSharyInteractiveScaleState(
        isSelected = isSelected,
        isPressed = isPressed
    )

    val circleColorState = animateColorAsState(
        targetValue = when {
            isSelected -> surfaces.navSelectionCircleSelected
            isPressed -> surfaces.navSelectionCirclePressed
            else -> surfaces.backgroundBase.copy(alpha = 0f)
        },
        animationSpec = tween(durationMillis = 120),
        label = "tabSelectionCircle"
    )
    val contourColor by animateColorAsState(
        targetValue = if (isSelected) surfaces.songRowBorder else surfaces.songRowBorder.copy(alpha = 0f),
        animationSpec = tween(120),
        label = "tabContour"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isSelected || isPressed) {
            surfaces.navIconSelected
        } else {
            surfaces.navIconInactive
        },
        animationSpec = tween(durationMillis = 120),
        label = "tabIconTint"
    )

    Box(
        modifier = Modifier
            .size(SharyDimens.BottomNavTouchTargetSize)
            .semantics {
                contentDescription = label
                role = Role.Tab
                selected = isSelected
            }
            .clip(CircleShape)
            .background(circleColorState.value)
            .border(SharyComic.ContourThin, contourColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val s = iconScaleState.value
                scaleX = s
                scaleY = s
            },
            contentAlignment = Alignment.Center
        ) {
            SharyBottomTabIcon(
                tab = tab,
                tint = iconTint
            )
        }
    }
}
