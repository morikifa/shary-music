package com.example.sharedmusic.design.navigation

import android.content.Context

private const val PREFS_NAME = "shary_ui_favorites"
private const val KEY_FAVORITE_IDS = "favorite_song_ids"

// Хранилище ID понравившихся песен в SharedPreferences (чтобы вкладка с сердечком сохранялась после перезапуска)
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
}
