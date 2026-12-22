package com.example.sharedmusic

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sharedmusic.design.components.SharySettingsContent
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.room.playlist.playableSongs
import com.example.sharedmusic.logic.settings.AppSettingsState
import com.example.sharedmusic.logic.settings.AppSettingsStore
import com.example.sharedmusic.logic.settings.SharyThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoomAndSettingsTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun playlistPrefersExactIdsAndDeduplicatesTitleAliases() {
        val songs = listOf(Song("a", "Mix", Uri.EMPTY), Song("b", "MIX", Uri.EMPTY))
        val queue = listOf(
            RoomTrack("a", "MIX", "", ""),
            RoomTrack("b", "Mix", "", ""),
            RoomTrack("alias", "mix.mp3", "", ""),
            RoomTrack("remote", "Other", "", "")
        )
        assertEquals(songs, queue.playableSongs(songs))
        assertEquals(listOf(songs.first()), queue.playableSongs(songs.take(1)))
    }

    @Test fun languageDefaultsToRussianAndSurvivesReload() {
        val prefs = context.getSharedPreferences("shary_instrumentation_only", Context.MODE_PRIVATE)
        val isolated = object : ContextWrapper(context) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = prefs
        }
        prefs.edit().clear().apply()
        try {
            val fresh = AppSettingsStore.load(isolated)
            assertEquals("ru", fresh.language)
            AppSettingsStore.save(isolated, fresh.copy(language = "en"))
            assertEquals("en", AppSettingsStore.load(isolated).language)
        } finally {
            prefs.edit().clear().apply()
        }
    }

    @Test fun bothEndsOfEqualizerAreReachableOnNarrowScreens() {
        compose.setContent {
            SharyTheme(themeMode = SharyThemeMode.GRAY) {
                Box(Modifier.size(300.dp, 480.dp)) {
                    SharySettingsContent(AppSettingsState(), false, 0, 0L, {}, {}, {})
                }
            }
        }
        // Scroll the settings page vertically before scrolling the nested band row horizontally.
        compose.onNodeWithText(Strings.text(R.string.ui_safe_files_only)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(Strings.text(R.string.ui_bass_boost)).performScrollTo().assertIsDisplayed()
        for (id in listOf(R.string.ui_60_hz, R.string.ui_14_khz)) {
            compose.onNodeWithText(Strings.text(id)).performScrollTo().assertIsDisplayed()
        }
    }

    @Test fun profileShowsInstalledVersion() {
        val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName
            .orEmpty().ifBlank { Strings.text(R.string.ui_unknown) }
        compose.setContent {
            SharyTheme(themeMode = SharyThemeMode.DARK) {
                SharyShellScreen(SharyTab.PROFILE, {}, {}, vibeMotionMultiplier = 0f)
            }
        }
        compose.onNodeWithContentDescription(Strings.text(R.string.ui_about)).performClick()
        compose.onNodeWithText(Strings.text(R.string.ui_shary_nversion, version)).assertIsDisplayed()
        compose.onNodeWithText(Strings.text(R.string.ui_close)).performClick()
    }
}
