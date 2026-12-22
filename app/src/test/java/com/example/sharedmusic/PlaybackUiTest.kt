package com.example.sharedmusic

import com.example.sharedmusic.logic.library.SongSortMode
import com.example.sharedmusic.logic.library.compareSharySongTitles
import com.example.sharedmusic.logic.library.matchIndex
import com.example.sharedmusic.logic.library.matchesTrack
import com.example.sharedmusic.logic.model.RoomRole
import com.example.sharedmusic.logic.player.seekRotation
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element

class PlaybackUiTest {
    @Test fun literalSearchIgnoresCaseAndSurroundingWhitespace() {
        val tracks = listOf("До [a]*", "Ночь", "NO. 2")
        assertEquals(listOf("До [a]*"), tracks.filter { it.matchesTrack(" [A]* ") })
        assertEquals(tracks, tracks.filter { it.matchesTrack("") })
        assertEquals(emptyList<String>(), tracks.filter { it.matchesTrack("Д*") })
        assertEquals(listOf("Ночь"), tracks.filter { it.matchesTrack("ночЬ") })
    }

    @Test fun profilePrefersExactTitleAndHandlesEmptyLists() {
        val tracks = listOf("Song Remix", "SONG")
        assertEquals(1, tracks.matchIndex("song") { it })
        assertEquals(0, tracks.matchIndex("remix") { it })
        assertEquals(-1, tracks.matchIndex("") { it })
        assertEquals(-1, emptyList<String>().matchIndex("Song") { it })
    }

    @Test fun titlesAreNaturalAndLocaleIndependent() {
        val titles = listOf("10", "Z", "Ж", "ё", "2", "a", "Е", "А", "я", "0")
        assertEquals(listOf("0", "2", "10", "a", "Z", "А", "Е", "ё", "Ж", "я"),
            titles.sortedWith(::compareSharySongTitles))
        assertEquals(0, compareSharySongTitles("Ёж", "ёж"))
    }

    @Test fun oldSortModesRecoverToTheTwoAvailableOptions() {
        assertEquals(2, SongSortMode.entries.size)
        assertEquals(SongSortMode.DATE_DESC, SongSortMode.fromNameOr("SIZE_DESC"))
        assertEquals(SongSortMode.TITLE_ASC, SongSortMode.fromNameOr("TITLE_DESC"))
        assertEquals(SongSortMode.Default, SongSortMode.Default.nextSafe().nextSafe())
    }

    @Test fun onlyAdminsCanUploadUnlessExplicitlyEnabled() {
        for (role in RoomRole.entries) {
            assertEquals(role != RoomRole.MEMBER, role.canUpload(false))
            assertTrue(role.canUpload(true))
        }
    }

    @Test fun tapAndDragHaveTheSameAngularScale() {
        assertEquals(360f, seekRotation(0f, 1f), 0.001f)
        assertEquals(-180f, seekRotation(.75f, .25f), 0.001f)
        assertEquals(90f, seekRotation(0f, .25f), 0.001f)
        assertEquals(0f, seekRotation(.5f, .5f), 0.001f)
        assertEquals(360f, seekRotation(-.1f, 1.5f), 0.001f)
    }

    @Test fun englishAndRussianFormatArgumentsAgree() {
        fun read(folder: String): Map<String, String> {
            val xml = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(File("src/main/res/$folder/strings.xml")).getElementsByTagName("string")
            return (0 until xml.length).associate {
                val node = xml.item(it) as Element
                node.getAttribute("name") to node.textContent
            }
        }
        val ru = read("values")
        val en = read("values-en")
        assertEquals(ru.keys, en.keys)
        for ((key, value) in en) {
            assertFalse(key, Regex("[А-Яа-яЁё]").containsMatchIn(value) && key != "russian")
            assertEquals(key, ru.getValue(key).count { it == '%' }, value.count { it == '%' })
            for (text in listOf(value, ru.getValue(key))) {
                val args = when {
                    text.contains("02d") -> arrayOf(1, 20)
                    text.contains(Regex("%[^ ]*f")) -> arrayOf(12.5)
                    else -> arrayOf("1", "2", "3")
                }
                assertFalse(key, String.format(Locale.ROOT, text, *args).contains("${'$'}{"))
            }
        }
    }
}
