package com.example.sharedmusic

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sharedmusic.design.components.SharyRoomMiddleContent
import com.example.sharedmusic.design.components.SharyRoomPersonalSettingsDialog
import com.example.sharedmusic.design.components.SharySettingsContent
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.core.FirebaseConfig
import com.example.sharedmusic.logic.model.RoomRole
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.room.RoomExtendedController
import com.example.sharedmusic.logic.room.playlist.localCopy
import com.example.sharedmusic.logic.room.playlist.skipTarget
import com.example.sharedmusic.logic.settings.AppSettingsState
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PlaybackRegressionTest {
    @get:Rule val compose = createComposeRule()
    private val queue = listOf("First", "Second", "Third").map { RoomTrack(it, it, "", "") }
    private val songs = queue.map { Song(it.id, it.title, Uri.EMPTY) }

    @Test fun roomSkipsWrapIncludingUncachedAndAliasedFiles() {
        val alias = Song("imported", "FIRST.mp3", Uri.EMPTY)
        assertEquals(queue.last(), queue.skipTarget(alias, backwards = true, shuffle = false))
        val uncached = queue.skipTarget(alias, backwards = false, shuffle = false)
        assertEquals(queue[1], uncached)
        assertNull(uncached?.localCopy(listOf(alias)))
        assertEquals(queue.first(), queue.skipTarget(songs.last(), false, false))
        assertNull(emptyList<RoomTrack>().skipTarget(null, true, false))
        repeat(20) { assertNotEquals(queue.first(), queue.skipTarget(alias, false, true)) }
    }

    @Test fun roomControlsWorkThroughSearchAndNormalLayouts() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        FirebaseApp.initializeApp(context)
        val database = FirebaseDatabase.getInstance(FirebaseConfig.DATABASE_URL)
        database.goOffline()
        val room = RoomController(context)
        val steps = MutableSharedFlow<Int>(extraBufferCapacity = 16)
        var shuffle by mutableStateOf(false)
        val position = MutableStateFlow(45_000L)
        val duration = MutableStateFlow(120_000L)
        try {
            room.currentRoomCode = "TEST00"
            room.roomTracks.addAll(queue.mapIndexed { i, track -> track.copy(addedAt = i.toLong()) })
            room.myRole = RoomRole.ADMIN
            compose.setContent {
                val extended = remember { RoomExtendedController(room) }
                SharyTheme {
                    SharyShellScreen(
                        SharyTab.ROOM, {}, {}, activeRoomCode = "TEST00", showRoomTransport = true,
                        onPreviousClick = { steps.tryEmit(-1) }, onNextClick = { steps.tryEmit(1) },
                        isShuffleEnabled = shuffle, onShuffleClick = { shuffle = !shuffle },
                        vibeMotionMultiplier = 0f,
                        roomMiddleContent = {
                            SharyRoomMiddleContent(
                                room, extended, songs, songs, songs.first().id, emptySet(), false,
                                position, duration, { fail("Browsing started playback") },
                                { _, _ -> fail("Browsing downloaded a song") },
                                { fail("Browsing shared a song") }, {}, { _, _ -> },
                                { _, _ -> }, { _, _ -> }, {}, {}, autoDownloadRoomTracks = false,
                                roomSteps = steps
                            )
                        }
                    )
                }
            }
            fun tap(id: Int) = compose.onNodeWithContentDescription(Strings.text(id))
                .performTouchInput { click(center) }
            val title = compose.onNodeWithTag("roomTrackTitle")
            title.assertTextEquals("First")
            tap(R.string.action_previous)
            title.assertTextEquals("Third")
            tap(R.string.action_next)
            title.assertTextEquals("First")
            compose.onNodeWithContentDescription(Strings.text(R.string.action_search))
                .performScrollTo().performClick()
            compose.onNodeWithText(Strings.text(R.string.action_sort_date_desc)).assertDoesNotExist()
            // The search pager is ordered newest first, the vertical pager uses room order.
            tap(R.string.action_next)
            title.assertTextEquals("Third")
            tap(R.string.action_previous)
            title.assertTextEquals("First")
            val pager = compose.onNodeWithTag("roomSearchPager")
            pager.performScrollTo().performScrollToIndex(1)
            title.assertTextEquals("Second")
            tap(R.string.action_next)
            title.assertTextEquals("First")
            compose.onNodeWithContentDescription(Strings.text(R.string.action_shuffle))
                .performTouchInput { click(center) }.assertIsSelected()
            compose.runOnIdle { assertTrue("Shuffle from the bottom bar", shuffle) }
            tap(R.string.action_previous)
            title.assertTextEquals("Second")
            val add = compose.onNodeWithContentDescription(Strings.text(R.string.action_add_songs))
            val buttonCenter = add.performScrollTo().fetchSemanticsNode().boundsInRoot.center.x
            val titleEnd = title.fetchSemanticsNode().boundsInRoot.right
            val rightEdge = pager.fetchSemanticsNode().boundsInRoot.right
            assertEquals((titleEnd + rightEdge) / 2f, buttonCenter, 2f)
            compose.onNodeWithContentDescription(Strings.text(R.string.ui_remove_song_from_my_library)).assertExists()
        } finally {
            compose.runOnUiThread {
                room.currentRoomCode = null
                room.dispose()
            }
            database.goOnline()
        }
    }

    @Test fun scrollEqualizerAsOnePanel() {
        compose.setContent {
            SharyTheme {
                Box(Modifier.size(300.dp, 480.dp)) {
                    SharySettingsContent(AppSettingsState(), false, 298, 0L, {}, {}, {})
                }
            }
        }
        fun label(id: Int) = compose.onNodeWithText(Strings.text(id))
        label(R.string.ui_bass_boost).performScrollTo()
        label(R.string.ui_60_hz).assertIsDisplayed()
        label(R.string.ui_electronic).performScrollTo()
        label(R.string.ui_14_khz).assertIsDisplayed()
        label(R.string.ui_60_hz).performScrollTo()
        label(R.string.ui_flat).assertIsDisplayed()
        label(R.string.ui_sleep_timer).performScrollTo().assertIsDisplayed()
    }

    @Test fun personalSettingsLastOptionAndDoneAreReachable() {
        compose.setContent {
            SharyTheme { SharyRoomPersonalSettingsDialog(AppSettingsState(), true, {}, {}) }
        }
        compose.onNodeWithText(Strings.text(R.string.ui_sync_with_admin)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(Strings.text(R.string.ui_done)).assertIsDisplayed()
    }
}
