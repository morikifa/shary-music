package com.example.sharedmusic.design.components

import android.media.MediaMetadataRetriever
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.sharedmusic.logic.library.SongCoverOverrideStore
import com.example.sharedmusic.logic.library.SongExtraMetadata
import com.example.sharedmusic.logic.library.SongMetadataMemoryCache
import com.example.sharedmusic.logic.library.extractSongMetadata
import com.example.sharedmusic.logic.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Фоновая предзагрузка метаданных всего списка песен для мгновенной сортировки и карточки в Профиле
@Composable
fun rememberSongsMetadataMap(songs: List<Song>): Map<String, SongExtraMetadata> {
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        return remember(songs) {
            songs.mapIndexed { idx, s ->
                s.id to SongExtraMetadata(
                    coverBitmap = null,
                    durationMs = if (s.durationMs > 0L) s.durationMs else (180_000L + idx * 25_000L),
                    sizeBytes = 4_200_000L + idx * 950_000L,
                    addedTimestampMs = 1_700_000_000_000L + idx * 60_000L,
                    extension = if (idx % 3 == 2) "flac" else "mp3",
                    bitrateKbps = 320,
                    sampleRateHz = 44100,
                    artist = "",
                    mimeType = "audio/mpeg"
                )
            }.toMap()
        }
    }

    val context = LocalContext.current.applicationContext
    val mapState = remember { mutableStateOf<Map<String, SongExtraMetadata>>(emptyMap()) }

    // Стабильный ключ по составу списка: при простом пересоздании объекта списка с теми же песнями
    // повторного чтения файлов (MediaMetadataRetriever) не происходит — это главная причина «тяжести»
    // на больших библиотеках и старых устройствах.
    val songsKey = remember(songs) {
        buildString(songs.size * 8) {
            for (song in songs) {
                append(song.id)
                append('|')
                append(song.uri.toString().hashCode())
                append(';')
            }
        }
    }
    // Смена пользовательской обложки (значок «PNG») перечитывает метаданные затронутой песни
    val coverVersion = SongCoverOverrideStore.version.intValue

    LaunchedEffect(songsKey, coverVersion) {
        if (songs.isEmpty()) {
            mapState.value = emptyMap()
            return@LaunchedEffect
        }

        // 1. Мгновенно показываем всё, что уже есть в памяти (без единого обращения к диску)
        val previous = mapState.value
        val readyNow = LinkedHashMap<String, SongExtraMetadata>(songs.size)
        val pending = ArrayList<Song>(4)
        for (song in songs) {
            val known = SongMetadataMemoryCache.get(song.id) ?: if (coverVersion == 0) previous[song.id] else null
            if (known != null) {
                readyNow[song.id] = known
            } else {
                pending.add(song)
            }
        }
        mapState.value = readyNow
        if (pending.isEmpty()) {
            return@LaunchedEffect
        }

        // 2. Догружаем в фоне ТОЛЬКО новые треки и дополняем карту, не трогая уже показанные записи
        val loaded = withContext(Dispatchers.IO) {
            val additions = LinkedHashMap<String, SongExtraMetadata>(pending.size)
            for (song in pending) {
                val extracted = SongMetadataMemoryCache.get(song.id) ?: extractSongMetadata(context, song)
                SongMetadataMemoryCache.put(song.id, extracted)
                additions[song.id] = extracted
            }
            additions
        }
        if (loaded.isNotEmpty()) {
            val merged = LinkedHashMap<String, SongExtraMetadata>(mapState.value.size + loaded.size)
            merged.putAll(mapState.value)
            merged.putAll(loaded)
            mapState.value = merged
        }
    }

    return mapState.value
}

@Composable
fun rememberSongExtraMetadata(song: Song): State<SongExtraMetadata> {
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        return remember(song.id) {
            mutableStateOf(
                SongExtraMetadata(
                    coverBitmap = null,
                    durationMs = if (song.durationMs > 0L) song.durationMs else 205_000L,
                    sizeBytes = 4_823_450L,
                    addedTimestampMs = 1_700_000_000_000L,
                    extension = "mp3",
                    bitrateKbps = 320,
                    sampleRateHz = 44100
                )
            )
        }
    }

    val context = LocalContext.current.applicationContext
    val cached = SongMetadataMemoryCache.get(song.id)

    return produceState(
        initialValue = cached ?: SongExtraMetadata(durationMs = song.durationMs),
        key1 = song.id,
        key2 = song.uri,
        key3 = SongCoverOverrideStore.version.intValue
    ) {
        val existing = SongMetadataMemoryCache.get(song.id)
        if (existing != null) {
            value = existing
        } else {
            val loaded = withContext(Dispatchers.IO) {
                extractSongMetadata(context = context, song = song)
            }
            SongMetadataMemoryCache.put(song.id, loaded)
            value = loaded
        }
    }
}
