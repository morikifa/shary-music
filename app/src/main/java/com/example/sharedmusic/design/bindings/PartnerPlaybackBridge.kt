package com.example.sharedmusic.design.bindings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.example.sharedmusic.R
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.model.RemotePlaybackCommand
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.room.playlist.playableSongs
import com.example.sharedmusic.logic.settings.AppSettingsStore
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Единый мост синхронизации партнёра между локальным плеером (MusicViewModel) и комнатой (RoomController):
// - публикует Play/Pause/Seek в Firebase для админов;
// - автоматически скачивает во временный кэш и запускает удалённый трек у слушателей с учётом настроек «Только по Wi-Fi» и «Только безопасные MP3»;
// - управляет автопереходом треков как внутри Комнаты, так и в локальной Библиотеке.
@Composable
fun PartnerPlaybackBridge(
    musicViewModel: MusicViewModel,
    connectionManager: RoomController,
    userLibrarySongs: List<Song>,
    isRepeatEnabled: Boolean,
    isShuffleEnabled: Boolean,
    wifiOnlyTransfers: Boolean = false,
    onlySafeMp3Files: Boolean = false,
    // Синхронизация прослушивания с главным админом: при выключении удалённые команды не применяются
    isSyncListeningEnabled: Boolean = true,
    // Автозагрузка песен комнаты: скачивать трек сразу, не дожидаясь нажатия значка получения файла
    autoDownloadRoomTracks: Boolean = true,
    onBlockedNotice: (String) -> Unit = {}
) {
    val appContext = LocalContext.current.applicationContext
    val remoteScope = rememberCoroutineScope()

    val latestLibrarySongs by rememberUpdatedState(userLibrarySongs)
    val latestRepeat by rememberUpdatedState(isRepeatEnabled)
    val latestShuffle by rememberUpdatedState(isShuffleEnabled)
    val latestWifiOnly by rememberUpdatedState(wifiOnlyTransfers)
    val latestSafeMp3Only by rememberUpdatedState(onlySafeMp3Files)
    val latestOnBlocked by rememberUpdatedState(onBlockedNotice)
    val latestSync by rememberUpdatedState(isSyncListeningEnabled)
    val latestAutoDownload by rememberUpdatedState(autoDownloadRoomTracks)

    val latestRemoteCommand = remember {
        AtomicReference<RemotePlaybackCommand?>(null)
    }

    val pendingRemoteTracks = remember {
        ConcurrentHashMap.newKeySet<String>()
    }

    DisposableEffect(musicViewModel, connectionManager) {
        musicViewModel.setPlaybackPublisher { song, positionMs, isPlaying ->
            if (connectionManager.currentRoomCode != null && connectionManager.canControlPlayback()) {
                connectionManager.publishPlaybackState(
                    song = song,
                    positionMs = positionMs,
                    isPlaying = isPlaying
                )
            }
        }

        musicViewModel.setOnTrackEnded { ended ->
            if (connectionManager.currentRoomCode != null) {
                if (!connectionManager.canControlPlayback()) return@setOnTrackEnded

                val localSongs = musicViewModel.songs.value
                val playlist = connectionManager.roomTracks.playableSongs(localSongs)
                if (playlist.isEmpty()) return@setOnTrackEnded

                when {
                    latestRepeat -> musicViewModel.playSong(ended)
                    latestShuffle && playlist.size > 1 -> {
                        val candidates = playlist.filter { it.id != ended.id }
                        candidates.randomOrNull()?.let(musicViewModel::playSong)
                    }
                    else -> {
                        val next = musicViewModel.nextSongAfter(ended.id, playlist) ?: return@setOnTrackEnded
                        musicViewModel.playSong(next)
                    }
                }
            } else {
                val playlist = latestLibrarySongs.ifEmpty { musicViewModel.songs.value }
                if (playlist.isEmpty()) return@setOnTrackEnded

                when {
                    latestRepeat -> musicViewModel.playSong(ended)
                    latestShuffle && playlist.size > 1 -> {
                        val candidates = playlist.filter { it.id != ended.id }
                        candidates.randomOrNull()?.let(musicViewModel::playSong)
                    }
                    else -> {
                        val next = musicViewModel.nextSongAfter(ended.id, playlist)
                        if (next != null) {
                            musicViewModel.playSong(next)
                        }
                    }
                }
            }
        }

        connectionManager.setPlaybackListener { command ->
            // Пользователь выключил синхронизацию: слушаем независимо, команды админа не применяем
            if (!latestSync) return@setPlaybackListener

            val sourceRoom = connectionManager.currentRoomCode ?: return@setPlaybackListener
            latestRemoteCommand.set(command)

            val applied = musicViewModel.applyRemotePlayback(command)
            if (!applied) {
                val trackId = command.trackId

                val pendingKey = "$sourceRoom/$trackId"
                if (pendingRemoteTracks.add(pendingKey)) {
                    remoteScope.launch {
                        try {
                            if (latestWifiOnly && !AppSettingsStore.isWifiConnected(appContext)) {
                                latestOnBlocked(Strings.text(R.string.ui_waiting_for_wi_fi_to_download_the))
                                return@launch
                            }

                            repeat(120) {
                                if (!latestSync || connectionManager.currentRoomCode != sourceRoom) return@launch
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
                                    it.id == trackId ||
                                        it.title.trim().equals(latest.title.trim(), ignoreCase = true)
                                }

                                if (track != null && !connectionManager.isBusy) {
                                    if (latestSafeMp3Only && !AppSettingsStore.isSafeMp3RoomTrackMetadata(track)) {
                                        latestOnBlocked(Strings.text(R.string.ui_track_skipped_only_safe_mp3_files_are))
                                        return@launch
                                    }

                                    connectionManager.downloadTrack(track) { file ->
                                        if (connectionManager.currentRoomCode != sourceRoom) return@downloadTrack
                                        if (latestSafeMp3Only && !AppSettingsStore.isSafeMp3File(file)) {
                                            runCatching { file.delete() }
                                            latestOnBlocked(Strings.text(R.string.ui_file_rejected_by_the_mp3_safety_check))
                                            return@downloadTrack
                                        }

                                        musicViewModel.addSongFromFile(
                                            file = file,
                                            title = track.title,
                                            songId = track.id
                                        )

                                        // Автозагрузка: сразу запускаем трек, чтобы синхронное прослушивание не рвалось.
                                        // Если автозагрузка выключена — трек просто появляется в библиотеке и ждёт нажатия.
                                        val newest = latestRemoteCommand.get()
                                        val shouldAutoStart = latestAutoDownload && latestSync
                                        if (
                                            shouldAutoStart &&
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
                            pendingRemoteTracks.remove(pendingKey)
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

    LaunchedEffect(connectionManager, musicViewModel) {
        while (true) {
            delay(3_000L)
            val song = musicViewModel.currentSong.value
            if (
                song != null &&
                musicViewModel.isPlaying.value &&
                connectionManager.currentRoomCode != null &&
                connectionManager.canControlPlayback()
            ) {
                connectionManager.publishHeartbeat(
                    song = song,
                    positionMs = musicViewModel.positionMs.value
                )
            }
        }
    }
}
