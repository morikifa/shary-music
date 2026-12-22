package com.example.sharedmusic

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.components.*
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.core.FirebaseConfig
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.room.RoomExtendedController
import com.example.sharedmusic.logic.settings.SharyThemeMode
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PlayerInteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun tapThenDragTimeline() {
        val position = MutableStateFlow(0L)
        val duration = MutableStateFlow(100_000L)
        lateinit var motion: VinylMotion
        compose.setContent {
            SharyTheme {
                motion = rememberVinylMotion("test")
                PlayerTimelineSection(
                    position, duration, null, true, 0L,
                    { motion.degrees.floatValue += it }, motion::tap, { position.value = it }
                )
            }
        }
        val bar = compose.onNodeWithContentDescription(Strings.text(R.string.player_timeline_description))
        bar.performTouchInput { click(Offset(width * .75f, centerY)) }
        compose.mainClock.advanceTimeBy(350L)
        compose.runOnIdle {
            assertEquals(75_000L, position.value)
            assertEquals(270f, motion.degrees.floatValue, .1f)
        }
        bar.performTouchInput { swipe(Offset(width * .75f, centerY), Offset(width * .25f, centerY), 300L) }
        compose.runOnIdle {
            assertTrue(position.value in 24_900L..25_100L)
            assertEquals(90f, motion.degrees.floatValue, 1f)
        }
    }

    @Test fun roomDiscAndSeekThumbClearOtherControls() {
        val density = Density(1f)
        for (width in listOf(256f, 296f, 344f, 400f, 640f)) {
            for (height in listOf(305f, 345f, 385f, 520f, 800f)) {
                for (count in 2..4) {
                    val v = density.roomVinylGeometry(width, height, count)
                    val reach = (v.radius + v.arcGap) * kotlin.math.sin(Math.toRadians(v.halfSweep.toDouble())).toFloat()
                    assertTrue(v.centerY - v.radius > 0f)
                    assertTrue(v.centerY - reach > 12.5f)
                    assertTrue(v.centerY + reach + 12.5f < height - 54f)
                    assertTrue(v.centerX + v.radius + v.arcGap + 12.5f < width - 103f)
                    val x = (width - 16f - count * 42f - (count - 1) * 18f - v.centerX).coerceAtLeast(0f)
                    assertTrue(kotlin.math.hypot(x, height - 54f - v.centerY) > v.radius)
                }
            }
        }
        assertTrue(density.roomVinylGeometry(344f, 385f, 3).radius > 385f * .43f - 9f)
    }

    @Test fun tapTopOfArc() {
        var target = 0L
        lateinit var motion: VinylMotion
        compose.setContent {
            SharyTheme(themeMode = SharyThemeMode.DARK) {
                motion = rememberVinylMotion("arc")
                RoomHalfVinylWithArcScrubber(
                    "arc", null, false, true, 100_000L, 0f, motion, 1f,
                    125f, 145f, 90f, 100f, {}, { target = it },
                    Modifier.size(250.dp).testTag("arc")
                )
            }
        }
        compose.onNodeWithTag("arc").performTouchInput { click(Offset(125f, 45f)) }
        compose.mainClock.advanceTimeBy(350L)
        compose.runOnIdle {
            assertEquals(50_000L, target)
            assertEquals(180f, motion.degrees.floatValue, .1f)
        }
    }

    @Test fun offlineRoomSearchAndUploadVisibility() {
        lateinit var room: RoomController
        val songs = listOf(Song("a", "Test [1]", Uri.EMPTY), Song("b", "Трек", Uri.EMPTY))
        val position = MutableStateFlow(0L)
        val duration = MutableStateFlow(100_000L)
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        FirebaseApp.initializeApp(context)
        val database = FirebaseDatabase.getInstance(FirebaseConfig.DATABASE_URL)
        database.goOffline()
        try {
            compose.setContent {
                val app = LocalContext.current
                room = remember {
                    RoomController(app).apply {
                        currentRoomCode = "TEST00"
                        songs.forEach { roomTracks.add(RoomTrack(it.id, it.title, "", "")) }
                    }
                }
                val extended = remember { RoomExtendedController(room) }
                SharyTheme(themeMode = SharyThemeMode.GRAY) {
                    Box(Modifier.size(310.dp, 438.dp)) {
                        SharyRoomMiddleContent(
                            room, extended, songs, songs, "a", emptySet(), false,
                            position, duration, {}, { _, _ -> }, {}, {}, { _, _ -> }, { _, _ -> },
                            { _, _ -> }, {}, {}, autoDownloadRoomTracks = false
                        )
                    }
                }
            }
            val upload = compose.onNodeWithContentDescription(Strings.text(R.string.action_add_songs))
            upload.assertDoesNotExist()
            compose.runOnIdle { room.participantsCanUploadSongs = true }
            upload.assertIsDisplayed()
            compose.runOnIdle { room.participantsCanUploadSongs = false }
            upload.assertDoesNotExist()
            compose.onNodeWithContentDescription(Strings.text(R.string.action_search)).performClick()
            compose.onNode(hasSetTextAction()).performTextReplacement("ТРЕ")
            compose.onNodeWithTag("roomTrackTitle").assertTextEquals("Трек").assertIsDisplayed()
            compose.onNode(hasSetTextAction()).performTextReplacement("[]?")
            compose.onNodeWithText(Strings.text(R.string.ui_no_results)).assertIsDisplayed()
            compose.onNode(hasSetTextAction()).performTextClearance()
            compose.onNodeWithContentDescription(Strings.text(R.string.action_open_room_chat)).assertIsDisplayed()
        } finally {
            compose.runOnUiThread {
                room.currentRoomCode = null
                room.dispose()
            }
            database.goOnline()
        }
    }
}
