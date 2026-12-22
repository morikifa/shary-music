package com.example.sharedmusic.logic.settings

import com.example.sharedmusic.R

enum class SharyThemeMode(val storageKey: String, val titleRes: Int) {
    DARK("dark", R.string.ui_dark),
    GRAY("gray", R.string.ui_gray),
    LIGHT("light", R.string.ui_light);

    companion object {
        fun fromKey(key: String?): SharyThemeMode {
            return entries.firstOrNull { it.storageKey == key } ?: GRAY
        }
    }
}
