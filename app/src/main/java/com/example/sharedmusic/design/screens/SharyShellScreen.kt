package com.example.sharedmusic.design.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.sharedmusic.design.components.SharyBackgroundArea
import com.example.sharedmusic.design.components.SharyBottomArea
import com.example.sharedmusic.design.components.SharyMiddleArea
import com.example.sharedmusic.design.components.SharyTopArea
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyTheme

// Базовый экран-каркас SHARY с переключением 4 вкладок и кнопкой «+» для добавления песен
@Composable
fun SharyShellScreen(
    selectedTab: SharyTab,
    onTabSelect: (SharyTab) -> Unit,
    onAddSongsClick: () -> Unit,
    modifier: Modifier = Modifier,
    topContent: @Composable BoxScope.(SharyTab) -> Unit = {},
    middleContent: @Composable BoxScope.(SharyTab) -> Unit = {}
) {
    SharyBackgroundArea(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            SharyTopArea {
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(durationMillis = 180),
                    label = "topTabCrossfade"
                ) { tab ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        topContent(tab)
                    }
                }
            }

            SharyMiddleArea(
                modifier = Modifier.weight(1f)
            ) {
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(durationMillis = 180),
                    label = "middleTabCrossfade"
                ) { tab ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        middleContent(tab)
                    }
                }
            }

            SharyBottomArea(
                selectedTab = selectedTab,
                onTabSelect = onTabSelect,
                onAddSongsClick = onAddSongsClick
            )
        }
    }
}

// Предпросмотр каркаса и нижней навигации в тёмной теме (можно кликать по вкладкам в Interactive Preview)
@Preview(
    name = "SHARY — Тёмная тема (Библиотека)",
    widthDp = 375,
    heightDp = 812,
    showBackground = true
)
@Composable
private fun SharyShellDarkLibraryPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }
    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {}
        )
    }
}

// Предпросмотр выбранной вкладки «Комната» с полупрозрачным кругом Cherry
@Preview(
    name = "SHARY — Тёмная тема (Комната)",
    widthDp = 375,
    heightDp = 812,
    showBackground = true
)
@Composable
private fun SharyShellDarkRoomPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.ROOM) }
    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {}
        )
    }
}

// Предпросмотр каркаса и нижней навигации в светлой теме
@Preview(
    name = "SHARY — Светлая тема",
    widthDp = 375,
    heightDp = 812,
    showBackground = true
)
@Composable
private fun SharyShellLightPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }
    SharyTheme(darkTheme = false) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {}
        )
    }
}
