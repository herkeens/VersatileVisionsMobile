package com.example.modelingagency.settings

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.modelingagency.R
import com.example.modelingagency.MainActivity
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.auth.LoginActivity
import com.example.modelingagency.data.model.User
import com.example.modelingagency.data.repository.UserRepository
import com.example.modelingagency.utils.ThemeManager
import com.example.modelingagency.utils.LanguageManager
import com.example.modelingagency.dialog.LanguageSelectionDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserSettingsActivity : com.example.modelingagency.base.BaseActivity() {
    
    // UI Components
    private lateinit var toolbar: Toolbar
    private lateinit var nameEditText: EditText
    private lateinit var emailTextView: TextView
    private lateinit var phoneEditText: EditText
    private lateinit var locationEditText: EditText
    private lateinit var bioEditText: EditText
    private lateinit var saveProfileButton: Button
    private lateinit var pushNotificationsSwitch: Switch
    private lateinit var darkModeSwitch: Switch
    private lateinit var profileVisibilitySpinner: Spinner
    private lateinit var logoutButton: Button
    private lateinit var languageButton: Button
    
    private val userRepository = UserRepository()
    private val themeManager = ThemeManager.getInstance()
    private var currentUser: User? = null
    private var currentUserId: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_settings)
        
        // Initialize theme manager
        themeManager.initialize(this)
        
        initializeViews()
        setupToolbar()
        setupSpinner()
        setupDarkModeToggle()
        loadUserData()
        setupClickListeners()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        nameEditText = findViewById(R.id.nameEditText)
        emailTextView = findViewById(R.id.emailTextView)
        phoneEditText = findViewById(R.id.phoneEditText)
        locationEditText = findViewById(R.id.locationEditText)
        bioEditText = findViewById(R.id.bioEditText)
        saveProfileButton = findViewById(R.id.saveProfileButton)
        pushNotificationsSwitch = findViewById(R.id.pushNotificationsSwitch)
        darkModeSwitch = findViewById(R.id.darkModeSwitch)
        profileVisibilitySpinner = findViewById(R.id.profileVisibilitySpinner)
        logoutButton = findViewById(R.id.logoutButton)
        languageButton = findViewById(R.id.languageButton)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupSpinner() {
        val visibilityOptions = arrayOf("Public", "Private", "Models Only")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, visibilityOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        profileVisibilitySpinner.adapter = adapter
    }
    
    private fun setupDarkModeToggle() {
        // Set current dark mode state
        darkModeSwitch.isChecked = themeManager.isDarkModeEnabled()
        
        // Handle dark mode toggle
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            themeManager.setDarkMode(isChecked)
            Toast.makeText(this, if (isChecked) "Dark mode enabled" else "Light mode enabled", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadUserData() {
        currentUserId = ApiClient.getUserId()
        val authToken = ApiClient.getAuthToken()
        
        Log.d("UserSettings", "Loading user data for ID: $currentUserId")
        
        if (currentUserId == null) {
            Log.e("UserSettings", "User ID is null, redirecting to login")
            Toast.makeText(this, "Please login to view your profile", Toast.LENGTH_SHORT).show()
            redirectToLogin()
            return
        }
        
        if (authToken == null) {
            Log.e("UserSettings", "Auth token is null, redirecting to login")
            Toast.makeText(this, "Please login to view your profile", Toast.LENGTH_SHORT).show()
            redirectToLogin()
            return
        }
        
        // Load user data from backend API
        CoroutineScope(Dispatchers.Main).launch {
            try {
                Log.d("UserSettings", "Fetching user data from API")
                val result = userRepository.getUserById(currentUserId!!)
                result.fold(
                    onSuccess = { user ->
                        Log.d("UserSettings", "User data loaded successfully: ${user.displayName}")
                        currentUser = user
                        populateUserData(user)
                    },
                    onFailure = { exception ->
                        Log.e("UserSettings", "Failed to load user data", exception)
                        Toast.makeText(this@UserSettingsActivity, "Failed to load user data: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Log.e("UserSettings", "Error loading user data", e)
                Toast.makeText(this@UserSettingsActivity, "Error loading user data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun populateUserData(user: User) {
        Log.d("UserSettings", "Populating user data")
        
        // Set email
        emailTextView.text = user.email ?: "No email"
        
        // Set basic info
        nameEditText.setText(user.displayName)
        phoneEditText.setText(user.phone ?: "")
        bioEditText.setText(user.bio ?: "")
        
        Log.d("UserSettings", "Name: ${user.displayName}, Email: ${user.email}, Phone: ${user.phone}")
        
        // Set notification settings - use defaults since notifications is now part of User model
        pushNotificationsSwitch.isChecked = true
        
        // Set profile visibility (default to Public)
        val visibilityOptions = arrayOf("Public", "Private", "Models Only")
        val selectedIndex = visibilityOptions.indexOf("Public") // Default to Public
        if (selectedIndex >= 0) {
            profileVisibilitySpinner.setSelection(selectedIndex)
        }
    }
    
    private fun setupClickListeners() {
        saveProfileButton.setOnClickListener {
            saveUserData()
        }
        
        logoutButton.setOnClickListener {
            logout()
        }
        
        languageButton.setOnClickListener {
            showLanguageSelectionDialog()
        }
        
        // Update language button text to show current language
        updateLanguageButtonText()
    }
    
    private fun updateLanguageButtonText() {
        val currentLanguage = LanguageManager.getCurrentLanguage(this)
        val languageName = LanguageManager.getLanguageDisplayName(currentLanguage)
        languageButton.text = "Language: $languageName"
    }
    
    private fun saveUserData() {
        if (currentUserId == null) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        
        val updatedUser = currentUser?.copy(
            displayName = nameEditText.text.toString().trim(),
            phone = phoneEditText.text.toString().trim().takeIf { it.isNotEmpty() },
            bio = bioEditText.text.toString().trim().takeIf { it.isNotEmpty() }
        )
        
        if (updatedUser != null) {
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    Log.d("UserSettings", "Saving user data for ID: $currentUserId")
                    val result = userRepository.updateUser(currentUserId!!, updatedUser)
                    result.fold(
                        onSuccess = {
                            Log.d("UserSettings", "Profile saved successfully")
                            Toast.makeText(this@UserSettingsActivity, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
                            currentUser = updatedUser
                        },
                        onFailure = { exception ->
                            Log.e("UserSettings", "Failed to save profile", exception)
                            Toast.makeText(this@UserSettingsActivity, "Failed to save profile: ${exception.message}", Toast.LENGTH_SHORT).show()
                        }
                    )
                } catch (e: Exception) {
                    Log.e("UserSettings", "Error saving profile", e)
                    Toast.makeText(this@UserSettingsActivity, "Error saving profile: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun logout() {
        Log.d("UserSettings", "Logging out user")
        // Clear authentication token and user ID
        ApiClient.clearAuthToken()
        
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun showLanguageSelectionDialog() {
        val dialog = LanguageSelectionDialog.newInstance { selectedLanguage ->
            // Save the language preference
            LanguageManager.setLanguage(this, selectedLanguage)
            
            // Apply the language immediately to application context
            LanguageManager.applyLanguage(applicationContext, selectedLanguage)
            
            Toast.makeText(this, "Language updated! Restarting app...", Toast.LENGTH_SHORT).show()
            
            // Restart the entire app to ensure all activities get the new locale
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finishAffinity()
        }
        dialog.show(supportFragmentManager, "LanguageSelectionDialog")
    }
}
