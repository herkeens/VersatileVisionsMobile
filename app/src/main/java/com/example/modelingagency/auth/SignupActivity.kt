package com.example.modelingagency.auth

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.modelingagency.R
import com.example.modelingagency.MainActivity
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.data.model.User
import com.example.modelingagency.data.model.UserRole
import com.example.modelingagency.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SignupActivity : com.example.modelingagency.base.BaseActivity() {
    
    // UI Components
    private lateinit var accountTypeRadioGroup: RadioGroup
    private lateinit var modelRadioButton: RadioButton
    private lateinit var adminRadioButton: RadioButton
    private lateinit var adminCodeLayout: LinearLayout
    private lateinit var adminCodeEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var nameEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var locationEditText: EditText
    private lateinit var signupButton: Button
    private lateinit var loginLinkText: TextView
    
    // Auth Repository
    private val authRepository = AuthRepository()
    
    // Admin verification
    private val ADMIN_VERIFICATION_CODE = "ADMIN2025" // Change this to your secure code
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)
        
        initializeViews()
        setupClickListeners()
    }
    
    private fun initializeViews() {
        accountTypeRadioGroup = findViewById(R.id.accountTypeRadioGroup)
        modelRadioButton = findViewById(R.id.modelRadioButton)
        adminRadioButton = findViewById(R.id.adminRadioButton)
        adminCodeLayout = findViewById(R.id.adminCodeLayout)
        adminCodeEditText = findViewById(R.id.adminCodeEditText)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        nameEditText = findViewById(R.id.nameEditText)
        phoneEditText = findViewById(R.id.phoneEditText)
        locationEditText = findViewById(R.id.locationEditText)
        signupButton = findViewById(R.id.signupButton)
        loginLinkText = findViewById(R.id.loginLinkText)
    }
    
    
    private fun setupClickListeners() {
        // Account type change listener
        accountTypeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.adminRadioButton -> {
                    adminCodeLayout.visibility = android.view.View.VISIBLE
                }
                R.id.modelRadioButton -> {
                    adminCodeLayout.visibility = android.view.View.GONE
                    adminCodeEditText.setText("")
                }
            }
        }
        
        // Signup button - create account with email/password
        signupButton.setOnClickListener {
            signUpWithEmailPassword()
        }
        
        // Login link
        loginLinkText.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    
    private fun signUpWithEmailPassword() {
        // Validate form data first
        if (!validateForm()) {
            return
        }
        
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val name = nameEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val location = locationEditText.text.toString().trim()
        val role = if (adminRadioButton.isChecked) UserRole.ADMIN else UserRole.USER
        
        // Show loading
        signupButton.isEnabled = false
        signupButton.text = "Creating Account..."
        
        // Register with REST API
        CoroutineScope(Dispatchers.Main).launch {
            val result = authRepository.register(email, password, name, phone, location, role.name.lowercase())
            
            signupButton.isEnabled = true
            signupButton.text = "Create Account"
            
            result.fold(
                onSuccess = { authResponse ->
                    Toast.makeText(this@SignupActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    // Save user ID for later use
                    ApiClient.setUserId(authResponse.user.id)
                    navigateBasedOnAccountType(role)
                },
                onFailure = { error ->
                    Toast.makeText(this@SignupActivity, "Sign up failed: ${error.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
    
    
    private fun validateForm(): Boolean {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val name = nameEditText.text.toString().trim()
        
        if (email.isEmpty()) {
            emailEditText.error = "Email is required"
            emailEditText.requestFocus()
            return false
        }
        
        if (password.isEmpty()) {
            passwordEditText.error = "Password is required"
            passwordEditText.requestFocus()
            return false
        }
        
        if (password.length < 6) {
            passwordEditText.error = "Password must be at least 6 characters"
            passwordEditText.requestFocus()
            return false
        }
        
        if (name.isEmpty()) {
            nameEditText.error = "Name is required"
            nameEditText.requestFocus()
            return false
        }
        
        if (adminRadioButton.isChecked) {
            val adminCode = adminCodeEditText.text.toString().trim()
            if (adminCode != ADMIN_VERIFICATION_CODE) {
                adminCodeEditText.error = "Invalid admin verification code"
                adminCodeEditText.requestFocus()
                return false
            }
        }
        
        return true
    }
    
    private fun navigateBasedOnAccountType(role: UserRole) {
        if (role == UserRole.ADMIN) {
            // Navigate directly to Admin Dashboard
            val intent = Intent(this, com.example.modelingagency.admin.AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            // Navigate to Main Activity (for Models)
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
