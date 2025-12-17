package com.example.modelingagency

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.utils.LanguageManager
import java.util.Locale

class ModelingAgencyApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize ApiClient with application context
        ApiClient.init(this)
        
        // Apply saved language on app startup
        val savedLanguage = LanguageManager.getCurrentLanguage(this)
        LanguageManager.applyLanguage(this, savedLanguage)
    }
    
    override fun attachBaseContext(base: Context) {
        // Apply saved language before creating the application
        val savedLanguage = LanguageManager.getCurrentLanguage(base)
        val context = updateBaseContextLocale(base, savedLanguage)
        super.attachBaseContext(context)
    }
    
    private fun updateBaseContextLocale(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        
        val config = Configuration(context.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            return context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            return context
        }
    }
    
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Ensure language persists across configuration changes
        val savedLanguage = LanguageManager.getCurrentLanguage(this)
        val locale = Locale(savedLanguage)
        Locale.setDefault(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            newConfig.setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            newConfig.locale = locale
        }
    }
}

