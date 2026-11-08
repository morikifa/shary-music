package com.example.sharedmusic.design.components

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.sharedmusic.logic.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

// Дополнительные метаданные аудиофайла: встроенная обложка, длительность и вес файла в байтах
data class SongExtraMetadata(
    val coverBitmap: ImageBitmap? = null,
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L
)

// Память-кэш метаданных песен, чтобы список не перечитывал файлы при прокрутке
private object SongMetadataMemoryCache {
    private val cache = object : LruCache<String, SongExtraMetadata>(96) {}

    fun get(songId: String): SongExtraMetadata? = synchronized(cache) {
        cache.get(songId)
    }

    fun put(songId: String, value: SongExtraMetadata) = synchronized(cache) {
        cache.put(songId, value)
    }
}

// Асинхронно подгружает обложку трека, точную длительность и размер файла в фоновом потоке
@Composable
fun rememberSongExtraMetadata(song: Song): State<SongExtraMetadata> {
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        val fallbackSize = 4_823_450L
        return androidx.compose.runtime.remember(song.id) {
            androidx.compose.runtime.mutableStateOf(
                SongExtraMetadata(
                    coverBitmap = null,
                    durationMs = if (song.durationMs > 0L) song.durationMs else 205_000L,
                    sizeBytes = fallbackSize
                )
            )
        }
    }

    val context = LocalContext.current.applicationContext
    val cached = SongMetadataMemoryCache.get(song.id)

    return produceState(
        initialValue = cached ?: SongExtraMetadata(durationMs = song.durationMs),
        key1 = song.id,
        key2 = song.uri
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
    val sizeBytes = resolveFileSizeBytes(context, song.uri)
    var durationMs = song.durationMs
    var coverImage: ImageBitmap? = null

    val retriever = MediaMetadataRetriever()
    try {
        val localPath = song.uri.path
        if (!localPath.isNullOrBlank() && File(localPath).exists()) {
            retriever.setDataSource(localPath)
        } else {
            retriever.setDataSource(context, song.uri)
        }

        val extractedDuration = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull()
        if (extractedDuration != null && extractedDuration > 0L) {
            durationMs = extractedDuration
        }

        val pictureBytes = retriever.embeddedPicture
        if (pictureBytes != null && pictureBytes.isNotEmpty()) {
            coverImage = decodeSampledBitmap(pictureBytes, maxSidePx = 256)
        }
    } catch (_: Exception) {
        // Если аудиофайл без тегов или нестандартного контейнера — оставляем серое лого SHARY
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }

    return SongExtraMetadata(
        coverBitmap = coverImage,
        durationMs = durationMs,
        sizeBytes = sizeBytes
    )
}

private fun resolveFileSizeBytes(context: Context, uri: Uri): Long {
    val path = uri.path
    if (!path.isNullOrBlank()) {
        val file = File(path)
        if (file.exists() && file.isFile) {
            return file.length()
        }
    }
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
