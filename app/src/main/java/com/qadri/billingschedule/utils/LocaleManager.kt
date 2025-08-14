package com.qadri.billingschedule.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LocaleManager {
    fun setLocale(context: Context, language: String): ContextWrapper {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
        } else {
            config.locale = locale
        }

        val newContext = context.createConfigurationContext(config)
        return ContextWrapper(newContext)
    }

    fun getSavedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        return prefs.getString("language", "en") ?: "en"
    }

    fun saveLanguage(context: Context, language: String) {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        prefs.edit().putString("language", language).apply()
    }

    fun setLanguageAndRestart(context: Context, languageCode: String) {
        saveLanguage(context, languageCode)
        setLocale(context, languageCode)

        val activity = context as? Activity
        activity?.recreate() // Restart activity agar UI refresh dengan bahasa baru
    }
}
