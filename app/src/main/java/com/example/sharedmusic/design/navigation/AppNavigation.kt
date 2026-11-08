package com.example.sharedmusic.design.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import kotlin.math.abs

// Корневая точка входа UI: связывает каркас SHARY, плейлист, виниловый плеер, избранное, поиск и автопереход треков
@Composable
fun AppNavigation() {
    val context = LocalContext.current.applicationContext
    val musicViewModel: MusicViewModel = viewModel()

    var selectedTab by rememberSaveable { mutableStateOf(SharyTab.LIBRARY) }
    var isShuffleEnabled by rememberSaveable { mutableStateOf(false) }
    var isRepeatEnabled by rememberSaveable { mutableStateOf(false) }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isLibraryPlayerOpen by rememberSaveable { mutableStateOf(false) }
    var playerSelectedSongId by rememberSaveable { mutableStateOf<String?>(null) }

    var favoriteSongIds by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadFavoriteIds(context))
    }
    var recentSearches by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadRecentSearches(context))
    }
    var externalReactionTrigger by rememberSaveable { mutableIntStateOf(0) }

    val favoriteSongIdSet = remember(favoriteSongIds) { favoriteSongIds.toSet() }

    val recordRecent: (String) -> Unit = { rawText ->
        val updated = FavoriteSongsStore.recordRecentSearch(recentSearches, rawText)
        if (updated != recentSearches) {
            recentSearches = updated
            FavoriteSongsStore.saveRecentSearches(context, updated)
        }
    }

    val closeSearchCleanly: () -> Unit = {
        if (searchQuery.isNotBlank()) {
            recordRecent(searchQuery)
        }
        isSearchActive = false
        searchQuery = ""
    }

    val songs by musicViewModel.songs.collectAsState()
    val currentSong by musicViewModel.currentSong.collectAsState()
    val isPlaying by musicViewModel.isPlaying.collectAsState()

    // Когда начинает играть новая песня (например, по окончании предыдущей или по кнопкам вперёд/назад),
    // синхронизируем выбранную пластинку в плеере
    LaunchedEffect(currentSong?.id) {
        val activeId = currentSong?.id
        if (activeId != null) {
            playerSelectedSongId = activeId
        }
    }

    // Если список треков опустел — закрываем экран винилового плеера обратно к пустому списку
    LaunchedEffect(songs.size) {
        if (songs.isEmpty()) {
            isLibraryPlayerOpen = false
            playerSelectedSongId = null
        } else if (playerSelectedSongId != null && songs.none { it.id == playerSelectedSongId }) {
            playerSelectedSongId = currentSong?.id ?: songs.first().id
        }
    }

    // По умолчанию по окончании песни автоматически воспроизводится следующая песня;
    // при включённой цикличности — повторяется текущая; при случайном порядке — выбирается случайная
    val latestRepeat by rememberUpdatedState(isRepeatEnabled)
    val latestShuffle by rememberUpdatedState(isShuffleEnabled)

    DisposableEffect(musicViewModel) {
        musicViewModel.setOnTrackEnded { endedSong ->
            val playlist = musicViewModel.songs.value
            if (playlist.isEmpty()) return@setOnTrackEnded

            when {
                latestRepeat -> {
                    musicViewModel.playSong(endedSong)
                }
                latestShuffle && playlist.size > 1 -> {
                    val candidates = playlist.filter { it.id != endedSong.id }
                    musicViewModel.playSong(candidates.random())
                }
                else -> {
                    val nextSong = musicViewModel.nextSongAfter(endedSong.id, playlist)
                    if (nextSong != null) {
                        musicViewModel.playSong(nextSong)
                    }
                }
            }
        }
        onDispose {
            musicViewModel.setOnTrackEnded(null)
        }
    }

    // Отслеживаем скачки перемотки без ежеквартальной рекомпозиции корневого экрана
    LaunchedEffect(musicViewModel) {
        var lastSongId: String? = null
        var lastPosMs = 0L
        musicViewModel.positionMs.collect { posMs ->
            val activeId = musicViewModel.currentSong.value?.id
            if (activeId != null && activeId == lastSongId) {
                if (abs(posMs - lastPosMs) > 1_800L) {
                    externalReactionTrigger += 1
                }
            }
            lastSongId = activeId
            lastPosMs = posMs
        }
    }

    val musicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            musicViewModel.addSongs(uris)
        }
    }

    SharyShellScreen(
        selectedTab = selectedTab,
        onTabSelect = { tab ->
            if (tab == SharyTab.LIBRARY) {
                // При нажатии на 1-й значок со списком снова открывается список песен
                if (selectedTab == SharyTab.LIBRARY) {
                    if (isLibraryPlayerOpen) {
                        isLibraryPlayerOpen = false
                    } else if (isSearchActive) {
                        closeSearchCleanly()
                    }
                } else {
                    selectedTab = SharyTab.LIBRARY
                    isLibraryPlayerOpen = false
                }
            } else {
                selectedTab = tab
            }
        },
        onAddSongsClick = { musicPickerLauncher.launch("audio/*") },
        songs = songs,
        currentSongId = currentSong?.id,
        playerSelectedSongId = playerSelectedSongId,
        isLibraryPlayerOpen = isLibraryPlayerOpen,
        favoriteSongIds = favoriteSongIdSet,
        isSearchActive = isSearchActive,
        searchQuery = searchQuery,
        onSearchQueryChange = { newQuery -> searchQuery = newQuery },
        recentSearches = recentSearches,
        onSelectRecentSearch = { chosen ->
            searchQuery = chosen
            recordRecent(chosen)
        },
        onRemoveRecentSearch = { itemToRemove ->
            val updated = recentSearches.filterNot { it == itemToRemove }
            recentSearches = updated
            FavoriteSongsStore.saveRecentSearches(context, updated)
        },
        onClearRecentSearches = {
            recentSearches = emptyList()
            FavoriteSongsStore.saveRecentSearches(context, emptyList())
        },
        onCommitSearchEntry = { entry -> recordRecent(entry) },
        onCloseSearch = closeSearchCleanly,
        onCollapseLibraryPlayer = {
            isLibraryPlayerOpen = false
        },
        onSelectPlayerSongOnly = { browsedSong ->
            // Просто выбирается при пролистывании в центр слайдера, но НЕ запускает воспроизведение
            playerSelectedSongId = browsedSong.id
        },
        onPlaySpecificSong = { chosenSong ->
            // При нажатии на мини-пластинку она выбирается и сразу играет
            playerSelectedSongId = chosenSong.id
            if (currentSong?.id != chosenSong.id) {
                musicViewModel.playSong(chosenSong)
            } else if (!isPlaying) {
                musicViewModel.toggleMusic()
            }
        },
        onPlayPauseSelectedSong = { selectedSong ->
            playerSelectedSongId = selectedSong.id
            if (currentSong?.id == selectedSong.id) {
                musicViewModel.toggleMusic()
            } else {
                musicViewModel.playSong(selectedSong)
            }
        },
        onSeekSelectedSong = { song, targetMs ->
            if (currentSong?.id != song.id) {
                val wasPlaying = isPlaying
                playerSelectedSongId = song.id
                musicViewModel.playSong(song)
                if (!wasPlaying) {
                    musicViewModel.toggleMusic()
                }
            }
            musicViewModel.seekTo(targetMs)
        },
        positionMsFlow = musicViewModel.positionMs,
        durationMsFlow = musicViewModel.durationMs,
        onTopLogoClick = {
            if (isLibraryPlayerOpen) {
                isLibraryPlayerOpen = false
            } else if (isSearchActive) {
                closeSearchCleanly()
            }
        },
        onTopSearchClick = {
            if (selectedTab != SharyTab.LIBRARY) {
                selectedTab = SharyTab.LIBRARY
                isLibraryPlayerOpen = false
                isSearchActive = true
            } else if (isLibraryPlayerOpen) {
                isLibraryPlayerOpen = false
                isSearchActive = true
            } else if (isSearchActive) {
                closeSearchCleanly()
            } else {
                isSearchActive = true
            }
        },
        isPlaying = isPlaying,
        isShuffleEnabled = isShuffleEnabled,
        isRepeatEnabled = isRepeatEnabled,
        externalReactionTrigger = externalReactionTrigger,
        onSongClick = { clickedSong ->
            // При нажатии песни из списка открывается виниловый плеер, но музыка стоит НА ПАУЗЕ
            playerSelectedSongId = clickedSong.id
            isLibraryPlayerOpen = true
            if (currentSong?.id != clickedSong.id) {
                musicViewModel.playSong(clickedSong)
                musicViewModel.toggleMusic()
            } else if (isPlaying) {
                musicViewModel.toggleMusic()
            }
        },
        onDeleteSong = { songToDelete ->
            musicViewModel.removeSong(songToDelete)
            if (songToDelete.id in favoriteSongIds) {
                val updated = favoriteSongIds.filterNot { it == songToDelete.id }
                favoriteSongIds = updated
                FavoriteSongsStore.saveFavoriteIds(context, updated)
            }
        },
        onPlayPauseClick = {
            if (currentSong != null) {
                musicViewModel.toggleMusic()
            } else if (songs.isNotEmpty()) {
                musicViewModel.playSong(songs.first())
            }
        },
        onPreviousClick = {
            if (songs.isNotEmpty()) {
                val anchorId = if (selectedTab == SharyTab.LIBRARY && isLibraryPlayerOpen) {
                    playerSelectedSongId ?: currentSong?.id
                } else {
                    currentSong?.id
                }
                val currentPosMs = musicViewModel.positionMs.value
                if (anchorId == currentSong?.id && currentPosMs > 3_000L && currentSong != null) {
                    musicViewModel.seekTo(0L)
                } else {
                    val currentIdx = songs.indexOfFirst { it.id == anchorId }
                    val prevIdx = if (currentIdx <= 0) songs.lastIndex else currentIdx - 1
                    val prevSong = songs[prevIdx]
                    playerSelectedSongId = prevSong.id
                    musicViewModel.playSong(prevSong)
                }
            }
        },
        onNextClick = {
            if (songs.isNotEmpty()) {
                val anchorId = if (selectedTab == SharyTab.LIBRARY && isLibraryPlayerOpen) {
                    playerSelectedSongId ?: currentSong?.id
                } else {
                    currentSong?.id
                }
                val currentIdx = songs.indexOfFirst { it.id == anchorId }
                val nextSong = when {
                    isShuffleEnabled && songs.size > 1 -> {
                        val candidates = songs.filter { it.id != anchorId }
                        candidates.random()
                    }
                    isRepeatEnabled && anchorId != null && songs.size == 1 -> {
                        if (currentSong?.id == anchorId) {
                            musicViewModel.seekTo(0L)
                            if (!isPlaying) musicViewModel.toggleMusic()
                            null
                        } else {
                            songs.first()
                        }
                    }
                    else -> {
                        val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % songs.size
                        songs[nextIdx]
                    }
                }
                if (nextSong != null) {
                    playerSelectedSongId = nextSong.id
                    musicViewModel.playSong(nextSong)
                }
            }
        },
        onShuffleClick = { isShuffleEnabled = !isShuffleEnabled },
        onRepeatClick = { isRepeatEnabled = !isRepeatEnabled },
        onSeekToMs = { targetMs ->
            externalReactionTrigger += 1
            musicViewModel.seekTo(targetMs)
        },
        onToggleFavoriteSong = { songId ->
            val wasFavorite = songId in favoriteSongIds
            val updated = if (wasFavorite) {
                favoriteSongIds.filterNot { it == songId }
            } else {
                favoriteSongIds + songId
            }
            favoriteSongIds = updated
            FavoriteSongsStore.saveFavoriteIds(context, updated)
        }
    )
}
