package com.example.modelingagency.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LanguageManager {
    
    private const val PREFS_NAME = "language_prefs"
    private const val KEY_LANGUAGE = "selected_language"
    
    // Supported languages
    const val ENGLISH = "en"
    const val BENGALI = "bn"
    const val AFRIKAANS = "af"
    const val ZULU = "zu"
    const val XHOSA = "xh"
    const val VENDA = "ve"
    const val FRENCH = "fr"
    const val ITALIAN = "it"
    const val SPANISH = "es"
    
    private val supportedLanguages = mapOf(
        ENGLISH to "English",
        BENGALI to "বাংলা",
        AFRIKAANS to "Afrikaans",
        ZULU to "Isizulu",
        XHOSA to "Isixhosa",
        VENDA to "Tshivenda",
        FRENCH to "Français",
        ITALIAN to "Italiano",
        SPANISH to "Español"
    )
    
    fun getSupportedLanguages(): Map<String, String> = supportedLanguages
    
    fun getCurrentLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, ENGLISH) ?: ENGLISH
    }
    
    fun setLanguage(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
    }
    
    fun applyLanguage(context: Context, languageCode: String) {
        // Save the language preference first
        setLanguage(context, languageCode)
        
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        
        val config = Configuration(context.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
        }
        
        // Update the configuration for the current context
        @Suppress("DEPRECATION")
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
        
        // Force update application context locale
        if (context is android.app.Application) {
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }
    }
    
    fun getLanguageDisplayName(languageCode: String): String {
        return supportedLanguages[languageCode] ?: languageCode
    }
    
    fun isLanguageSupported(languageCode: String): Boolean {
        return supportedLanguages.containsKey(languageCode)
    }
}

