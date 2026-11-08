package com.example.sharedmusic.design.screens

import android.net.Uri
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
import com.example.sharedmusic.design.components.SharyLibraryContent
import com.example.sharedmusic.design.components.SharyMiddleArea
import com.example.sharedmusic.design.components.SharyRoomTransportRow
import com.example.sharedmusic.design.components.SharyTopArea
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.logic.model.Song

// Сборка главного каркаса SHARY:
// - Задний план с зацикленной векторной анимацией волн позади 1-й (верхней) и 2-й (средней) областей;
// - В верхней панели: слева логотип SHARY, справа лупа поиска (нажатие даёт импульс волнам);
// - В 1-м окне (Библиотека): двухвкладочный плейлист всех и понравившихся песен с обложками, МБ, временем, лайком и удалением;
// - Во 2-м окне (Комната): в круге значок Play/Pause, а между средней и нижней серыми областями — 4 значка механики музыки.
@Composable
fun SharyShellScreen(
    selectedTab: SharyTab,
    onTabSelect: (SharyTab) -> Unit,
    onAddSongsClick: () -> Unit,
    modifier: Modifier = Modifier,
    songs: List<Song> = emptyList(),
    currentSongId: String? = null,
    favoriteSongIds: Set<String> = emptySet(),
    isPlaying: Boolean = false,
    isShuffleEnabled: Boolean = false,
    isRepeatEnabled: Boolean = false,
    externalReactionTrigger: Int = 0,
    onTopLogoClick: () -> Unit = {},
    onTopSearchClick: () -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onDeleteSong: (Song) -> Unit = {},
    onPlayPauseClick: () -> Unit = {},
    onPreviousClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    onRepeatClick: () -> Unit = {},
    onSeekToMs: (Long) -> Unit = {},
    onToggleFavoriteSong: (String) -> Unit = {},
    topCenterContent: @Composable BoxScope.() -> Unit = {},
    middleContent: @Composable BoxScope.(triggerVibeReaction: () -> Unit) -> Unit = {}
) {
    val isRoomTab = selectedTab == SharyTab.ROOM

    // Счётчик импульсов для вспышки и лёгкого увеличения векторных волн при действиях пользователя
    var internalReactionCount by remember { mutableIntStateOf(0) }
    var isFirstPlayEmission by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying) {
        if (isFirstPlayEmission) {
            isFirstPlayEmission = false
        } else {
            internalReactionCount += 1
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
            // 1-я серая область: Верхняя панель с логотипом SHARY слева и значком поиска справа
            SharyTopArea(
                modifier = Modifier.align(Alignment.TopCenter),
                onLogoClick = {
                    internalReactionCount += 1
                    onTopLogoClick()
                },
                onSearchClick = {
                    internalReactionCount += 1
                    onTopSearchClick()
                },
                centerContent = topCenterContent
            )

            // 2-я серая область: Средняя полупрозрачная панель с острым правым верхним углом
            SharyMiddleArea(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = middleTopInset,
                        bottom = middleBottomInset
                    ),
                content = {
                    if (selectedTab == SharyTab.LIBRARY) {
                        SharyLibraryContent(
                            songs = songs,
                            currentSongId = currentSongId,
                            favoriteSongIds = favoriteSongIds,
                            onSongClick = { song ->
                                internalReactionCount += 1
                                onSongClick(song)
                            },
                            onToggleFavorite = { song ->
                                internalReactionCount += 1
                                onToggleFavoriteSong(song.id)
                            },
                            onDeleteSong = onDeleteSong
                        )
                    } else {
                        middleContent(triggerVibeReaction)
                    }
                }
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
                        internalReactionCount += 1
                        onPreviousClick()
                    },
                    onNextClick = {
                        internalReactionCount += 1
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
                    internalReactionCount += 1
                    onPlayPauseClick()
                },
                isPlaying = isPlaying,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// Превью 1: 1-е окно «Библиотека» с добавленными песнями, длительностью, МБ, сердечком и корзиной
@Preview(
    name = "SHARY Library With Songs",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellLibraryWithSongsPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }
    var sampleSongs by remember {
        mutableStateOf(
            listOf(
                Song("1", "NinjaristicNinja — CHU CHU LOVELY", Uri.EMPTY, 205_000L),
                Song("2", "Midnight Echoes", Uri.EMPTY, 178_000L),
                Song("3", "Velvet Horizon", Uri.EMPTY, 242_000L)
            )
        )
    }
    var favIds by remember { mutableStateOf(setOf("1")) }
    var activeSongId by remember { mutableStateOf<String?>("1") }
    var playing by remember { mutableStateOf(true) }

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {},
            songs = sampleSongs,
            currentSongId = activeSongId,
            favoriteSongIds = favIds,
            isPlaying = playing,
            onSongClick = { clicked ->
                if (activeSongId == clicked.id) {
                    playing = !playing
                } else {
                    activeSongId = clicked.id
                    playing = true
                }
            },
            onToggleFavoriteSong = { id ->
                favIds = if (id in favIds) favIds - id else favIds + id
            },
            onDeleteSong = { removed ->
                sampleSongs = sampleSongs.filterNot { it.id == removed.id }
            },
            onPlayPauseClick = { playing = !playing }
        )
    }
}

// Превью 2: Пустая «Библиотека» с центральным значком и стрелкой на кнопку "+"
@Preview(
    name = "SHARY Empty Library",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellEmptyLibraryPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {}
        )
    }
}

// Превью 3: 2-е окно «Комната» со значком Play и 4 значками механики музыки
@Preview(
    name = "SHARY Room",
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
