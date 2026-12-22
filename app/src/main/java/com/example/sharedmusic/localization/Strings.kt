package com.example.sharedmusic.localization

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** The same explicitly selected locale is used by Compose and background transfer callbacks. */
object Strings {
    private var resources by mutableStateOf<Resources?>(null)

    val locale: Locale get() = checkNotNull(resources).configuration.locales[0]

    fun select(context: Context, language: String) {
        val app = context.applicationContext
        val locale = Locale.forLanguageTag(if (language == "en") "en" else "ru")
        val config = Configuration(app.resources.configuration).apply { setLocale(locale) }
        resources = app.createConfigurationContext(config).resources
    }

    fun text(@StringRes id: Int, vararg args: Any?): String {
        val res = checkNotNull(resources)
        return if (args.isEmpty()) res.getString(id) else res.getString(id, *args)
    }
}
