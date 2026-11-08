package com.example.sharedmusic.design.screens

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.sharedmusic.design.components.SharyBackgroundArea
import com.example.sharedmusic.design.components.SharyBottomArea
import com.example.sharedmusic.design.components.SharyMiddleArea
import com.example.sharedmusic.design.components.SharyTopArea
import com.example.sharedmusic.design.theme.SharyTheme

// Базовый каркас экрана SHARY из 4 отдельных областей:
// 1) Задний фон (SharyBackgroundArea)
// 2) Верхняя область One UI Blur (SharyTopArea)
// 3) Средняя область One UI Blur (SharyMiddleArea)
// 4) Нижняя док-область One UI Blur с вырезом (SharyBottomArea)
@Composable
fun SharyShellScreen(
    modifier: Modifier = Modifier,
    topContent: @Composable BoxScope.() -> Unit = {},
    middleContent: @Composable BoxScope.() -> Unit = {},
    bottomContent: @Composable BoxScope.() -> Unit = {}
) {
    SharyBackgroundArea(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            SharyTopArea(
                content = topContent
            )

            SharyMiddleArea(
                modifier = Modifier.weight(1f),
                content = middleContent
            )

            SharyBottomArea(
                content = bottomContent
            )
        }
    }
}

// Предпросмотр каркаса 4 областей в тёмной теме (Black #222323 + Cherry #411018 + Milk #FFFDF4)
@Preview(
    name = "SHARY Shell — Dark",
    widthDp = 375,
    heightDp = 812,
    showBackground = true
)
@Composable
private fun SharyShellDarkPreview() {
    SharyTheme(darkTheme = true) {
        SharyShellScreen()
    }
}

// Предпросмотр каркаса 4 областей в светлой теме (Milk #FFFDF4 + Black #222323 + Cherry #411018)
@Preview(
    name = "SHARY Shell — Light",
    widthDp = 375,
    heightDp = 812,
    showBackground = true
)
@Composable
private fun SharyShellLightPreview() {
    SharyTheme(darkTheme = false) {
        SharyShellScreen()
    }
}
