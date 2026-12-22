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
