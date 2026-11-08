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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import kotlin.math.abs

// Корневая точка входа UI: связывает каркас SHARY, системный выбор аудиофайлов,
// управление воспроизведением в Комнате и импульсы векторной анимации волн
@Composable
fun AppNavigation() {
    val musicViewModel: MusicViewModel = viewModel()
    var selectedTab by rememberSaveable { mutableStateOf(SharyTab.LIBRARY) }
    var isShuffleEnabled by rememberSaveable { mutableStateOf(false) }
    var isRepeatEnabled by rememberSaveable { mutableStateOf(false) }
    var favoriteSongIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    var externalReactionTrigger by rememberSaveable { mutableIntStateOf(0) }

    val songs by musicViewModel.songs.collectAsState()
    val currentSong by musicViewModel.currentSong.collectAsState()
    val isPlaying by musicViewModel.isPlaying.collectAsState()
    val positionMs by musicViewModel.positionMs.collectAsState()

    // Автоматическое отслеживание перемотки музыки (включая синхронную перемотку в комнате):
    // если внутри одного трека позиция скакнула больше чем на 1.8 сек — даём вспышку и увеличение волнам
    var lastObservedSongId by remember { mutableStateOf<String?>(null) }
    var lastObservedPositionMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(positionMs, currentSong?.id) {
        val activeId = currentSong?.id
        if (activeId != null && activeId == lastObservedSongId) {
            if (abs(positionMs - lastObservedPositionMs) > 1_800L) {
                externalReactionTrigger++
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
        onTabSelect = { tab -> selectedTab = tab },
        onAddSongsClick = { musicPickerLauncher.launch("audio/*") },
        isPlaying = isPlaying,
        isShuffleEnabled = isShuffleEnabled,
        isRepeatEnabled = isRepeatEnabled,
        externalReactionTrigger = externalReactionTrigger,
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
            externalReactionTrigger++
            musicViewModel.seekTo(targetMs)
        },
        onToggleFavoriteSong = { songId ->
            val wasFavorite = songId in favoriteSongIds
            favoriteSongIds = if (wasFavorite) {
                favoriteSongIds - songId
            } else {
                // При добавлении песни в понравившиеся волны реагируют вспышкой и увеличением
                externalReactionTrigger++
                favoriteSongIds + songId
            }
        }
    )
}
