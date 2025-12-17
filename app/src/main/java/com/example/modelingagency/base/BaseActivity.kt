package com.example.modelingagency.base

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.modelingagency.utils.LanguageManager
import java.util.Locale

/**
 * Base activity that applies the user's selected language to all activities
 */
open class BaseActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Allow screen recording for development/demo purposes
        // Remove this in production if you want to prevent screen recording
        allowScreenRecording()
    }
    
    override fun attachBaseContext(newBase: Context) {
        val languageCode = LanguageManager.getCurrentLanguage(newBase)
        val context = updateBaseContextLocale(newBase, languageCode)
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
        // Apply saved language when configuration changes
        val languageCode = LanguageManager.getCurrentLanguage(this)
        val locale = Locale(languageCode)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            newConfig.setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            newConfig.locale = locale
        }
    }
    
    protected fun allowScreenRecording() {
        // Remove FLAG_SECURE to allow screen recording and screenshots
        // This is useful for development, demos, and testing
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
    }
}


