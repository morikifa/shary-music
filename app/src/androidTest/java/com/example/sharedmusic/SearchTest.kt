package com.example.sharedmusic

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.sharedmusic.design.components.SharyLibraryContent
import com.example.sharedmusic.design.theme.SharyTheme
import org.junit.Rule
import org.junit.Test

class SearchTest {
    @get:Rule val compose = createComposeRule()

    @Test fun repeatSearchOnEmptyLibrary() {
        val open = mutableStateOf(false)
        compose.setContent {
            var query by remember { mutableStateOf("") }
            SharyTheme {
                SharyLibraryContent(emptyList(), null, emptySet(), open.value, query,
                    { query = it }, listOf("![]", "поиск"), {}, {}, {}, {}, {}, {}, {})
            }
        }
        repeat(3) {
            compose.runOnIdle { open.value = true }
            compose.onNode(hasSetTextAction()).performTextReplacement("[]?!*")
            compose.onNode(hasSetTextAction()).assertTextContains("[]?!*")
            compose.onNode(hasSetTextAction()).performTextClearance()
            compose.runOnIdle { open.value = false }
            compose.onNode(hasSetTextAction()).assertDoesNotExist()
        }
    }
}
