package com.example.sharedmusic

import android.app.Application
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.settings.AppSettingsStore

class SharyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Strings.select(this, AppSettingsStore.load(this).language)
    }
}
