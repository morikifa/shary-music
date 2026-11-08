package com.example.sharedmusic.design.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import kotlin.math.abs

// Корневая точка входа UI: связывает каркас SHARY, плейлист, избранное, поиск с недавними и управление музыкой
@Composable
fun AppNavigation() {
    val context = LocalContext.current.applicationContext
    val musicViewModel: MusicViewModel = viewModel()

    var selectedTab by rememberSaveable { mutableStateOf(SharyTab.LIBRARY) }
    var isShuffleEnabled by rememberSaveable { mutableStateOf(false) }
    var isRepeatEnabled by rememberSaveable { mutableStateOf(false) }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var favoriteSongIds by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadFavoriteIds(context))
    }
    var recentSearches by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadRecentSearches(context))
    }
    var externalReactionTrigger by rememberSaveable { mutableIntStateOf(0) }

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
    val positionMs by musicViewModel.positionMs.collectAsState()

    // Отслеживаем перемотку трека (если позиция изменилась скачком > 1.8 сек — даём импульс волнам)
    var lastObservedSongId by remember { mutableStateOf<String?>(null) }
    var lastObservedPositionMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(positionMs, currentSong?.id) {
        val activeId = currentSong?.id
        if (activeId != null && activeId == lastObservedSongId) {
            if (abs(positionMs - lastObservedPositionMs) > 1_800L) {
                externalReactionTrigger += 1
            }
        }
        lastObservedSongId = activeId
        lastObservedPositionMs = positionMs
    }

    // Системное окно выбора 1 или нескольких аудиофайлов по нажатию на "+"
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
            if (tab == SharyTab.LIBRARY && selectedTab == SharyTab.LIBRARY && isSearchActive) {
                closeSearchCleanly()
            } else {
                selectedTab = tab
            }
        },
        onAddSongsClick = { musicPickerLauncher.launch("audio/*") },
        songs = songs,
        currentSongId = currentSong?.id,
        favoriteSongIds = favoriteSongIds.toSet(),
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
        onTopLogoClick = {
            if (isSearchActive) {
                closeSearchCleanly()
            }
        },
        onTopSearchClick = {
            if (selectedTab != SharyTab.LIBRARY) {
                selectedTab = SharyTab.LIBRARY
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
            if (currentSong?.id == clickedSong.id) {
                musicViewModel.toggleMusic()
            } else {
                musicViewModel.playSong(clickedSong)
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
                if (positionMs > 3_000L && currentSong != null) {
                    musicViewModel.seekTo(0L)
                } else {
                    val currentIdx = songs.indexOfFirst { it.id == currentSong?.id }
                    val prevIdx = if (currentIdx <= 0) songs.lastIndex else currentIdx - 1
                    musicViewModel.playSong(songs[prevIdx])
                }
            }
        },
        onNextClick = {
            if (songs.isNotEmpty()) {
                val currentIdx = songs.indexOfFirst { it.id == currentSong?.id }
                val nextSong = when {
                    isShuffleEnabled && songs.size > 1 -> {
                        val candidates = songs.filter { it.id != currentSong?.id }
                        candidates.random()
                    }
                    isRepeatEnabled && currentSong != null && songs.size == 1 -> {
                        musicViewModel.seekTo(0L)
                        null
                    }
                    else -> {
                        val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % songs.size
                        songs[nextIdx]
                    }
                }
                if (nextSong != null) {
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
