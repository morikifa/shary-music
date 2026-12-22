package com.example.sharedmusic.design.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun Modifier.songMarquee() = basicMarquee(
    iterations = Int.MAX_VALUE,
    initialDelayMillis = 0,
    repeatDelayMillis = 0,
    velocity = 45.dp
)

@Composable
internal fun MarqueeLabel(
    title: String,
    textColor: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.Medium
) {
    Text(
        text = title,
        modifier = modifier.songMarquee(),
        color = textColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = 1,
        softWrap = false
    )
}
