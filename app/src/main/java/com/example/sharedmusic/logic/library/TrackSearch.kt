package com.example.sharedmusic.logic.library

import com.example.sharedmusic.R

// Сортировка музыки: только «по дате добавления» (сначала новые) и «по алфавиту»
// (по классике: сначала цифры, потом буквы). Переключение идёт тапом по значку.
enum class SongSortMode(val labelResId: Int) {
    DATE_DESC(R.string.action_sort_date_desc),
    TITLE_ASC(R.string.action_sort_title_asc);

    fun next(): SongSortMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    // Безопасный переход к следующему режиму даже для устаревшего/неизвестного значения
    fun nextSafe(): SongSortMode {
        val all = entries
        val index = all.indexOfFirst { it == this }
        return if (index < 0) Default else all[(index + 1) % all.size]
    }

    companion object {
        // По умолчанию музыка идёт от даты добавления (сначала новые)
        val Default: SongSortMode = DATE_DESC

        // Восстановление сохранённого имени режима после обновлений приложения:
        // неизвестные старые значения мягко приводятся к допустимым.
        fun fromNameOr(name: String?): SongSortMode {
            val found = entries.firstOrNull { it.name == name }
            if (found != null) return found
            return when (name) {
                "DATE_ASC" -> DATE_DESC
                "TITLE_DESC" -> TITLE_ASC
                else -> Default
            }
        }
    }
}

private fun rank(ch: Char) = when {
    ch in '0'..'9' -> 0
    ch.isLetter() -> 1
    else -> 2
}

// Compare digit runs without parsing them into a fixed-width number. Ё follows Е.
internal fun compareSharySongTitles(first: String, second: String): Int {
    val a = first.trim()
    val b = second.trim()
    var i = 0
    var j = 0
    while (i < a.length && j < b.length) {
        val x = a[i].lowercaseChar()
        val y = b[j].lowercaseChar()
        val order = rank(x).compareTo(rank(y))
        if (order != 0) return order
        if (rank(x) == 0) {
            val startA = i
            val startB = j
            while (i < a.length && a[i] in '0'..'9') i++
            while (j < b.length && b[j] in '0'..'9') j++
            val left = a.substring(startA, i).trimStart('0')
            val right = b.substring(startB, j).trimStart('0')
            val diff = if (left.length == right.length) left.compareTo(right) else left.length.compareTo(right.length)
            if (diff != 0) return diff
        } else {
            fun letterKey(c: Char) = if (c == 'ё') 'е'.code * 2 + 1 else c.code * 2
            if (x != y) return letterKey(x).compareTo(letterKey(y))
            i++
            j++
        }
    }
    return (a.length - i).compareTo(b.length - j)
}

internal fun String.matchesTrack(query: String) = contains(query.trim(), ignoreCase = true)

internal fun <T> List<T>.matchIndex(query: String, title: (T) -> String): Int {
    if (query.isBlank()) return -1
    val exact = indexOfFirst { title(it).trim().equals(query.trim(), ignoreCase = true) }
    return if (exact >= 0) exact else indexOfFirst { title(it).matchesTrack(query) }
}
