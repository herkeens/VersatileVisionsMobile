package com.example.modelingagency.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.viewpager2.widget.ViewPager2
import com.example.modelingagency.R
import com.example.modelingagency.auth.LoginActivity
import com.example.modelingagency.admin.fragment.AdminCastingsFragment
import com.example.modelingagency.admin.fragment.AdminTrainingsFragment
import com.example.modelingagency.admin.fragment.AdminMessagesFragment
import com.example.modelingagency.admin.fragment.AdminApplicationsFragment
import com.example.modelingagency.admin.dialog.AddCastingDialog
import com.example.modelingagency.admin.dialog.AddTrainingDialog
import com.example.modelingagency.data.repository.CastingRepository
import com.example.modelingagency.data.repository.TrainingRepository
import com.example.modelingagency.data.repository.UserRepository
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.utils.LanguageManager
import com.example.modelingagency.dialog.LanguageSelectionDialog
import com.example.modelingagency.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminDashboardActivity : com.example.modelingagency.base.BaseActivity() {
    
    // UI Components
    private lateinit var toolbar: Toolbar
    private lateinit var logoutButton: TextView
    private lateinit var languageButton: TextView
    private lateinit var addCastingButton: Button
    private lateinit var addTrainingButton: Button
    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var castingsCountText: TextView
    private lateinit var trainingsCountText: TextView
    
    // Fragments
    private lateinit var castingsFragment: AdminCastingsFragment
    private lateinit var trainingsFragment: AdminTrainingsFragment
    private lateinit var messagesFragment: AdminMessagesFragment
    private lateinit var applicationsFragment: AdminApplicationsFragment
    
    // Authentication
    // Using JWT token authentication instead of Firebase
    
    // Repositories
    private val castingRepository = CastingRepository()
    private val trainingRepository = TrainingRepository()
    private val userRepository = UserRepository()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)
        
        initializeViews()
        // setupFirebase() - No longer needed with JWT auth
        setupToolbar()
        setupClickListeners()
        setupViewPager()
        loadCounts()
        cleanupTestUsers()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        logoutButton = findViewById(R.id.logoutButton)
        languageButton = findViewById(R.id.languageButton)
        addCastingButton = findViewById(R.id.addCastingButton)
        addTrainingButton = findViewById(R.id.addTrainingButton)
        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)
        castingsCountText = findViewById(R.id.castingsCountText)
        trainingsCountText = findViewById(R.id.trainingsCountText)
    }
    
    // setupFirebase() method removed - using JWT authentication instead
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupClickListeners() {
        logoutButton.setOnClickListener {
            showLogoutDialog()
        }
        
        languageButton.setOnClickListener {
            showLanguageSelectionDialog()
        }
        
        addCastingButton.setOnClickListener {
            val dialog = AddCastingDialog.newInstance { casting ->
                // Add the new casting to the castings fragment
                castingsFragment.addCasting(casting)
                // Refresh the counts
                loadCounts()
                Toast.makeText(this, "Casting added successfully!", Toast.LENGTH_SHORT).show()
            }
            dialog.show(supportFragmentManager, "AddCastingDialog")
        }
        
        addTrainingButton.setOnClickListener {
            val dialog = AddTrainingDialog.newInstance { training ->
                // Add the new training to the trainings fragment
                trainingsFragment.addTraining(training)
                // Refresh the counts
                loadCounts()
                Toast.makeText(this, "Training added successfully!", Toast.LENGTH_SHORT).show()
            }
            dialog.show(supportFragmentManager, "AddTrainingDialog")
        }
    }
    
    private fun setupViewPager() {
        val adapter = AdminPagerAdapter(this)
        viewPager.adapter = adapter
        
        // Configure TabLayout for better text display
        tabLayout.tabMode = TabLayout.MODE_SCROLLABLE
        tabLayout.tabGravity = TabLayout.GRAVITY_FILL
        
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.castings)
                1 -> getString(R.string.training)
                2 -> getString(R.string.messages)
                3 -> getString(R.string.applications)
                4 -> getString(R.string.enrolled)
                else -> ""
            }
        }.attach()
        
        // Get fragment references for communication
        castingsFragment = adapter.getCastingsFragment()
        trainingsFragment = adapter.getTrainingsFragment()
        messagesFragment = adapter.getMessagesFragment()
        applicationsFragment = adapter.getApplicationsFragment()
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                logout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun logout() {
        // Clear JWT token
        ApiClient.clearAuthToken()
        
        // Navigate to login screen
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
    }
    
    fun getCastingsFragment(): AdminCastingsFragment = castingsFragment
    fun getTrainingsFragment(): AdminTrainingsFragment = trainingsFragment
    
    private fun loadCounts() {
        // Load castings count
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.getCastings()
                result.fold(
                    onSuccess = { castingsList ->
                        castingsCountText.text = castingsList.size.toString()
                    },
                    onFailure = { exception ->
                        castingsCountText.text = "0"
                        println("Error loading castings count: ${exception.message}")
                    }
                )
            } catch (e: Exception) {
                castingsCountText.text = "0"
                println("Error loading castings count: ${e.message}")
            }
        }
        
        // Load trainings count
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = trainingRepository.getTrainings()
                result.fold(
                    onSuccess = { trainingsList ->
                        trainingsCountText.text = trainingsList.size.toString()
                    },
                    onFailure = { exception ->
                        trainingsCountText.text = "0"
                        println("Error loading trainings count: ${exception.message}")
                        }
                )
            } catch (e: Exception) {
                trainingsCountText.text = "0"
                println("Error loading trainings count: ${e.message}")
            }
        }
    }
    
    private fun cleanupTestUsers() {
        // Clean up test users that shouldn't be visible to regular users
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = userRepository.getUsers()
                result.fold(
                    onSuccess = { users ->
                        // Remove test users with specific criteria
                        users.forEach { user ->
                            if (shouldDeleteTestUser(user)) {
                                CoroutineScope(Dispatchers.IO).launch {
                                    val deleteResult = userRepository.deleteUser(user.id)
                                    deleteResult.fold(
                                        onSuccess = {
                                            println("Deleted test user: ${user.displayName} (${user.email})")
                                        },
                                        onFailure = { exception ->
                                            println("Failed to delete test user ${user.displayName}: ${exception.message}")
                                        }
                                    )
                                }
                            }
                        }
                    },
                    onFailure = { exception ->
                        println("Failed to load users for cleanup: ${exception.message}")
                    }
                )
            } catch (e: Exception) {
                println("Error during user cleanup: ${e.message}")
            }
        }
    }
    
    private fun shouldDeleteTestUser(user: com.example.modelingagency.data.model.User): Boolean {
        // Define criteria for test users to delete
        return when {
            // Delete users with test names
            user.displayName.lowercase().contains("test") -> true
            user.displayName.lowercase().contains("demo") -> true
            user.displayName.lowercase().contains("sample") -> true
            // Delete users with test email patterns
            user.email.lowercase().contains("test") -> true
            user.email.lowercase().contains("demo") -> true
            user.email.lowercase().contains("@example.com") -> true
            // Delete users with specific test names
            user.displayName.lowercase() == "user" -> true
            user.displayName.lowercase() == "test user" -> true
            user.displayName.lowercase() == "demo user" -> true
            // Keep admin users and real users
            user.role == com.example.modelingagency.data.model.UserRole.ADMIN -> false
            user.email.contains("@gmail.com") && !user.email.lowercase().contains("test") -> false
            user.email.contains("@yahoo.com") && !user.email.lowercase().contains("test") -> false
            user.email.contains("@hotmail.com") && !user.email.lowercase().contains("test") -> false
            user.email.contains("@outlook.com") && !user.email.lowercase().contains("test") -> false
            else -> false
        }
    }
    
    private fun showLanguageSelectionDialog() {
        val dialog = LanguageSelectionDialog.newInstance { selectedLanguage ->
            // Save the language preference
            LanguageManager.setLanguage(this, selectedLanguage)
            
            // Apply the language immediately to application context
            LanguageManager.applyLanguage(applicationContext, selectedLanguage)
            
            Toast.makeText(this, "Language updated! Restarting...", Toast.LENGTH_SHORT).show()
            
            // Restart the Admin Dashboard to apply language changes
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finishAffinity()
        }
        dialog.show(supportFragmentManager, "LanguageSelectionDialog")
    }
}
