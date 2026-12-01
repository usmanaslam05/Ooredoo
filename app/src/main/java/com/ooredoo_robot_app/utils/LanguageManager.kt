package com.ooredoo_robot_app.utils

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList

object LanguageManager {
    /**
     * Changes the app language ("en" / "ar"); the screen switches language and layout direction (RTL for Arabic).
     *
     * LocaleManager is used directly (minSdk 33): AppCompatDelegate.setApplicationLocales() does nothing
     * when no AppCompatActivity exists, and MainActivity is a ComponentActivity.
     */
    fun changeLanguage(context: Context, languageCode: String) {
        context.getSystemService(LocaleManager::class.java)
            .applicationLocales = LocaleList.forLanguageTags(languageCode)
    }
}
