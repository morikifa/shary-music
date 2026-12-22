package com.example.sharedmusic.design.room

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.example.sharedmusic.logic.profile.LocalUserProfile
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.room.RoomExtendedController

@Composable
fun rememberRoomExtendedController(
    roomController: RoomController,
    localProfile: LocalUserProfile,
    onForcedExit: (String) -> Unit = {}
): RoomExtendedController {
    val ext = remember(roomController) { RoomExtendedController(roomController) }
    val roomCode = roomController.currentRoomCode
    val latestOnForcedExit by rememberUpdatedState(onForcedExit)

    LaunchedEffect(roomCode) {
        if (roomCode != null) {
            ext.attachToRoom(
                code = roomCode,
                localProfile = localProfile,
                onForcedExit = { msg -> latestOnForcedExit(msg) }
            )
        } else {
            ext.detachExtendedListeners()
        }
    }

    LaunchedEffect(roomCode, localProfile.displayName, localProfile.avatarBase64) {
        if (roomCode != null) {
            ext.publishOwnProfile(localProfile)
        }
    }

    DisposableEffect(ext) {
        onDispose {
            ext.detachExtendedListeners()
        }
    }

    return ext
}
