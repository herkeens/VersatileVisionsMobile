package com.example.modelingagency.auth

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricAuthManager(
    private val context: Context,
    private val activity: FragmentActivity
) {
    
    private var biometricPrompt: BiometricPrompt? = null
    private var onSuccessCallback: (() -> Unit)? = null
    private var onErrorCallback: ((String) -> Unit)? = null
    
    enum class BiometricType {
        FINGERPRINT,
        FACE_ID,
        MULTIPLE,
        NONE
    }
    
    fun getBiometricType(): BiometricType {
        val biometricManager = BiometricManager.from(context)
        
        val canUseWeak = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
        val canUseStrong = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
        
        return when {
            canUseStrong && canUseWeak -> BiometricType.MULTIPLE
            canUseStrong -> BiometricType.FACE_ID
            canUseWeak -> BiometricType.FINGERPRINT
            else -> BiometricType.NONE
        }
    }
    
    fun isBiometricAvailable(): Boolean {
        return getBiometricType() != BiometricType.NONE
    }
    
    fun getBiometricDisplayName(): String {
        return when (getBiometricType()) {
            BiometricType.FINGERPRINT -> "Fingerprint"
            BiometricType.FACE_ID -> "Face ID"
            BiometricType.MULTIPLE -> "Biometric"
            BiometricType.NONE -> "Biometric"
        }
    }
    
    fun getBiometricDescription(): String {
        return when (getBiometricType()) {
            BiometricType.FINGERPRINT -> "Use your fingerprint to authenticate"
            BiometricType.FACE_ID -> "Use Face ID to authenticate"
            BiometricType.MULTIPLE -> "Use your fingerprint or Face ID to authenticate"
            BiometricType.NONE -> "Biometric authentication is not available"
        }
    }
    
    fun authenticate(
        title: String = "Biometric Authentication",
        subtitle: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isBiometricAvailable()) {
            onError("Biometric authentication is not available")
            return
        }
        
        onSuccessCallback = onSuccess
        onErrorCallback = onError
        
        val executor = ContextCompat.getMainExecutor(context)
        
        biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccessCallback?.invoke()
                }
                
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    val errorMessage = when (errorCode) {
                        BiometricPrompt.ERROR_USER_CANCELED -> "Authentication cancelled"
                        BiometricPrompt.ERROR_LOCKOUT -> "Too many failed attempts. Try again later"
                        BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> "Biometric authentication is permanently locked"
                        BiometricPrompt.ERROR_NO_BIOMETRICS -> "No biometric data enrolled"
                        BiometricPrompt.ERROR_HW_UNAVAILABLE -> "Biometric hardware is unavailable"
                        BiometricPrompt.ERROR_UNABLE_TO_PROCESS -> "Unable to process biometric data"
                        else -> errString.toString()
                    }
                    onErrorCallback?.invoke(errorMessage)
                }
                
                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onErrorCallback?.invoke("Authentication failed. Please try again.")
                }
            }
        )
        
        // Determine which authenticators to allow based on available biometric types
        val allowedAuthenticators = when (getBiometricType()) {
            BiometricType.FACE_ID -> BiometricManager.Authenticators.BIOMETRIC_STRONG
            BiometricType.FINGERPRINT -> BiometricManager.Authenticators.BIOMETRIC_WEAK
            BiometricType.MULTIPLE -> BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.BIOMETRIC_STRONG
            BiometricType.NONE -> BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
        
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle ?: getBiometricDescription())
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(allowedAuthenticators)
            .build()
        
        biometricPrompt?.authenticate(promptInfo)
    }
    
    fun cancelAuthentication() {
        biometricPrompt?.cancelAuthentication()
    }
}
