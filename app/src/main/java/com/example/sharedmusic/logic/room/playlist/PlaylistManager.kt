package com.example.sharedmusic.logic.room.playlist

import com.example.sharedmusic.R
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.room.RoomController
import java.io.File
import java.io.IOException
import java.util.concurrent.CountDownLatch

// Загрузка и скачивание треков комнаты через Supabase + Firebase tracks
class PlaylistManager(
    private val room: RoomController
) {
    fun shareSong(song: Song, onPublished: () -> Unit) {
        val roomCode = room.currentRoomCode
        val uid = room.auth.currentUser?.uid

        if (roomCode == null || uid == null) {
            room.statusMessage = Strings.text(R.string.ui_join_a_room_first)
            return
        }

        if (!room.canShareMusic()) {
            room.statusMessage = Strings.text(R.string.ui_only_admins_can_upload_music)
            return
        }

        if (room.isBusy) return

        room.isBusy = true
        room.progress = 0f
        room.progressText = Strings.text(R.string.ui_preparing_file)
        room.statusMessage = Strings.text(R.string.ui_sending_song)

        // Список uid слушателей на момент отправки (без отправителя)
        val recipientUids = room.connectedDevices
            .map { it.id }
            .filter { it != uid }
            .distinct()

        room.worker.execute {
            var temporaryFile: File? = null

            try {
                val prepared = room.prepareSongFile(song)
                temporaryFile = prepared.first
                val fileName = prepared.second

                check(room.currentRoomCode == roomCode && room.canShareMusic()) { Strings.text(R.string.ui_you_cannot_upload_songs) }
                val uploadResult = room.storage.upload(
                    file = temporaryFile,
                    remoteFileName = fileName
                ) { uploaded, total ->
                    room.reportProgress(Strings.text(R.string.ui_uploading), uploaded, total)
                }

                // Регистрируем передачу на сервере (для автоудаления)
                var transferId = ""
                try {
                    room.mainHandler.post {
                        room.progressText = Strings.text(R.string.ui_registering_transfer)
                    }
                    val reg = room.transferApi.register(
                        roomCode = roomCode,
                        objectPath = uploadResult.objectPath,
                        downloadUrl = uploadResult.downloadUrl,
                        fileName = uploadResult.fileName,
                        songTitle = song.title,
                        senderUid = uid,
                        expectedRecipients = recipientUids,
                        ttlMinutes = 10
                    )
                    transferId = reg.transferId
                } catch (e: Exception) {
                    // Файл уже в Storage — всё равно публикуем в комнату,
                    // cleanup по таймауту подстрахует, если register упал.
                    room.mainHandler.post {
                        room.statusMessage =
                            Strings.text(R.string.ui_file_uploaded_transfer_registration_failed) +
                                    (e.message ?: Strings.text(R.string.ui_error))
                    }
                }

                val data = mapOf(
                    "songId" to song.id,
                    "title" to song.title,
                    "downloadUrl" to uploadResult.downloadUrl,
                    "addedBy" to uid,
                    "fileName" to uploadResult.fileName,
                    "addedAt" to System.currentTimeMillis(),
                    "transferId" to transferId,
                    "objectPath" to uploadResult.objectPath,
                    "order" to room.roomTracks.size
                )

                check(room.currentRoomCode == roomCode && room.canShareMusic()) { Strings.text(R.string.ui_you_cannot_upload_songs) }
                room.database.child("rooms")
                    .child(roomCode)
                    .child("tracks")
                    .child(room.firebaseKey(song.id))
                    .setValue(data)
                    .addOnSuccessListener {
                        room.isBusy = false
                        room.progress = 1f
                        room.progressText = ""
                        val extra = if (recipientUids.isEmpty()) {
                            Strings.text(R.string.ui_no_recipients_yet_file_expires_in_10)
                        } else {
                            Strings.text(R.string.ui_listeners, recipientUids.size)
                        }
                        room.statusMessage = Strings.text(R.string.ui_song_sent, extra)
                        if (room.currentRoomCode == roomCode) onPublished()
                    }
                    .addOnFailureListener { error ->
                        room.isBusy = false
                        room.progressText = ""
                        room.statusMessage =
                            Strings.text(R.string.ui_could_not_save_song, error.message)
                    }
            } catch (e: Exception) {
                room.mainHandler.post {
                    room.isBusy = false
                    room.progressText = ""
                    room.statusMessage =
                        Strings.text(R.string.ui_upload_failed) +
                                (e.message ?: Strings.text(R.string.ui_unknown_error))
                }
            } finally {
                temporaryFile?.delete()
            }
        }
    }


    fun shareSongs(
        songs: List<Song>,
        onFinished: ((Boolean, String) -> Unit)? = null
    ) {
        if (songs.isEmpty()) {
            onFinished?.invoke(true, Strings.text(R.string.ui_nothing_to_send))
            return
        }
        if (!room.canShareMusic()) {
            val msg = Strings.text(R.string.ui_only_admins_can_upload_music)
            room.statusMessage = msg
            onFinished?.invoke(false, msg)
            return
        }
        if (room.isBusy) {
            onFinished?.invoke(false, Strings.text(R.string.ui_another_operation_is_in_progress))
            return
        }

        val roomCode = room.currentRoomCode
        val uid = room.auth.currentUser?.uid
        if (roomCode == null || uid == null) {
            val msg = Strings.text(R.string.ui_join_a_room_first)
            room.statusMessage = msg
            onFinished?.invoke(false, msg)
            return
        }

        room.isBusy = true
        room.statusMessage = Strings.text(R.string.ui_sending_songs, songs.size)

        room.worker.execute {
            var successCount = 0
            var lastError: String? = null
            val baseOrder = room.roomTracks.size

            songs.forEachIndexed { index, song ->
                var temporaryFile: File? = null
                try {
                    room.mainHandler.post {
                        room.progress = 0f
                        room.progressText = Strings.text(R.string.ui_preparing_song, index + 1, songs.size)
                        room.statusMessage = Strings.text(R.string.ui_sending, index + 1, songs.size)
                    }

                    val prepared = room.prepareSongFile(song)
                    temporaryFile = prepared.first
                    val fileName = prepared.second

                    check(room.currentRoomCode == roomCode && room.canShareMusic()) { Strings.text(R.string.ui_you_cannot_upload_songs) }
                    val uploadResult = room.storage.upload(
                        file = temporaryFile,
                        remoteFileName = fileName
                    ) { uploaded, total ->
                        room.reportProgress(
                            Strings.text(R.string.ui_uploading_258, index + 1, songs.size),
                            uploaded,
                            total
                        )
                    }

                    val recipientUids = room.connectedDevices
                        .map { it.id }
                        .filter { it != uid }
                        .distinct()

                    var transferId = ""
                    try {
                        val reg = room.transferApi.register(
                            roomCode = roomCode,
                            objectPath = uploadResult.objectPath,
                            downloadUrl = uploadResult.downloadUrl,
                            fileName = uploadResult.fileName,
                            songTitle = song.title,
                            senderUid = uid,
                            expectedRecipients = recipientUids,
                            ttlMinutes = 10
                        )
                        transferId = reg.transferId
                    } catch (_: Exception) {
                    }

                    val data = mapOf(
                        "songId" to song.id,
                        "title" to song.title,
                        "downloadUrl" to uploadResult.downloadUrl,
                        "addedBy" to uid,
                        "fileName" to uploadResult.fileName,
                        "addedAt" to System.currentTimeMillis(),
                        "transferId" to transferId,
                        "objectPath" to uploadResult.objectPath,
                        "order" to (baseOrder + index)
                    )

                    val latch = java.util.concurrent.CountDownLatch(1)
                    var writeOk = false
                    var writeError: String? = null

                    check(room.currentRoomCode == roomCode && room.canShareMusic()) { Strings.text(R.string.ui_you_cannot_upload_songs) }
                    room.database.child("rooms")
                        .child(roomCode)
                        .child("tracks")
                        .child(room.firebaseKey(song.id))
                        .setValue(data)
                        .addOnSuccessListener {
                            writeOk = true
                            latch.countDown()
                        }
                        .addOnFailureListener { error ->
                            writeError = error.message
                            latch.countDown()
                        }

                    latch.await()
                    if (writeOk) {
                        successCount++
                    } else {
                        lastError = writeError ?: Strings.text(R.string.ui_write_error)
                    }
                } catch (e: Exception) {
                    lastError = e.message ?: Strings.text(R.string.ui_error)
                } finally {
                    temporaryFile?.delete()
                }
            }

            room.mainHandler.post {
                room.isBusy = false
                room.progress = 1f
                room.progressText = ""
                val msg = if (successCount == songs.size) {
                    Strings.text(R.string.ui_songs_sent, successCount)
                } else {
                    Strings.text(R.string.ui_sent_of, successCount, songs.size) +
                            (lastError?.let { Strings.text(R.string.ui_error_262, it) } ?: "")
                }
                room.statusMessage = msg
                onFinished?.invoke(successCount > 0, msg)
            }
        }
    }

    fun missingRoomTracks(localSongs: List<Song>): List<RoomTrack> {
        return room.roomTracks.filter { track ->
            localSongs.none { local ->
                local.id == track.id ||
                        local.title.trim().equals(
                            track.title.trim(),
                            ignoreCase = true
                        )
            }
        }
    }

    fun hasAllRoomTracks(localSongs: List<Song>): Boolean {
        if (room.roomTracks.isEmpty()) return true
        return missingRoomTracks(localSongs).isEmpty()
    }

    fun downloadMissingTracks(
        localSongs: List<Song>,
        onEachReady: (File, RoomTrack) -> Unit,
        onFinished: (Int, Int) -> Unit
    ) {
        val missing = missingRoomTracks(localSongs)
        if (missing.isEmpty()) {
            onFinished(0, 0)
            return
        }
        if (room.isBusy) return

        room.isBusy = true
        room.statusMessage = Strings.text(R.string.ui_downloading_room_library)

        room.worker.execute {
            var ok = 0
            for ((index, track) in missing.withIndex()) {
                try {
                    room.mainHandler.post {
                        room.progress = 0f
                        room.progressText =
                            Strings.text(R.string.ui_downloading, index + 1, missing.size, track.title)
                        room.statusMessage =
                            Strings.text(R.string.ui_downloading_265, index + 1, missing.size)
                    }

                    val directory = File(room.appContext.filesDir, "room_tracks")
                    if (!directory.exists()) directory.mkdirs()

                    val rawTitle = room.safeFilePart(track.title)
                    val baseTitle = rawTitle
                        .substringBeforeLast('.', rawTitle)
                        .ifBlank { "track" }
                    val extension = room.getExtension(track.fileName)
                    var destination = File(directory, "$baseTitle$extension")
                    var n = 2
                    while (destination.exists()) {
                        destination = File(
                            directory,
                            "$baseTitle ($n)$extension"
                        )
                        n++
                    }

                    val downloaded = room.storage.download(
                        downloadUrl = track.downloadUrl,
                        destinationFile = destination
                    ) { d, t ->
                        room.reportProgress(
                            Strings.text(R.string.ui_downloading_266, index + 1, missing.size),
                            d,
                            t
                        )
                    }

                    // confirm transfer if possible
                    val transferId = track.transferId
                    val objectPath = track.objectPath
                    val myUid = room.auth.currentUser?.uid
                    if (myUid != null) {
                        try {
                            if (transferId.isNotBlank()) {
                                room.transferApi.confirm(transferId, myUid)
                            } else if (objectPath.isNotBlank()) {
                                room.transferApi.deleteByPath(objectPath)
                            }
                        } catch (_: Exception) {
                        }
                    }

                    ok++
                    room.mainHandler.post {
                        onEachReady(downloaded, track)
                    }
                } catch (e: Exception) {
                    room.mainHandler.post {
                        room.statusMessage =
                            Strings.text(R.string.ui_error_with, track.title, e.message)
                    }
                }
            }

            room.mainHandler.post {
                room.isBusy = false
                room.progressText = ""
                room.progress = 1f
                room.statusMessage =
                    Strings.text(R.string.ui_downloaded_of_room_tracks, ok, missing.size)
                onFinished(ok, missing.size)
            }
        }
    }

    fun downloadTrack(
        track: RoomTrack,
        onSongReady: (File) -> Unit
    ) {
        if (room.currentRoomCode == null) {
            room.statusMessage = Strings.text(R.string.ui_join_a_room_first)
            return
        }

        if (room.isBusy) return

        room.isBusy = true
        room.progress = 0f
        room.progressText = Strings.text(R.string.ui_preparing_download)
        room.statusMessage = Strings.text(R.string.ui_downloading_song)

        room.worker.execute {
            try {
                val directory = File(
                    room.appContext.filesDir,
                    "room_tracks"
                )

                if (!directory.exists() && !directory.mkdirs()) {
                    throw IOException(
                        Strings.text(R.string.ui_could_not_create_music_folder)
                    )
                }

                val rawTitle = room.safeFilePart(track.title)
                val baseTitle = rawTitle
                    .substringBeforeLast('.', rawTitle)
                    .ifBlank { "track" }

                val extension = room.getExtension(track.fileName)

                var destination = File(
                    directory,
                    "$baseTitle$extension"
                )

                var index = 2

                while (destination.exists()) {
                    destination = File(
                        directory,
                        "$baseTitle ($index)$extension"
                    )
                    index++
                }

                val downloadedFile = room.storage.download(
                    downloadUrl = track.downloadUrl,
                    destinationFile = destination
                ) { downloaded, total ->
                    room.reportProgress(Strings.text(R.string.ui_downloading_272), downloaded, total)
                }

                // Подтверждаем скачивание / удаляем файл с сервера
                val transferId = track.transferId
                val objectPath = track.objectPath
                val myUid = room.auth.currentUser?.uid
                var serverNote = ""

                if (myUid != null) {
                    try {
                        if (transferId.isNotBlank()) {
                            val confirm = room.transferApi.confirm(
                                transferId = transferId,
                                recipientUid = myUid
                            )
                            serverNote = if (confirm.deleted) {
                                Strings.text(R.string.ui_file_removed_from_server)
                            } else {
                                Strings.text(R.string.ui_confirmed, confirm.confirmedCount) +
                                        "${confirm.expectedCount}."
                            }
                        } else if (objectPath.isNotBlank()) {
                            // register не сработал — удаляем по пути
                            room.transferApi.deleteByPath(objectPath)
                            serverNote = Strings.text(R.string.ui_file_removed_from_server_by_path)
                        } else {
                            serverNote =
                                Strings.text(R.string.ui_missing_transfer_id_file_expires_in_about)
                        }
                    } catch (e: Exception) {
                        // Пробуем запасной путь
                        try {
                            if (objectPath.isNotBlank()) {
                                room.transferApi.deleteByPath(
                                    objectPath = objectPath,
                                    transferId = transferId.ifBlank { null }
                                )
                                serverNote =
                                    Strings.text(R.string.ui_file_removed_from_server_using_fallback)
                            } else {
                                serverNote =
                                    Strings.text(R.string.ui_confirmation_failed, e.message)
                            }
                        } catch (e2: Exception) {
                            serverNote =
                                Strings.text(R.string.ui_could_not_remove_file_from_server, e2.message)
                        }
                    }
                }

                room.mainHandler.post {
                    try {
                        onSongReady(downloadedFile)
                        room.progress = 1f
                        room.progressText = ""
                        room.statusMessage = Strings.text(R.string.ui_song_downloaded, serverNote)
                    } catch (e: Exception) {
                        room.statusMessage =
                            Strings.text(R.string.ui_file_downloaded_but_not_added, e.message)
                    } finally {
                        room.isBusy = false
                    }
                }
            } catch (e: Exception) {
                room.mainHandler.post {
                    room.isBusy = false
                    room.progressText = ""
                    room.statusMessage =
                        Strings.text(R.string.ui_download_failed) +
                                (e.message ?: Strings.text(R.string.ui_unknown_error))
                }
            }
        }
    }


}
