package com.example.sharedmusic

import android.content.ComponentName
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sharedmusic.design.screens.SharyLaunchHost
import com.example.sharedmusic.design.screens.launchBarGrowth
import com.example.sharedmusic.logic.settings.SharyThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class SharyLaunchTest {
    @get:Rule val compose = createComposeRule()

    @Test fun launcherUsesSharyNameAndMark() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = context.packageManager
        val activity = pm.getActivityInfo(ComponentName(context, MainActivity::class.java), 0)
        assertEquals("Shary", activity.loadLabel(pm).toString())
        assertEquals("Shary", activity.applicationInfo.loadLabel(pm).toString())
        org.junit.Assert.assertTrue(activity.iconResource in listOf(R.mipmap.ic_shary_launcher, R.mipmap.ic_shary_launcher_round))
        assertNotNull(context.getDrawable(R.mipmap.ic_shary_launcher))
        assertNotNull(context.getDrawable(R.mipmap.ic_shary_launcher_round))
    }

    @Test fun bothTipsStartTogetherAndMeetInTheMiddle() {
        fun growingAt(ms: Float) = (0..20).filter { launchBarGrowth(it, ms) > 0f }
        assertEquals(listOf(0, 20), growingAt(40f))
        assertEquals(listOf(0, 2, 18, 20), growingAt(120f))
        assertEquals(listOf(9), (0..20).toList() - growingAt(790f).toSet())
        for (bar in 0..20) assertEquals(1f, launchBarGrowth(bar, 1120f), 0.001f)
    }

    @Test fun launchRevealsTheAlreadyMountedScreenOnlyOnce() {
        compose.mainClock.autoAdvance = false
        var mounts = 0
        compose.setContent {
            SharyLaunchHost(true, SharyThemeMode.DARK, 1f) {
                DisposableEffect(Unit) {
                    mounts++
                    onDispose {}
                }
                Text("Library")
            }
        }
        compose.mainClock.advanceTimeBy(600)
        compose.onNodeWithContentDescription("Shary").assertIsDisplayed()
        compose.onNodeWithText("Library").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, mounts) }
        compose.mainClock.advanceTimeBy(1100)
        compose.onNodeWithContentDescription("Shary").assertDoesNotExist()
        compose.onNodeWithText("Library").assertIsDisplayed()
        compose.runOnIdle { assertEquals(1, mounts) }
    }

    @Test fun tapSkipsIntro() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SharyLaunchHost(true, SharyThemeMode.GRAY, 0f) { Text("Library") }
        }
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithContentDescription("Shary").performClick()
        compose.mainClock.advanceTimeBy(50)
        compose.onNodeWithText("Library").assertIsDisplayed()
        compose.onNodeWithContentDescription("Shary").assertDoesNotExist()
    }

    @Test fun restoringActivitySkipsIntro() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SharyLaunchHost(false, SharyThemeMode.LIGHT, 1f) { Text("Library") }
        }
        compose.onNodeWithContentDescription("Shary").assertDoesNotExist()
        compose.onNodeWithText("Library").assertIsDisplayed()
    }
}
