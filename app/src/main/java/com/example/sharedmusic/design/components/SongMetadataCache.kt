package com.example.sharedmusic.design.components

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.sharedmusic.logic.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

// Расширенные метаданные аудиофайла для карточки трека, сортировки, фильтрации по формату и инспектора в Профиле
data class SongExtraMetadata(
    val coverBitmap: ImageBitmap? = null,
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val addedTimestampMs: Long = 0L,
    val extension: String = "mp3",
    val bitrateKbps: Int = 0,
    val sampleRateHz: Int = 0,
    val artist: String = "",
    val mimeType: String = ""
)

private object SongMetadataMemoryCache {
    private val cache = object : LruCache<String, SongExtraMetadata>(128) {}

    fun get(songId: String): SongExtraMetadata? = synchronized(cache) {
        cache.get(songId)
    }

    fun put(songId: String, value: SongExtraMetadata) = synchronized(cache) {
        cache.put(songId, value)
    }

    fun invalidate(songId: String) = synchronized(cache) {
        cache.remove(songId)
    }
}

// Хранилище пользовательских обложек (PNG), добавленных значком «PNG» в меню поиска комнаты.
// Обложка сохраняется на диск и переопределяет встроенное изображение файла песни.
object SongCoverOverrideStore {
    private const val DIR_NAME = "cover_overrides"

    // Счётчик «тиков» карты обложек: меняется после каждой смены обложки,
    // чтобы списки песен перечитали метаданные и показали новую картинку
    val version = androidx.compose.runtime.mutableIntStateOf(0)

    private fun dirFor(context: Context): File =
        File(context.applicationContext.filesDir, DIR_NAME)

    fun fileFor(context: Context, songId: String): File {
        val safe = songId.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "song" }
        return File(dirFor(context), "$safe.png")
    }

    fun getOverride(context: Context, songId: String): android.graphics.Bitmap? {
        val file = fileFor(context, songId)
        if (!file.exists()) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    // Сохраняет выбранное изображение как PNG-обложку песни (масштабируется до 512 px)
    fun saveFromUri(context: Context, songId: String, uri: Uri): Boolean {
        return try {
            val bytes = context.applicationContext.contentResolver.openInputStream(uri)
                ?.use { it.readBytes() } ?: return false
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val rawMax = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (rawMax / (sampleSize * 2) >= 512) sampleSize *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return false
            val dir = dirFor(context)
            if (!dir.exists()) dir.mkdirs()
            val target = fileFor(context, songId)
            val tmp = File(dir, target.name + ".tmp")
            java.io.FileOutputStream(tmp).use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            if (target.exists()) target.delete()
            val ok = tmp.renameTo(target)
            if (ok) {
                SongMetadataMemoryCache.invalidate(songId)
                version.intValue = version.intValue + 1
            }
            ok
        } catch (_: Exception) {
            false
        }
    }
}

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
            // Для песен с пользовательской обложкой (PNG) устаревшие записи не переиспользуются:
            // после смены обложки метаданные перечитываются заново
            val hasCoverOverride = SongCoverOverrideStore.fileFor(context, song.id).exists()
            val known = SongMetadataMemoryCache.get(song.id) ?: if (hasCoverOverride) null else previous[song.id]
            if (known != null) {
                readyNow[song.id] = known
            } else {
                pending.add(song)
            }
        }
        if (readyNow.isNotEmpty()) {
            mapState.value = readyNow
        }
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

private fun extractSongMetadata(context: Context, song: Song): SongExtraMetadata {
    val path = song.uri.path
    val localFile = if (!path.isNullOrBlank()) File(path) else null
    val sizeBytes = if (localFile != null && localFile.exists() && localFile.isFile) {
        localFile.length()
    } else {
        resolveContentSizeBytes(context, song.uri)
    }
    val addedTimestampMs = if (localFile != null && localFile.exists()) {
        localFile.lastModified()
    } else {
        0L
    }
    val rawExt = localFile?.extension?.lowercase().orEmpty()

    var durationMs = song.durationMs
    var coverImage: ImageBitmap? = null
    var bitrateKbps = 0
    var sampleRateHz = 0
    var artist = ""
    var mimeType = ""

    val retriever = MediaMetadataRetriever()
    try {
        if (localFile != null && localFile.exists()) {
            retriever.setDataSource(localFile.absolutePath)
        } else {
            retriever.setDataSource(context, song.uri)
        }

        val extractedDuration = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull()
        if (extractedDuration != null && extractedDuration > 0L) {
            durationMs = extractedDuration
        }

        val extractedBitrate = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
            ?.toLongOrNull()
        if (extractedBitrate != null && extractedBitrate > 0L) {
            bitrateKbps = (extractedBitrate / 1000L).toInt()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sr = runCatching {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toIntOrNull()
            }.getOrNull()
            if (sr != null && sr > 0) {
                sampleRateHz = sr
            }
        }

        artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            ?.trim()
            .orEmpty()

        mimeType = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
            ?.trim()
            ?.lowercase()
            .orEmpty()

        val pictureBytes = retriever.embeddedPicture
        if (pictureBytes != null && pictureBytes.isNotEmpty()) {
            coverImage = decodeSampledBitmap(pictureBytes, maxSidePx = 256)
        }
    } catch (_: Exception) {
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }

    val resolvedExt = when {
        rawExt.isNotBlank() && rawExt != "audio" -> rawExt
        mimeType.contains("mpeg") || mimeType.contains("mp3") -> "mp3"
        mimeType.contains("flac") -> "flac"
        mimeType.contains("mp4") || mimeType.contains("aac") || mimeType.contains("m4a") -> "m4a"
        mimeType.contains("ogg") || mimeType.contains("vorbis") || mimeType.contains("opus") -> "ogg"
        mimeType.contains("wav") -> "wav"
        localFile != null && hasMp3Signature(localFile) -> "mp3"
        else -> rawExt.ifBlank { "audio" }
    }

    // Пользовательская обложка (PNG), заданная значком «PNG» в меню поиска комнаты,
    // важнее встроенного изображения файла
    val overrideCover = SongCoverOverrideStore.getOverride(context, song.id)?.asImageBitmap()

    return SongExtraMetadata(
        coverBitmap = overrideCover ?: coverImage,
        durationMs = durationMs,
        sizeBytes = sizeBytes,
        addedTimestampMs = addedTimestampMs,
        extension = resolvedExt,
        bitrateKbps = bitrateKbps,
        sampleRateHz = sampleRateHz,
        artist = artist,
        mimeType = mimeType
    )
}

private fun hasMp3Signature(file: File): Boolean {
    return try {
        val header = ByteArray(16)
        val read = file.inputStream().use { it.read(header) }
        if (read < 3) return false
        val isId3 = header[0] == 'I'.code.toByte() &&
            header[1] == 'D'.code.toByte() &&
            header[2] == '3'.code.toByte()
        val isMpegSync = (header[0].toInt() and 0xFF) == 0xFF &&
            ((header[1].toInt() and 0xE0) == 0xE0)
        isId3 || isMpegSync
    } catch (_: Exception) {
        false
    }
}

private fun resolveContentSizeBytes(context: Context, uri: Uri): Long {
    return try {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
            afd.length.coerceAtLeast(0L)
        } ?: 0L
    } catch (_: Exception) {
        0L
    }
}

private fun decodeSampledBitmap(bytes: ByteArray, maxSidePx: Int): ImageBitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
        val rawMax = max(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (rawMax / (sampleSize * 2) >= maxSidePx) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
