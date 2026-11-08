package com.example.sharedmusic.design.navigation

import android.content.Context
import org.json.JSONArray

private const val PREFS_NAME = "shary_ui_favorites"
private const val KEY_FAVORITE_IDS = "favorite_song_ids"
private const val KEY_RECENT_SEARCHES = "recent_search_queries_json"
const val MAX_RECENT_SEARCH_ENTRIES = 8

// Хранилище избранных треков и последних поисковых запросов (до 8 записей в точном порядке)
object FavoriteSongsStore {

    fun loadFavoriteIds(context: Context): List<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getStringSet(KEY_FAVORITE_IDS, emptySet()) ?: emptySet()
        return stored.toList()
    }

    fun saveFavoriteIds(context: Context, ids: Collection<String>) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putStringSet(KEY_FAVORITE_IDS, ids.toSet())
            .apply()
    }

    fun loadRecentSearches(context: Context): List<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_RECENT_SEARCHES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<String>(arr.length())
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty() && item !in result) {
                    result.add(item)
                    if (result.size >= MAX_RECENT_SEARCH_ENTRIES) break
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveRecentSearches(context: Context, entries: List<String>) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = JSONArray()
        entries.take(MAX_RECENT_SEARCH_ENTRIES).forEach { arr.put(it) }
        prefs.edit()
            .putString(KEY_RECENT_SEARCHES, arr.toString())
            .apply()
    }

    fun recordRecentSearch(current: List<String>, rawEntry: String): List<String> {
        val trimmed = rawEntry.trim()
        if (trimmed.isEmpty()) return current
        val deduplicated = current.filterNot { it.equals(trimmed, ignoreCase = true) }
        return (listOf(trimmed) + deduplicated).take(MAX_RECENT_SEARCH_ENTRIES)
    }
}
