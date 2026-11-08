package com.example.sharedmusic.design.screens

import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.components.SharyBackgroundArea
import com.example.sharedmusic.design.components.SharyBottomArea
import com.example.sharedmusic.design.components.SharyLibraryContent
import com.example.sharedmusic.design.components.SharyMiddleArea
import com.example.sharedmusic.design.components.SharyRoomTransportRow
import com.example.sharedmusic.design.components.SharyTopArea
import com.example.sharedmusic.design.components.SharyVinylPlayerContent
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.logic.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Сборка главного каркаса SHARY:
// - В 1-м окне (Библиотека): список треков с поиском и «кирпичиками» недавних слов (до 12 шт.),
//   а при нажатии на трек область списка заменяется на виниловый плеер с правым верхним уголком и слайдером мини-пластинок.
@Composable
fun SharyShellScreen(
    selectedTab: SharyTab,
    onTabSelect: (SharyTab) -> Unit,
    onAddSongsClick: () -> Unit,
    modifier: Modifier = Modifier,
    songs: List<Song> = emptyList(),
    currentSongId: String? = null,
    playerSelectedSongId: String? = null,
    isLibraryPlayerOpen: Boolean = false,
    favoriteSongIds: Set<String> = emptySet(),
    isSearchActive: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    recentSearches: List<String> = emptyList(),
    onSelectRecentSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onCommitSearchEntry: (String) -> Unit = {},
    onCloseSearch: () -> Unit = {},
    onCollapseLibraryPlayer: () -> Unit = {},
    onSelectPlayerSongOnly: (Song) -> Unit = {},
    onPlaySpecificSong: (Song) -> Unit = {},
    onPlayPauseSelectedSong: (Song) -> Unit = {},
    onSeekSelectedSong: (Song, Long) -> Unit = { _, _ -> },
    positionMsFlow: StateFlow<Long> = remember { MutableStateFlow(0L) },
    durationMsFlow: StateFlow<Long> = remember { MutableStateFlow(0L) },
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
    val showVinylPlayerInLibrary =
        selectedTab == SharyTab.LIBRARY && isLibraryPlayerOpen && songs.isNotEmpty()

    // Системная кнопка «Назад» сначала сворачивает виниловый плеер к списку, а затем закрывает поиск
    BackHandler(
        enabled = selectedTab == SharyTab.LIBRARY && (showVinylPlayerInLibrary || isSearchActive)
    ) {
        if (showVinylPlayerInLibrary) {
            onCollapseLibraryPlayer()
        } else {
            onCloseSearch()
        }
    }

    var internalReactionCount by remember { mutableIntStateOf(0) }
    var lastSeekReactionUptime by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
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

    val middleBottomInsetState = animateDpAsState(
        targetValue = if (isRoomTab) {
            SharyDimens.MiddleBottomInsetRoom
        } else {
            SharyDimens.MiddleBottomInsetDefault
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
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
            // 1-я серая область: Верхняя панель
            SharyTopArea(
                modifier = Modifier.align(Alignment.TopCenter),
                isSearchActive = selectedTab == SharyTab.LIBRARY && !showVinylPlayerInLibrary && isSearchActive,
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

            // 2-я серая область: Средняя панель (contentPadding = 0.dp, чтобы уголок плеера прилегал вплотную к острому углу)
            SharyMiddleArea(
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .layout { measurable, constraints ->
                        val topPx = middleTopInset.roundToPx()
                        val bottomPx = middleBottomInsetState.value.roundToPx()
                        val targetHeight = (constraints.maxHeight - topPx - bottomPx).coerceAtLeast(0)
                        val placeable = measurable.measure(
                            constraints.copy(
                                minHeight = targetHeight,
                                maxHeight = targetHeight
                            )
                        )
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            placeable.placeRelative(0, topPx)
                        }
                    },
                content = {
                    if (selectedTab == SharyTab.LIBRARY) {
                        Crossfade(
                            targetState = showVinylPlayerInLibrary,
                            animationSpec = tween(durationMillis = 180),
                            label = "libraryListToVinylPlayer"
                        ) { playerMode ->
                            if (playerMode) {
                                SharyVinylPlayerContent(
                                    songs = songs,
                                    selectedSongId = playerSelectedSongId,
                                    currentSongId = currentSongId,
                                    favoriteSongIds = favoriteSongIds,
                                    isPlaying = isPlaying,
                                    isShuffleEnabled = isShuffleEnabled,
                                    isRepeatEnabled = isRepeatEnabled,
                                    positionMsFlow = positionMsFlow,
                                    durationMsFlow = durationMsFlow,
                                    onCollapseToList = {
                                        internalReactionCount += 1
                                        onCollapseLibraryPlayer()
                                    },
                                    onSelectSongOnly = onSelectPlayerSongOnly,
                                    onPlaySpecificSong = { song ->
                                        internalReactionCount += 1
                                        onPlaySpecificSong(song)
                                    },
                                    onPlayPauseSelected = { song ->
                                        internalReactionCount += 1
                                        onPlayPauseSelectedSong(song)
                                    },
                                    onPreviousClick = {
                                        internalReactionCount += 1
                                        onPreviousClick()
                                    },
                                    onNextClick = {
                                        internalReactionCount += 1
                                        onNextClick()
                                    },
                                    onShuffleClick = onShuffleClick,
                                    onRepeatClick = onRepeatClick,
                                    onSeekSelectedSong = { song, targetMs ->
                                        val now = SystemClock.uptimeMillis()
                                        if (now - lastSeekReactionUptime > 360L) {
                                            lastSeekReactionUptime = now
                                            internalReactionCount += 1
                                        }
                                        onSeekSelectedSong(song, targetMs)
                                    },
                                    onToggleFavorite = { song ->
                                        internalReactionCount += 1
                                        onToggleFavoriteSong(song.id)
                                    }
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(SharyDimens.PanelInnerPadding)
                                ) {
                                    SharyLibraryContent(
                                        songs = songs,
                                        currentSongId = currentSongId,
                                        favoriteSongIds = favoriteSongIds,
                                        isSearchActive = isSearchActive,
                                        searchQuery = searchQuery,
                                        onSearchQueryChange = onSearchQueryChange,
                                        recentSearches = recentSearches,
                                        onSelectRecentSearch = onSelectRecentSearch,
                                        onRemoveRecentSearch = onRemoveRecentSearch,
                                        onClearRecentSearches = onClearRecentSearches,
                                        onCommitSearchEntry = onCommitSearchEntry,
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
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(SharyDimens.PanelInnerPadding)
                        ) {
                            middleContent(triggerVibeReaction)
                        }
                    }
                }
            )

            // Полоса из 4 значков перелистывания и механики музыки во вкладке «Комната»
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

            // 3-я серая область: Нижняя панель с кругом 70.dp ("+" или Play/Pause)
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

// Превью 1: Виниловый плеер в 1-м окне с уголком, вращающейся пластинкой, таймлайном и слайдером мини-пластинок
@Preview(
    name = "SHARY Vinyl Player View",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellVinylPlayerPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }
    var playerOpen by remember { mutableStateOf(true) }
    val sampleSongs = remember {
        listOf(
            Song("1", "Midnight Echoes", Uri.EMPTY, 178_000L),
            Song("2", "NinjaristicNinja_CHU_CHU_LOVELY", Uri.EMPTY, 55_000L),
            Song("3", "Velvet Horizon", Uri.EMPTY, 242_000L)
        )
    }
    var favIds by remember { mutableStateOf(setOf<String>()) }
    var activeSongId by remember { mutableStateOf<String?>("2") }
    var selectedId by remember { mutableStateOf<String?>("2") }
    var playing by remember { mutableStateOf(false) }
    val posFlow = remember { MutableStateFlow(18_000L) }
    val durFlow = remember { MutableStateFlow(55_000L) }

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { tab ->
                if (tab == SharyTab.LIBRARY && playerOpen) {
                    playerOpen = false
                } else {
                    currentTab = tab
                }
            },
            onAddSongsClick = {},
            songs = sampleSongs,
            currentSongId = activeSongId,
            playerSelectedSongId = selectedId,
            isLibraryPlayerOpen = playerOpen,
            favoriteSongIds = favIds,
            positionMsFlow = posFlow,
            durationMsFlow = durFlow,
            isPlaying = playing,
            onCollapseLibraryPlayer = { playerOpen = false },
            onSelectPlayerSongOnly = { s -> selectedId = s.id },
            onPlaySpecificSong = { s ->
                selectedId = s.id
                activeSongId = s.id
                playing = true
            },
            onPlayPauseSelectedSong = { s ->
                if (activeSongId == s.id) {
                    playing = !playing
                } else {
                    activeSongId = s.id
                    selectedId = s.id
                    playing = true
                }
            },
            onSongClick = { clicked ->
                selectedId = clicked.id
                activeSongId = clicked.id
                playing = false
                playerOpen = true
            },
            onToggleFavoriteSong = { id ->
                favIds = if (id in favIds) favIds - id else favIds + id
            },
            onPlayPauseClick = { playing = !playing }
        )
    }
}

// Превью 2: Поиск с кирпичиками недавних слов (до 12 шт.) и крестиком очистки строки
@Preview(
    name = "SHARY Library Search Bricks",
    showBackground = true,
    widthDp = 393,
    heightDp = 851
)
@Composable
private fun SharyShellLibrarySearchPreview() {
    var currentTab by remember { mutableStateOf(SharyTab.LIBRARY) }
    var recents by remember {
        mutableStateOf(
            listOf("rock", "CHU CHU", "night", "bass", "velvet", "echoes", "synth", "chill")
        )
    }

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {},
            isSearchActive = true,
            recentSearches = recents,
            onRemoveRecentSearch = { removed -> recents = recents.filterNot { it == removed } },
            onClearRecentSearches = { recents = emptyList() }
        )
    }
}

// Превью 3: 2-е окно «Комната»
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

    SharyTheme(darkTheme = true) {
        SharyShellScreen(
            selectedTab = currentTab,
            onTabSelect = { currentTab = it },
            onAddSongsClick = {},
            isPlaying = playing,
            onPlayPauseClick = { playing = !playing }
        )
    }
}
