package com.example.sharedmusic.logic.room.playlist

import com.example.sharedmusic.logic.library.SongDuplicateGuard.normalizeSongTitle
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song

/** Prefer the exact file. Title matching is for tracks imported independently by another member. */
internal fun List<RoomTrack>.playableSongs(local: List<Song>): List<Song> {
    val byId = local.associateBy { it.id }
    val byTitle = local.associateBy { normalizeSongTitle(it.title) }
    return mapNotNull { track ->
        byId[track.id] ?: normalizeSongTitle(track.title).takeIf { it.isNotEmpty() }?.let(byTitle::get)
    }.distinctBy { it.id }
}

internal fun RoomTrack.localCopy(songs: List<Song>): Song? {
    songs.firstOrNull { it.id == id }?.let { return it }
    val name = normalizeSongTitle(title)
    return if (name.isEmpty()) null else songs.firstOrNull { normalizeSongTitle(it.title) == name }
}

/** Navigate the shared queue, including tracks which still need to be downloaded. */
internal fun List<RoomTrack>.skipTarget(
    current: Song?,
    backwards: Boolean,
    shuffle: Boolean
): RoomTrack? {
    if (isEmpty()) return null
    var index = indexOfFirst { it.id == current?.id }
    if (index < 0 && current != null) {
        val title = normalizeSongTitle(current.title)
        index = indexOfFirst { title.isNotEmpty() && normalizeSongTitle(it.title) == title }
    }
    if (shuffle && !backwards && size > 1) {
        return if (index < 0) random() else get((index + kotlin.random.Random.nextInt(1, size)) % size)
    }
    if (index < 0) return if (backwards) last() else first()
    return get((index + if (backwards) size - 1 else 1) % size)
}
