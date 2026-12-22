package com.example.sharedmusic.design.bindings

import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.example.sharedmusic.logic.player.AudioFxHolder
import com.example.sharedmusic.logic.player.enableAccurateMp3SeekingSafely
import com.example.sharedmusic.logic.player.extractExoPlayerSafely
import com.example.sharedmusic.logic.player.readAudioSessionIdSafely
import com.example.sharedmusic.logic.settings.AppSettingsState
import com.example.sharedmusic.logic.viewmodel.MusicViewModel

// Мост реальных аудиоэффектов (аппаратный эквалайзер Android, усиление баса, громкость и скорость воспроизведения),
// а также включение CBR/VBR-перемотки для MP3 без таблицы TOC в заголовке Xing/Info.
@Composable
fun SharyAudioEffectsBridge(
    musicViewModel: MusicViewModel,
    settings: AppSettingsState,
    isInActiveRoom: Boolean
) {
    val exoPlayer = remember(musicViewModel) {
        extractExoPlayerSafely(musicViewModel)?.also { player ->
            enableAccurateMp3SeekingSafely(player)
        }
    }
    var audioSessionId by remember { mutableIntStateOf(AudioManager.AUDIO_SESSION_ID_GENERATE) }
    val latestSettings by rememberUpdatedState(settings)
    val latestInRoom by rememberUpdatedState(isInActiveRoom)

    // Слушаем актуальный audioSessionId у ExoPlayer через стабильный Player.Listener
    DisposableEffect(exoPlayer) {
        if (exoPlayer == null) return@DisposableEffect onDispose {}

        val refreshSessionId: () -> Unit = {
            val sid = readAudioSessionIdSafely(exoPlayer)
            if (sid > 0 && sid != audioSessionId) {
                audioSessionId = sid
            }
        }

        refreshSessionId()

        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                refreshSessionId()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                refreshSessionId()
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                refreshSessionId()
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Применяем громкость и скорость воспроизведения напрямую к Player
    LaunchedEffect(exoPlayer, settings.playerVolumePercent, settings.playbackSpeed, isInActiveRoom) {
        val player = exoPlayer ?: return@LaunchedEffect
        runCatching {
            player.volume = (settings.playerVolumePercent / 100f).coerceIn(0f, 1f)
            val effectiveSpeed = if (isInActiveRoom) 1.0f else settings.playbackSpeed.coerceIn(0.75f, 1.5f)
            player.setPlaybackSpeed(effectiveSpeed)
        }
    }

    // Создаём и удерживаем системные Equalizer и BassBoost на текущей аудиосессии плеера
    val holder = remember { AudioFxHolder() }

    DisposableEffect(audioSessionId) {
        holder.release()
        if (audioSessionId > 0) {
            holder.attach(audioSessionId)
            holder.apply(latestSettings)
        }
        onDispose {
            holder.release()
        }
    }

    // Мгновенно обновляем полосы частот и бас при движении ползунков в Настройках
    LaunchedEffect(
        audioSessionId,
        settings.equalizerEnabled,
        settings.eqBandLevelsDb,
        settings.bassBoostPercent
    ) {
        holder.apply(settings)
        exoPlayer?.let { player ->
            runCatching {
                player.setPlaybackSpeed(
                    if (latestInRoom) 1.0f else settings.playbackSpeed.coerceIn(0.75f, 1.5f)
                )
            }
        }
    }
}
