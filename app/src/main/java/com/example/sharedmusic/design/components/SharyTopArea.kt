package com.example.sharedmusic.design.components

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
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyFontFamily
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 2 (из 4): Верхняя комикс-панель: плотная бумага, жирный контур и жёсткая тень.
// В обычном режиме: логотип SHARY слева и поиск справа.
// В активной Комнате: значок выхода [→ слева, справа #КОД и «поделиться».
@Composable
fun SharyTopArea(
    modifier: Modifier = Modifier,
    isSearchActive: Boolean = false,
    activeRoomCode: String? = null,
    onLogoClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    showInfoButton: Boolean = false,
    onInfoClick: () -> Unit = {},
    onExitRoomClick: () -> Unit = {},
    onCopyRoomCodeClick: () -> Unit = {},
    onShareRoomCodeClick: () -> Unit = {},
    outerMargin: PaddingValues = PaddingValues(
        start = SharyDimens.ScreenOuterMargin,
        top = SharyDimens.ScreenOuterMargin,
        end = SharyDimens.ScreenOuterMargin,
        bottom = 0.dp
    ),
    centerContent: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces
    val panelShape = RoundedCornerShape(SharyComic.RadiusLarge)

    OneUiGlassBox(
        shape = panelShape,
        fillColor = surfaces.barFill,
        borderColor = surfaces.barBorder,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        modifier = modifier
            .padding(outerMargin)
            .fillMaxWidth()
            .height(SharyDimens.TopAreaHeight)
    ) {
        if (activeRoomCode != null) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopBarActionButton(
                    label = stringResource(R.string.action_leave_room),
                    isSelected = false,
                    onClick = onExitRoomClick
                ) {
                    SharyExitRoomIcon(
                        tint = surfaces.navIconSelected,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                    content = centerContent
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Код комнаты — «комикс-плашка»: нажатие копирует код в буфер обмена
                    Text(
                        text = "#$activeRoomCode",
                        color = surfaces.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = SharyFontFamily,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(SharyComic.RadiusSmall))
                            .background(surfaces.songRowFill)
                            .border(SharyComic.ContourThin, surfaces.songRowBorder, RoundedCornerShape(SharyComic.RadiusSmall))
                            .clickable(onClick = onCopyRoomCodeClick)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    TopBarCompactIconButton(
                        label = stringResource(R.string.action_share_room_code),
                        onClick = onShareRoomCodeClick
                    ) {
                        SharyShareNodesIcon(
                            tint = surfaces.navIconSelected,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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

                TopBarActionButton(
                    label = if (showInfoButton) "О приложении" else stringResource(R.string.action_search),
                    isSelected = if (showInfoButton) false else isSearchActive,
                    onClick = if (showInfoButton) onInfoClick else onSearchClick
                ) {
                    if (showInfoButton) {
                        SharyInfoCircleIcon(
                            tint = surfaces.navIconSelected,
                            modifier = Modifier.size(SharyDimens.TopBarIconSize)
                        )
                    } else {
                        SharySearchIcon(
                            tint = surfaces.navIconSelected,
                            modifier = Modifier.size(SharyDimens.TopBarIconSize)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarCompactIconButton(
    label: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = false,
        isPressed = isPressed
    )
    val circleColorState = animateColorAsState(
        targetValue = if (isPressed) surfaces.navSelectionCirclePressed else surfaces.songRowFill,
        animationSpec = tween(durationMillis = 100),
        label = "topBarCompactPress"
    )

    Box(
        modifier = Modifier
            .size(38.dp)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .clip(RoundedCornerShape(SharyComic.RadiusSmall))
            .background(circleColorState.value)
            .border(SharyComic.ContourThin, surfaces.songRowBorder, RoundedCornerShape(SharyComic.RadiusSmall))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            },
            contentAlignment = Alignment.Center
        ) {
            iconContent()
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
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = isSelected,
        isPressed = isPressed
    )

    val circleColorState = animateColorAsState(
        targetValue = when {
            isSelected -> surfaces.navSelectionCircleSelected
            isPressed -> surfaces.navSelectionCirclePressed
            else -> surfaces.songRowFill
        },
        animationSpec = tween(durationMillis = 120),
        label = "topBarPressCircle"
    )
    val contourColor = if (isSelected) surfaces.songRowBorder else surfaces.songRowBorder.copy(alpha = 0.55f)
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) SharyComic.ContourBold else SharyComic.ContourThin,
        animationSpec = tween(140),
        label = "topBarBorder"
    )

    Box(
        modifier = Modifier
            .size(SharyDimens.TopBarTouchTargetSize)
            .semantics {
                contentDescription = label
                role = Role.Button
                selected = isSelected
            }
            .clip(RoundedCornerShape(SharyComic.RadiusSmall))
            .background(circleColorState.value)
            .border(borderWidth, contourColor, RoundedCornerShape(SharyComic.RadiusSmall))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            },
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
    }
}
