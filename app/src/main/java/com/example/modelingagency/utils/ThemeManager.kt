package com.example.modelingagency.utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class ThemeManager private constructor() {
    
    companion object {
        private const val PREFS_NAME = "theme_prefs"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        
        @Volatile
        private var INSTANCE: ThemeManager? = null
        
        fun getInstance(): ThemeManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemeManager().also { INSTANCE = it }
            }
        }
    }
    
    private var prefs: SharedPreferences? = null
    
    fun initialize(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        applySavedTheme()
    }
    
    fun isDarkModeEnabled(): Boolean {
        return prefs?.getBoolean(KEY_DARK_MODE, false) ?: false
    }
    
    fun setDarkMode(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_DARK_MODE, enabled)?.apply()
        applyTheme()
    }
    
    private fun applySavedTheme() {
        val isDarkMode = isDarkModeEnabled()
        applyTheme(isDarkMode)
    }
    
    private fun applyTheme(isDarkMode: Boolean = isDarkModeEnabled()) {
        val mode = if (isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
    
    fun applyThemeToActivity(activity: Activity) {
        val isDarkMode = isDarkModeEnabled()
        val mode = if (isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
        activity.recreate()
    }
}


