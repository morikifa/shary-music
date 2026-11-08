package com.example.sharedmusic.design.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.sharedmusic.logic.model.RemotePlaybackCommand
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

// Сохранённый мост синхронизации партнёра между локальным плеером (MusicViewModel) и комнатой (RoomController):
// будет подключён к новому интерфейсу на этапе подвязки кнопок и функционала
@Composable
fun PartnerPlaybackBridge(
    musicViewModel: MusicViewModel,
    connectionManager: RoomController
) {
    val remoteScope = rememberCoroutineScope()

    val latestRemoteCommand = remember {
        AtomicReference<RemotePlaybackCommand?>(null)
    }

    val pendingRemoteTracks = remember {
        ConcurrentHashMap.newKeySet<String>()
    }

    DisposableEffect(musicViewModel, connectionManager) {
        // Локальный Play / Pause / Seek отправляет состояние в Firebase
        musicViewModel.setPlaybackPublisher { song, positionMs, isPlaying ->
            connectionManager.publishPlaybackState(
                song = song,
                positionMs = positionMs,
                isPlaying = isPlaying
            )
        }

        // Автопереход к следующему треку плейлиста комнаты
        musicViewModel.setOnTrackEnded { ended ->
            if (connectionManager.currentRoomCode == null) return@setOnTrackEnded
            if (!connectionManager.canControlPlayback()) return@setOnTrackEnded

            val localSongs = musicViewModel.songs.value
            val playlist = connectionManager.roomTracks.mapNotNull { track ->
                localSongs.firstOrNull {
                    it.id == track.id ||
                        it.title.trim().equals(
                            track.title.trim(),
                            ignoreCase = true
                        )
                }
            }
            if (playlist.isEmpty()) return@setOnTrackEnded

            val next = musicViewModel.nextSongAfter(ended.id, playlist)
                ?: return@setOnTrackEnded
            musicViewModel.playSong(next)
        }

        // Приём удалённых команд воспроизведения и автоскачивание недостающего трека
        connectionManager.setPlaybackListener { command ->
            latestRemoteCommand.set(command)

            val applied = musicViewModel.applyRemotePlayback(command)
            if (!applied) {
                val trackId = command.trackId

                if (pendingRemoteTracks.add(trackId)) {
                    remoteScope.launch {
                        try {
                            repeat(120) {
                                val latest = latestRemoteCommand.get()
                                    ?: return@launch

                                if (latest.trackId != trackId) {
                                    return@launch
                                }

                                if (!connectionManager.isLatestPlaybackCommand(latest)) {
                                    return@launch
                                }

                                if (musicViewModel.applyRemotePlayback(latest)) {
                                    return@launch
                                }

                                val track = connectionManager.roomTracks.firstOrNull {
                                    it.id == trackId
                                }

                                if (track != null && !connectionManager.isBusy) {
                                    connectionManager.downloadTrack(track) { file ->
                                        musicViewModel.addSongFromFile(
                                            file = file,
                                            title = track.title,
                                            songId = track.id
                                        )

                                        val newest = latestRemoteCommand.get()
                                        if (
                                            newest != null &&
                                            newest.trackId == track.id &&
                                            connectionManager.isLatestPlaybackCommand(newest)
                                        ) {
                                            musicViewModel.applyRemotePlayback(newest)
                                        }
                                    }
                                    return@launch
                                }

                                delay(250L)
                            }
                        } finally {
                            pendingRemoteTracks.remove(trackId)
                        }
                    }
                }
            }
        }

        onDispose {
            musicViewModel.setPlaybackPublisher(null)
            musicViewModel.setOnTrackEnded(null)
            connectionManager.setPlaybackListener(null)
            connectionManager.dispose()
        }
    }

    // Раз в 3 секунды ведущее устройство отправляет контрольную позицию трека
    LaunchedEffect(connectionManager, musicViewModel) {
        while (true) {
            delay(3_000L)
            val song = musicViewModel.currentSong.value
            if (song != null && musicViewModel.isPlaying.value) {
                connectionManager.publishHeartbeat(
                    song = song,
                    positionMs = musicViewModel.positionMs.value
                )
            }
        }
    }
}
