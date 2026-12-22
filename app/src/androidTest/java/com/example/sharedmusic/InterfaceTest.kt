package com.example.sharedmusic

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.components.SharyProfileContent
import com.example.sharedmusic.design.components.SharySettingsContent
import com.example.sharedmusic.design.navigation.SharyTab
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.profile.LocalUserProfile
import com.example.sharedmusic.logic.settings.AppSettingsState
import com.example.sharedmusic.logic.settings.SharyThemeMode
import org.junit.Rule
import org.junit.Test

class InterfaceTest {
    @get:Rule val compose = createComposeRule()
    private val songs = listOf(Song("a", "Mix [1] long", Uri.EMPTY), Song("b", "Mix [1]", Uri.EMPTY))

    @Test fun toggleMainSearchAndSwitchTabs() {
        compose.setContent {
            var tab by remember { mutableStateOf(SharyTab.LIBRARY) }
            var search by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            SharyTheme {
                SharyShellScreen(
                    selectedTab = tab,
                    onTabSelect = { tab = it; search = false; query = "" },
                    isSearchActive = search,
                    searchQuery = query,
                    onSearchQueryChange = { query = it },
                    onTopSearchClick = { search = !search },
                    onAddSongsClick = {},
                    vibeMotionMultiplier = 0f,
                    songs = songs + songs
                )
            }
        }
        repeat(2) {
            compose.onNodeWithContentDescription(Strings.text(R.string.action_search)).performClick()
            compose.onNode(hasSetTextAction()).performTextReplacement("[1] LONG")
            compose.onNodeWithText(songs.first().title).assertExists()
            compose.onNodeWithText(songs.last().title).assertDoesNotExist()
            compose.onNodeWithContentDescription(Strings.text(R.string.nav_settings)).performClick()
            compose.onNodeWithContentDescription(Strings.text(R.string.nav_library)).performClick()
            compose.onNode(hasSetTextAction()).assertDoesNotExist()
        }
    }

    @Test fun profileJumpsToExactMatch() {
        compose.setContent {
            SharyTheme(themeMode = SharyThemeMode.DARK) {
                SharyProfileContent(LocalUserProfile(), SharyThemeMode.DARK, songs, null, false,
                    {}, {}, {}, {}, {})
            }
        }
        compose.onAllNodes(hasSetTextAction())[1].performScrollTo().performTextReplacement("mix [1]")
        compose.onNodeWithText("2 / 2").assertExists()
        compose.onAllNodes(hasSetTextAction())[1].performTextClearance()
        compose.onNodeWithText("2 / 2").assertExists()
    }

    @Test fun switchLanguageOnNarrowScreen() {
        compose.setContent {
            val context = LocalContext.current
            var settings by remember { mutableStateOf(AppSettingsState()) }
            SharyTheme(themeMode = SharyThemeMode.LIGHT) {
                Box(Modifier.size(300.dp, 480.dp)) {
                    SharySettingsContent(settings, false, 0, 0L, {
                        settings = it
                        Strings.select(context, it.language)
                    }, {}, {})
                }
            }
        }
        compose.onNodeWithText("English").performClick()
        compose.onNodeWithText("Interface language").assertIsDisplayed()
        compose.onNodeWithText("File transfer and security").assertExists()
        compose.onNodeWithText("Русский").performClick()
        compose.onNodeWithText("Язык интерфейса").assertIsDisplayed()
    }
}
