package com.example.sharedmusic.design.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.sharedmusic.design.components.SharyBackgroundArea
import com.example.sharedmusic.design.components.SharyBottomArea
import com.example.sharedmusic.design.components.SharyMiddleArea
import com.example.sharedmusic.design.components.SharyRoomTransportRow
import com.example.sharedmusic.design.components.SharyTopArea
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyTheme

// Сборка главного каркаса SHARY:
// - Задний план с зацикленной векторной анимацией волн позади 1-й (верхней) и 2-й (средней) областей;
// - На вкладке 2 (Комната): в круге значок Play/Pause, а между средней и нижней серыми областями — 4 значка механики музыки;
// - На остальных вкладках: в круге "+", а средняя серая область опущена слегка за верхнюю кромку круга.
@Composable
fun SharyShellScreen(
    selectedTab: SharyTab,
    onTabSelect: (SharyTab) -> Unit,
    onAddSongsClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    isShuffleEnabled: Boolean = false,
    isRepeatEnabled: Boolean = false,
    externalReactionTrigger: Int = 0,
    onPlayPauseClick: () -> Unit = {},
    onPreviousClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    onRepeatClick: () -> Unit = {},
    onSeekToMs: (Long) -> Unit = {},
    onToggleFavoriteSong: (String) -> Unit = {},
    topContent: @Composable BoxScope.() -> Unit = {},
    middleContent: @Composable BoxScope.(triggerVibeReaction: () -> Unit) -> Unit = {}
) {
    val isRoomTab = selectedTab == SharyTab.ROOM

    // Счётчик импульсов для вспышки и лёгкого увеличения векторных волн при действиях пользователя
    var internalReactionCount by remember { mutableIntStateOf(0) }
    var isFirstPlayEmission by remember { mutableStateOf(true) }

    // Если состояние воспроизведения изменилось (в том числе по синхронизации в комнате), даём импульс волнам
    LaunchedEffect(isPlaying) {
        if (isFirstPlayEmission) {
            isFirstPlayEmission = false
        } else {
            internalReactionCount++
        }
    }

    val combinedReactionTrigger = internalReactionCount + externalReactionTrigger
    val triggerVibeReaction: () -> Unit = { internalReactionCount += 1 }

    // Плавное изменение нижней границы средней серой области:
    // в Комнате она поднимается над 4 значками музыки, а на остальных окнах опускается слегка за круг "+"
    val middleBottomInset by animateDpAsState(
        targetValue = if (isRoomTab) {
            SharyDimens.MiddleBottomInsetRoom
        } else {
            SharyDimens.MiddleBottomInsetDefault
        },
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "middleAreaBottomInset"
    )

    val middleTopInset =
        SharyDimens.ScreenOuterMargin + SharyDimens.TopAreaHeight + SharyDimens.TopToMiddleGap

    SharyBackgroundArea(
        modifier = modifier,
        isPlaying = isPlaying,
        reactionTrigger = combinedReactionTrigger
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            // 1-я серая область: Верхняя полупрозрачная панель
            SharyTopArea(
                modifier = Modifier.align(Alignment.TopCenter),
                content = topContent
            )

            // 2-я серая область: Средняя полупрозрачная панель с острым правым верхним углом.
            // Рисуется слоем ниже нижней панели, чтобы на обычных окнах её нижний край аккуратно заходил за круг "+"
            SharyMiddleArea(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = middleTopInset,
                        bottom = middleBottomInset
                    ),
                content = { middleContent(triggerVibeReaction) }
            )

            // Полоса из 4 значков перелистывания и механики музыки между средней и нижней областями (в Комнате)
            AnimatedVisibility(
                visible = isRoomTab,
                enter = fadeIn(animationSpec = tween(durationMillis = 200)),
                exit = fadeOut(animationSpec = tween(durationMillis = 150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        bottom = SharyDimens.ScreenOuterMargin + SharyDimens.BottomAreaBarHeight
                    )
            ) {
                SharyRoomTransportRow(
                    isShuffleEnabled = isShuffleEnabled,
                    isRepeatEnabled = isRepeatEnabled,
                    onShuffleClick = onShuffleClick,
                    onPreviousClick = {
                        internalReactionCount++
                        onPreviousClick()
                    },
                    onNextClick = {
                        internalReactionCount++
                        onNextClick()
                    },
                    onRepeatClick = onRepeatClick
                )
            }

            // 3-я серая область: Нижняя полупрозрачная панель с кругом 94.dp ("+" или Play/Pause)
            SharyBottomArea(
                selectedTab = selectedTab,
                onTabSelect = onTabSelect,
                onAddSongsClick = onAddSongsClick,
                onPlayPauseClick = {
                    internalReactionCount++
                    onPlayPauseClick()
                },
                isPlaying = isPlaying,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// Превью 1: Вкладка «Библиотека» — круг 1.8x со знаком "+", средняя область опущена слегка за круг (как на 2-м фото)
@Preview(
    name = "SHARY Library (Middle Behind + Circle)",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellLibraryPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }
    var playing by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {},
            isPlaying = playing,
            isShuffleEnabled = shuffle,
            isRepeatEnabled = repeat,
            onPlayPauseClick = { playing = !playing },
            onShuffleClick = { shuffle = !shuffle },
            onRepeatClick = { repeat = !repeat }
        )
    }
}

// Превью 2: Вкладка 2 «Комната» — значок Play и 4 значка перелистывания/механики между средней и нижней областями (как на 1-м фото)
@Preview(
    name = "SHARY Room (Play + 4 Transport Icons)",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellRoomPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.ROOM) }
    var playing by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {},
            isPlaying = playing,
            isShuffleEnabled = shuffle,
            isRepeatEnabled = repeat,
            onPlayPauseClick = { playing = !playing },
            onShuffleClick = { shuffle = !shuffle },
            onRepeatClick = { repeat = !repeat }
        )
    }
}

// Превью 3: Светлая тема (вкладка «Комната» в режиме активного воспроизведения)
@Preview(
    name = "SHARY Room Light Playing",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellLightRoomPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.ROOM) }
    var playing by remember { mutableStateOf(true) }

    SharyTheme(darkTheme = false) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {},
            isPlaying = playing,
            onPlayPauseClick = { playing = !playing }
        )
    }
}
