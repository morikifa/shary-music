package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyThemeTokens
import androidx.compose.foundation.layout.BoxScope

@Composable
internal fun PlayerCornerButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    icon: @Composable BoxScope.() -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = selected,
        isPressed = isPressed,
        pressedScale = 1.14f
    )
    val corner = RoundedCornerShape(topStart = 9.dp, topEnd = 20.dp, bottomEnd = 9.dp, bottomStart = 42.dp)

    Box(
        modifier = modifier
            .padding(2.dp).size(48.dp)
            .semantics {
                contentDescription = description
                role = Role.Button
            }
            .comicShadow(corner, 2.dp)
            .clip(corner)
            .background(surfaces.songRowFill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourThin, surfaces.songRowBorder, corner)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.TopEnd
    ) {
        Box(
            modifier = Modifier
                .padding(top = 9.dp, end = 9.dp)
                .size(23.dp)
                .graphicsLayer {
                    val s = scaleState.value
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
    }
}
