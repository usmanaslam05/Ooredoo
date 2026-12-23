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
    /** Called when the app language is changed by the visitor (not by the server), so the agent can be told. */
    var onLanguageChanged: ((String) -> Unit)? = null

    fun changeLanguage(context: Context, languageCode: String, notify: Boolean = true) {
        if (notify) onLanguageChanged?.invoke(languageCode)
        context.getSystemService(LocaleManager::class.java)
            .applicationLocales = LocaleList.forLanguageTags(languageCode)
    }
}
