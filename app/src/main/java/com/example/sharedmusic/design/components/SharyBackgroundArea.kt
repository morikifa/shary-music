package com.example.sharedmusic.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 1 (из 4): Задний фон экрана с мягким атмосферным свечением Cherry для работы эффекта One UI Blur
@Composable
fun SharyBackgroundArea(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val glass = SharyThemeTokens.glass

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.backgroundBase)
    ) {
        // Мягкие размытые световые пятна на заднем плане, просвечивающие сквозь матовые области
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(
                    radius = SharyDimens.AmbientGlowBlurRadius,
                    edgeTreatment = BlurredEdgeTreatment.Unbounded
                )
        ) {
            val maxDim = size.maxDimension.coerceAtLeast(1f)

            // Верхнее правое свечение Cherry (даёт тёплый отсвет под верхней и средней областями)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.ambientPrimaryGlow, Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.18f),
                    radius = maxDim * 0.46f
                ),
                radius = maxDim * 0.46f,
                center = Offset(size.width * 0.82f, size.height * 0.18f)
            )

            // Нижнее левое свечение Cherry (даёт глубину под средней и нижней областями)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.ambientSecondaryGlow, Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.84f),
                    radius = maxDim * 0.42f
                ),
                radius = maxDim * 0.42f,
                center = Offset(size.width * 0.18f, size.height * 0.84f)
            )
        }

        content()
    }
}
