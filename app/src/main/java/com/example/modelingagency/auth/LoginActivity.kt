package com.example.modelingagency.auth

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.modelingagency.base.BaseActivity
import com.example.modelingagency.MainActivity
import com.example.modelingagency.R
import com.example.modelingagency.admin.AdminDashboardActivity
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.data.model.User
import com.example.modelingagency.data.model.UserRole
import com.example.modelingagency.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.SignInButton
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginActivity : BaseActivity() {
    
    private val authRepository = AuthRepository()
    private lateinit var biometricAuthManager: BiometricAuthManager
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var firebaseAuth: FirebaseAuth
    
    // UI elements
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var signInButton: Button
    private lateinit var biometricLoginButton: Button
    private lateinit var googleSignInButton: SignInButton
    private lateinit var signUpText: TextView
    private lateinit var forgotPasswordText: TextView
    private lateinit var rememberMeCheckBox: CheckBox
    private lateinit var eyeToggle: android.widget.ImageView
    
    private var isPasswordVisible = false
    
    companion object {
        private const val TAG = "LoginActivity"
        private const val RC_SIGN_IN = 9001
    }
    
    // Google Sign-In result launcher
    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        Log.d(TAG, "=== Firebase Google Sign-In Launcher Result ===")
        Log.d(TAG, "Result code: ${result.resultCode}")
        Log.d(TAG, "Result code OK: ${result.resultCode == Activity.RESULT_OK}")
        
        if (result.resultCode == Activity.RESULT_OK) {
            Log.d(TAG, "Getting account from intent...")
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            handleFirebaseGoogleSignInResult(task)
        } else {
            Log.e(TAG, "Google Sign-In cancelled or failed. Result code: ${result.resultCode}")
            Toast.makeText(this, "Google Sign-In cancelled", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        
        // Initialize Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance()
        
        // Initialize biometric authentication
        biometricAuthManager = BiometricAuthManager(this, this)
        sharedPreferences = getSharedPreferences("biometric_prefs", MODE_PRIVATE)
        
        // Initialize UI elements
        initializeViews()
        setupClickListeners()
        
        // Check if biometric authentication is available and user has enabled it
        checkBiometricAvailability()
    }
    
    private fun initializeViews() {
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        signInButton = findViewById(R.id.signInButton)
        biometricLoginButton = findViewById(R.id.biometricLoginButton)
        googleSignInButton = findViewById(R.id.googleSignInButton)
        signUpText = findViewById(R.id.signUpText)
        forgotPasswordText = findViewById(R.id.forgotPasswordText)
        rememberMeCheckBox = findViewById(R.id.rememberMeCheckBox)
        eyeToggle = findViewById(R.id.eyeToggle)
        
        // Configure Google Sign-In
        configureGoogleSignIn()
    }
    
    private fun setupClickListeners() {
        signInButton.setOnClickListener {
            signInWithEmail()
        }
        
        biometricLoginButton.setOnClickListener {
            authenticateWithBiometric()
        }
        
        googleSignInButton.setOnClickListener {
            signInWithGoogle()
        }
        
        signUpText.setOnClickListener {
            // Navigate to sign up activity
            startActivity(Intent(this, SignupActivity::class.java))
        }
        
        forgotPasswordText.setOnClickListener {
            // Handle forgot password
            Toast.makeText(this, "Forgot password feature coming soon", Toast.LENGTH_SHORT).show()
        }
        
        eyeToggle.setOnClickListener {
            togglePasswordVisibility()
        }
    }
    
    private fun signInWithEmail() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Show loading
        signInButton.isEnabled = false
        signInButton.text = "Signing In..."
        
        // Login with REST API
        CoroutineScope(Dispatchers.Main).launch {
            val result = authRepository.login(email, password)
            
            signInButton.isEnabled = true
            signInButton.text = "Sign In"
            
            result.fold(
                onSuccess = { authResponse ->
                    Log.d(TAG, "signInWithEmail:success")
                    // Save user ID for later use
                    ApiClient.setUserId(authResponse.user.id)
                    
                    // Save credentials for biometric authentication if "Remember Me" is checked
                    saveCredentialsForBiometric(email, password)
                    
                    navigateBasedOnUserRole(UserRole.valueOf(authResponse.user.role.uppercase()))
                },
                onFailure = { error ->
                    Log.w(TAG, "signInWithEmail:failure", error)
                    Toast.makeText(this@LoginActivity, "Authentication failed: ${error.message}", 
                        Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    private fun navigateBasedOnUserRole(role: UserRole) {
        if (role == UserRole.ADMIN) {
            // Navigate to Admin Dashboard
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            // Navigate to Main Activity (regular user dashboard)
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
    
    
    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        
        if (isPasswordVisible) {
            passwordEditText.inputType = android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            eyeToggle.setImageResource(R.drawable.ic_eye_visibility_off)
        } else {
            passwordEditText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            eyeToggle.setImageResource(R.drawable.ic_eye_visibility)
        }
        
        // Move cursor to end
        passwordEditText.setSelection(passwordEditText.text.length)
    }
    
    private fun checkBiometricAvailability() {
        // Show button if biometric hardware is available
        if (biometricAuthManager.isBiometricAvailable()) {
            biometricLoginButton.visibility = android.view.View.VISIBLE
            
            // Update button text based on available biometric type
            val biometricType = biometricAuthManager.getBiometricDisplayName()
            biometricLoginButton.text = "Sign in with $biometricType"
        } else {
            biometricLoginButton.visibility = android.view.View.GONE
        }
    }
    
    private fun authenticateWithBiometric() {
        val biometricType = biometricAuthManager.getBiometricDisplayName()
        biometricAuthManager.authenticate(
            title = "$biometricType Login",
            subtitle = null, // Use default description from BiometricAuthManager
            onSuccess = {
                // Get saved credentials
                val savedEmail = sharedPreferences.getString("saved_email", "")
                val savedPassword = sharedPreferences.getString("saved_password", "")
                
                if (!savedEmail.isNullOrEmpty() && !savedPassword.isNullOrEmpty()) {
                    // Auto-fill credentials and sign in
                    emailEditText.setText(savedEmail)
                    passwordEditText.setText(savedPassword)
                    signInWithEmail()
                } else {
                    Toast.makeText(this, "No saved credentials found", Toast.LENGTH_SHORT).show()
                }
            },
            onError = { error ->
                val biometricType = biometricAuthManager.getBiometricDisplayName()
                Toast.makeText(this, "$biometricType authentication failed: $error", Toast.LENGTH_LONG).show()
            }
        )
    }
    
    private fun saveCredentialsForBiometric(email: String, password: String) {
        if (rememberMeCheckBox.isChecked) {
            val editor = sharedPreferences.edit()
            editor.putString("saved_email", email)
            editor.putString("saved_password", password)
            editor.putBoolean("biometric_enabled", true)
            editor.apply()
        }
    }
    
    private fun configureGoogleSignIn() {
        Log.d(TAG, "=== Configuring Firebase Google Sign-In ===")
        Log.d(TAG, "Web Client ID: ${getString(R.string.default_web_client_id)}")
        
        // Use Firebase's default Google Sign-In configuration
        // Firebase automatically uses the correct client ID from google-services.json
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()
        
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        
        // Sign out from any previous account to ensure clean state
        googleSignInClient.signOut().addOnCompleteListener {
            Log.d(TAG, "Previous Google account signed out (if any)")
        }
        
        Log.d(TAG, "Firebase Google Sign-In client created successfully")
        
        // Set the dimensions and other properties of the sign-in button
        googleSignInButton.setSize(SignInButton.SIZE_WIDE)
        Log.d(TAG, "Google Sign-In button configured")
    }
    
    private fun signInWithGoogle() {
        Log.d(TAG, "=== Firebase Google Sign-In Clicked ===")
        try {
            // First, sign out to ensure clean state
            googleSignInClient.signOut().addOnCompleteListener {
                Log.d(TAG, "Signed out from previous account")
                Log.d(TAG, "Getting sign-in intent...")
                val signInIntent = googleSignInClient.signInIntent
                Log.d(TAG, "Launching Google Sign-In activity...")
                googleSignInLauncher.launch(signInIntent)
                Log.d(TAG, "Google Sign-In activity launched")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error launching Google Sign-In", e)
            Toast.makeText(this, "Error starting Google Sign-In: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun handleFirebaseGoogleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            Log.d(TAG, "=== Firebase Google Sign-In Result Received ===")
            Log.d(TAG, "Task is successful: ${completedTask.isSuccessful}")
            Log.d(TAG, "Task is complete: ${completedTask.isComplete}")
            Log.d(TAG, "Task exception: ${completedTask.exception}")
            
            val account = completedTask.getResult(ApiException::class.java)
            Log.d(TAG, "Google Sign-In successful!")
            Log.d(TAG, "Email: ${account.email}")
            Log.d(TAG, "Display Name: ${account.displayName}")
            
            // Get ID token and authenticate with Firebase
            val idToken = account.idToken
            Log.d(TAG, "ID Token present: ${idToken != null}")
            if (idToken != null) {
                Log.d(TAG, "ID Token (first 50 chars): ${idToken.take(50)}...")
                firebaseAuthWithGoogle(idToken)
            } else {
                Log.e(TAG, "No ID token received from Google")
                Toast.makeText(this, "Failed to get Google ID token. Please try again.", Toast.LENGTH_LONG).show()
            }
        } catch (e: ApiException) {
            Log.e(TAG, "=== Google Sign-In Failed (ApiException) ===")
            Log.e(TAG, "Status code: ${e.statusCode}")
            Log.e(TAG, "Status message: ${e.statusMessage}")
            Log.e(TAG, "Error message: ${e.message}")
            Log.e(TAG, "Localized message: ${e.localizedMessage}")
            Log.e(TAG, "Cause: ${e.cause}")
            Log.e(TAG, "Full exception: ", e)
            
            val errorMessage = when (e.statusCode) {
                12500 -> "Sign-In configuration error. Please contact support."
                12501 -> "Sign-In cancelled by user"
                10 -> "Developer error: Check SHA-1 certificate configuration"
                else -> "Google Sign-In failed: ${e.statusMessage ?: e.message}"
            }
            
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e(TAG, "=== Unexpected Error ===")
            Log.e(TAG, "Exception type: ${e.javaClass.name}")
            Log.e(TAG, "Error message: ${e.message}")
            Log.e(TAG, "Localized message: ${e.localizedMessage}")
            Log.e(TAG, "Full error: ", e)
            Toast.makeText(this, "Unexpected error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun firebaseAuthWithGoogle(idToken: String) {
        Log.d(TAG, "=== Firebase Authentication with Google ===")
        
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Firebase authentication successful!")
                    val user = firebaseAuth.currentUser
                    if (user != null) {
                        Log.d(TAG, "Firebase User ID: ${user.uid}")
                        Log.d(TAG, "Firebase User Email: ${user.email}")
                        Log.d(TAG, "Firebase User Name: ${user.displayName}")
                        
                        // Send user data to backend
                        sendUserToBackend(user.displayName, user.email, user.uid, user.photoUrl?.toString())
                    }
                } else {
                    Log.e(TAG, "Firebase authentication failed", task.exception)
                    Toast.makeText(this, "Firebase authentication failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
    
    private fun sendUserToBackend(name: String?, email: String?, uid: String?, photoUrl: String?) {
        Log.d(TAG, "=== Sending User to Backend ===")
        Log.d(TAG, "Name: $name")
        Log.d(TAG, "Email: $email")
        Log.d(TAG, "UID: $uid")
        Log.d(TAG, "Photo URL: $photoUrl")
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Call backend API to save user and get JWT token
                val result = authRepository.firebaseGoogleLogin(name ?: "", email ?: "", uid ?: "", photoUrl ?: "")
                
                result.fold(
                    onSuccess = { authResponse ->
                        Log.d(TAG, "=== Backend Authentication SUCCESS ===")
                        Log.d(TAG, "User ID: ${authResponse.user.id}")
                        Log.d(TAG, "User Email: ${authResponse.user.email}")
                        Log.d(TAG, "User Role: ${authResponse.user.role}")
                        Log.d(TAG, "Token: ${authResponse.token.take(20)}...")
                        
                        // Save JWT token and user ID
                        ApiClient.setAuthToken(authResponse.token)
                        ApiClient.setUserId(authResponse.user.id)
                        
                        // Verify token and user ID are saved
                        Log.d(TAG, "Token saved: ${ApiClient.getAuthToken()?.take(20)}...")
                        Log.d(TAG, "User ID saved: ${ApiClient.getUserId()}")
                        
                        Toast.makeText(this@LoginActivity, "Welcome, $name!", Toast.LENGTH_SHORT).show()
                        
                        // Navigate based on user role
                        val intent = when {
                            authResponse.user.role == "admin" -> Intent(this@LoginActivity, AdminDashboardActivity::class.java)
                            else -> Intent(this@LoginActivity, MainActivity::class.java)
                        }
                        startActivity(intent)
                        finish()
                    },
                    onFailure = { error ->
                        Log.e(TAG, "=== Backend Authentication FAILED ===")
                        Log.e(TAG, "Error: ${error.message}")
                        Toast.makeText(this@LoginActivity, "Failed to authenticate: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "=== Exception in sendUserToBackend ===")
                Log.e(TAG, "Error: ", e)
                Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun authenticateWithBackend(firebaseIdToken: String, firebaseUser: com.google.firebase.auth.FirebaseUser) {
        Log.d(TAG, "=== Authenticating with Backend ===")
        CoroutineScope(Dispatchers.Main).launch {
            try {
                Log.d(TAG, "Calling backend API...")
                // Call backend API to verify Firebase token and create/login user
                val result = authRepository.firebaseSignIn(firebaseIdToken)
                
                Log.d(TAG, "Backend response received")
                result.fold(
                    onSuccess = { authResponse ->
                        Log.d(TAG, "=== Backend Authentication SUCCESS ===")
                        Log.d(TAG, "User ID: ${authResponse.user.id}")
                        Log.d(TAG, "User Email: ${authResponse.user.email}")
                        Log.d(TAG, "User Role: ${authResponse.user.role}")
                        
                        // Save auth token
                        ApiClient.setAuthToken(authResponse.token)
                        ApiClient.setUserId(authResponse.user.id)
                        
                        Toast.makeText(this@LoginActivity, "Welcome, ${firebaseUser.displayName ?: firebaseUser.email}!", Toast.LENGTH_SHORT).show()
                        
                        // Navigate based on user role
                        val intent = when {
                            authResponse.user.role == "admin" -> Intent(this@LoginActivity, AdminDashboardActivity::class.java)
                            else -> Intent(this@LoginActivity, MainActivity::class.java)
                        }
                        Log.d(TAG, "Navigating to dashboard...")
                        startActivity(intent)
                        finish()
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "=== Backend Authentication FAILED ===")
                        Log.e(TAG, "Error: ${exception.message}")
                        Log.e(TAG, "Exception: ", exception)
                        Toast.makeText(this@LoginActivity, "Authentication failed: ${exception.message}", Toast.LENGTH_LONG).show()
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "=== Exception During Backend Auth ===")
                Log.e(TAG, "Error: ${e.message}")
                Log.e(TAG, "Exception: ", e)
                Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
