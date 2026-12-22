package com.example.sharedmusic.logic.library

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.sharedmusic.logic.model.Song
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

internal object SongMetadataMemoryCache {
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
            val resolver = context.applicationContext.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val rawMax = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (rawMax / (sampleSize * 2) >= 512) sampleSize *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return false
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

internal fun extractSongMetadata(context: Context, song: Song): SongExtraMetadata {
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
