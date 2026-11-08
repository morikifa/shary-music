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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 2 (из 4): Верхняя полупрозрачная серая панель:
// слева — фирменный логотип SHARY, справа — такого же размера значок поиска (лупа)
@Composable
fun SharyTopArea(
    modifier: Modifier = Modifier,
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
    val topShape = RoundedCornerShape(SharyDimens.PanelOuterRadius)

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
            // Слева: фирменный логотип SHARY в цветах приложения
            TopBarActionButton(
                label = stringResource(R.string.action_app_logo),
                onClick = onLogoClick
            ) {
                SharyLogoMark(
                    primaryColor = surfaces.logoPrimaryBar,
                    secondaryColor = surfaces.logoSecondaryBar,
                    modifier = Modifier.size(SharyDimens.TopBarIconSize)
                )
            }

            // Центральный слот для будущих элементов (поиск / код комнаты)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
                content = centerContent
            )

            // Справа: такой же по размеру значок поиска (лупа)
            TopBarActionButton(
                label = stringResource(R.string.action_search),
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
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val circleColor by animateColorAsState(
        targetValue = if (isPressed) {
            surfaces.navSelectionCirclePressed
        } else {
            Color.Transparent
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
        iconContent()
    }
}
