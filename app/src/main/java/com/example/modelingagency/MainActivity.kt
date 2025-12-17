package com.example.modelingagency

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.admin.AdminDashboardActivity
import com.example.modelingagency.auth.LoginActivity
import com.example.modelingagency.dialog.FilterDialog
import com.example.modelingagency.messages.MessagesActivity
import com.example.modelingagency.portfolio.PortfolioActivity
import com.example.modelingagency.settings.UserSettingsActivity
import com.example.modelingagency.casting.CastingsListActivity
import com.example.modelingagency.training.TrainingListActivity
import com.example.modelingagency.data.repository.UserRepository
import com.example.modelingagency.data.repository.CastingRepository
import com.example.modelingagency.data.repository.OfflineRepository
import com.example.modelingagency.data.model.Casting
import com.example.modelingagency.adapter.CastingsAdapter
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.notifications.NotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : com.example.modelingagency.base.BaseActivity() {
    
    // UI Components
    private lateinit var findCastingsButton: Button
    private lateinit var searchEditText: EditText
    private lateinit var updatePortfolioButton: Button
    private lateinit var contactAdminButton: Button
    private lateinit var viewAllCastingsText: TextView
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var castingsRecyclerView: RecyclerView
    
    private val auth = FirebaseAuth.getInstance()
    private val userRepository = UserRepository()
    private val castingRepository = CastingRepository()
    private lateinit var offlineRepository: OfflineRepository
    private lateinit var notificationManager: NotificationManager
    private var castings = mutableListOf<Casting>()
    private lateinit var castingsAdapter: CastingsAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Initialize offline repository
        offlineRepository = OfflineRepository(this)
        
        // Initialize notification manager
        notificationManager = NotificationManager(this)
        
        initializeViews()
        setupClickListeners()
        setupBottomNavigation()
        setupNotifications()
        loadDashboardData()
        
        // Note: Admin users should already be redirected to AdminDashboard by LoginActivity
        // This MainActivity is for regular model users only
    }
    
    private fun initializeViews() {
        findCastingsButton = findViewById(R.id.findCastingsButton)
        updatePortfolioButton = findViewById(R.id.updatePortfolioButton)
        contactAdminButton = findViewById(R.id.contactAdminButton)
        viewAllCastingsText = findViewById(R.id.viewAllCastingsText)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        castingsRecyclerView = findViewById(R.id.castingsRecyclerView)
        
        // Search component
        searchEditText = findViewById(R.id.searchEditText)
        
        // Setup keyboard handling for search field
        setupKeyboardHandling()
        
        // Set up enhanced UI
        setupEnhancedUI()
    }
    
    private fun setupClickListeners() {
        // Button click listeners are now handled in setupButtonAnimations()
        // Only handle viewAllCastingsText here
        viewAllCastingsText.setOnClickListener {
            // Navigate to all castings screen
            val intent = Intent(this, CastingsListActivity::class.java)
            startActivity(intent)
        }
        
        // Search functionality
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterCastings(s.toString())
            }
        })
    }
    
    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home
                    true
                }
                R.id.nav_casting -> {
                    val intent = Intent(this, CastingsListActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_training -> {
                    val intent = Intent(this, TrainingListActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_messages -> {
                    val intent = Intent(this, MessagesActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    // Navigate to user settings (regular users only)
                    val intent = Intent(this, UserSettingsActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
        
        // Set home as selected by default
        bottomNavigation.selectedItemId = R.id.nav_home
    }
    
    private fun setupEnhancedUI() {
        // Set status bar color to match app theme
        window.statusBarColor = android.graphics.Color.parseColor("#2563EB")
        
        // Set up enhanced button animations
        setupButtonAnimations()
    }
    
    private fun setupButtonAnimations() {
        // Add ripple effects and animations to buttons
        findCastingsButton.setOnClickListener {
            findCastingsButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                .withEndAction {
                    findCastingsButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
            // Navigate to castings screen
            val intent = Intent(this, CastingsListActivity::class.java)
            startActivity(intent)
        }
        
        updatePortfolioButton.setOnClickListener {
            updatePortfolioButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                .withEndAction {
                    updatePortfolioButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
            // Navigate to portfolio screen
            val intent = Intent(this, PortfolioActivity::class.java)
            startActivity(intent)
        }

        contactAdminButton.setOnClickListener {
            contactAdminButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                .withEndAction {
                    contactAdminButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
            // Navigate to messages screen
            val intent = Intent(this, MessagesActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun loadDashboardData() {
        // Load nearby castings from Firebase
        loadCastings()
    }
    
    private fun loadCastings() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = castingRepository.getCastings(limit = 5)
                result.fold(
                        onSuccess = { castingsList ->
                            castings.clear()
                            castings.addAll(castingsList)
                            setupCastingsList()
                            
                            // Show message if no castings found
                            if (castingsList.isEmpty()) {
                                Toast.makeText(this@MainActivity, "No castings available yet. Admin can add castings from the Admin Dashboard.", Toast.LENGTH_LONG).show()
                            }
                        },
                        onFailure = { exception ->
                            // Show more specific error message
                            val errorMsg = when {
                                exception.message?.contains("FAILED_PRECONDITION") == true -> 
                                    "Firebase security rules issue. Please check user authentication."
                                exception.message?.contains("PERMISSION_DENIED") == true -> 
                                    "Permission denied. Please check Firebase security rules."
                                else -> "Failed to load castings: ${exception.message}"
                            }
                            Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_LONG).show()
                            
                            // Set up empty list
                            setupCastingsList()
                        }
                )
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error loading castings: ${e.message}", Toast.LENGTH_SHORT).show()
                // Set up empty list
                setupCastingsList()
            }
        }
    }
    
    private fun setupCastingsList() {
        val currentUserId = ApiClient.getUserId()
        castingsAdapter = CastingsAdapter(
            castings = castings,
            onItemClick = { casting ->
                // Handle casting item click
                Toast.makeText(this, "Casting: ${casting.title}", Toast.LENGTH_SHORT).show()
                // TODO: Navigate to casting details screen
            },
            onApplyClick = { casting ->
                // Handle apply button click
                showApplyDialog(casting)
            },
            currentUserId = currentUserId
        )
        castingsRecyclerView.adapter = castingsAdapter
    }
    
    private fun showApplyDialog(casting: Casting) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Apply for Casting")
            .setMessage("Do you want to apply for \"${casting.title}\"?")
            .setPositiveButton("Apply") { _, _ ->
                applyForCasting(casting)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun filterCastings(query: String) {
        if (query.isEmpty()) {
            // Show all castings
            setupCastingsList()
        } else {
            // Filter castings - using simple contains check
            val filteredList = castings.filter { casting ->
                val q = query.trim()
                casting.title.contains(q, true) ||
                casting.description.contains(q, true) ||
                casting.client.contains(q, true) ||
                casting.category.name.contains(q, true) ||
                casting.location.contains(q, true)
            }.toMutableList()
            
            castingsAdapter = CastingsAdapter(
                castings = filteredList,
                onItemClick = { casting ->
                    Toast.makeText(this, "Casting: ${casting.title}", Toast.LENGTH_SHORT).show()
                },
                onApplyClick = { casting ->
                    showApplyDialog(casting)
                },
                currentUserId = ApiClient.getUserId()
            )
            castingsRecyclerView.adapter = castingsAdapter
        }
    }
    
    private fun setupNotifications() {
        // Request notification permission for Android 13+
        notificationManager.requestNotificationPermission(this)
        
        // Get FCM token and log it
        notificationManager.getFcmToken { token ->
            Log.d("MainActivity", "FCM Token: $token")
            // TODO: Send token to your backend server
        }
        
        // Subscribe to general notifications topic
        notificationManager.subscribeToTopic("new_castings")
        notificationManager.subscribeToTopic("new_trainings")
    }
    
    private fun applyForCasting(casting: Casting) {
        val userId = ApiClient.getUserId()
        
        if (userId.isNullOrEmpty()) {
            Toast.makeText(this, "Please login to apply", Toast.LENGTH_SHORT).show()
            return
        }
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Call backend to apply
                val result = castingRepository.applyToCasting(casting.id)
                result.fold(
                    onSuccess = {
                        Toast.makeText(this@MainActivity, "Application submitted for ${casting.title}", Toast.LENGTH_LONG).show()
                        // Show notification
                        showApplicationNotification(casting)
                    },
                    onFailure = { e ->
                        Toast.makeText(this@MainActivity, "Failed to submit application: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                )
                
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity, 
                    "Failed to submit application: ${e.message}", 
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun setupKeyboardHandling() {
        // Add focus listener to ensure search field is visible when keyboard appears
        searchEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                // Scroll to search field when it gets focus
                searchEditText.post {
                    searchEditText.requestFocus()
                }
            }
        }
        
        // Handle search action
        searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                // Hide keyboard and perform search
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.hideSoftInputFromWindow(searchEditText.windowToken, 0)
                true
            } else {
                false
            }
        }
    }
    
    override fun onBackPressed() {
        // Handle back button - could show exit dialog
        super.onBackPressed()
    }
    
    private fun showApplicationNotification(casting: Casting) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "casting_applications"
        
        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Casting Applications",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for casting applications"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Create intent to open the app
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = android.app.PendingIntent.getActivity(
            this,
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build notification
        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.application_submitted))
            .setContentText("You applied for: ${casting.title}")
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle()
                .bigText("Your application for '${casting.title}' has been submitted successfully. You will be notified when the admin reviews your application."))
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .build()
        
        // Show notification
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}