package com.example.modelingagency.messages

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelingagency.R
import com.example.modelingagency.messages.ChatActivity
import com.example.modelingagency.messages.adapter.ConversationsAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.modelingagency.api.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MessagesActivity : com.example.modelingagency.base.BaseActivity() {
    
    // UI Components
    private lateinit var toolbar: Toolbar
    private lateinit var conversationsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: View
    private lateinit var fabNewMessage: FloatingActionButton
    
    private lateinit var viewModel: MessagesViewModel
    private lateinit var adapter: ConversationsAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messages)
        
        initializeViews()
        setupToolbar()
        setupRecyclerView()
        setupFab()
        setupViewModel()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        conversationsRecyclerView = findViewById(R.id.conversationsRecyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        fabNewMessage = findViewById(R.id.fabNewMessage)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupFab() {
        fabNewMessage.setOnClickListener {
            // Show a simple dialog to start conversation
            showStartConversationDialog()
        }
    }
    
    private fun showStartConversationDialog() {
        // Find a real admin user from the database
        findAndConnectToAdmin()
    }
    
    private fun findAndConnectToAdmin() {
        // Check if user is logged in first
        val userId = ApiClient.getUserId()
        val authToken = ApiClient.getAuthToken()
        
        if (userId == null || authToken == null) {
            println("=== DEBUG: User not logged in, cannot start chat ===")
            Toast.makeText(this, "Please login to start a chat", Toast.LENGTH_SHORT).show()
            return
        }
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                println("=== DEBUG: Starting admin search ===")
                println("Current user ID: $userId")
                println("Auth token available: ${authToken.isNotEmpty()}")
                
                // Get admin users for messaging
                val userRepository = com.example.modelingagency.data.repository.UserRepository()
                val result = userRepository.getAdminUsers()
                result.fold(
                    onSuccess = { admins ->
                        val adminUser = admins.firstOrNull()
                        
                        if (adminUser != null) {
                            println("=== DEBUG: Found admin user: ${adminUser.displayName} (${adminUser.id}) ===")
                            
                            // Start chat with real admin
                            val intent = Intent(this@MessagesActivity, ChatActivity::class.java).apply {
                                putExtra("other_user_id", adminUser.id)
                                putExtra("other_user_name", adminUser.displayName)
                            }
                            startActivity(intent)
                        } else {
                                println("=== DEBUG: No admin users found in database ===")
                                Toast.makeText(this@MessagesActivity, "No admin users available", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onFailure = { exception ->
                            println("=== DEBUG: Failed to load users: ${exception.message} ===")
                            println("=== DEBUG: Exception type: ${exception.javaClass.simpleName} ===")
                            exception.printStackTrace()
                            Toast.makeText(this@MessagesActivity, "Failed to connect to admin: ${exception.message}", Toast.LENGTH_LONG).show()
                        }
                )
            } catch (e: Exception) {
                println("=== DEBUG: Exception finding admin: ${e.message} ===")
                e.printStackTrace()
                Toast.makeText(this@MessagesActivity, "Error finding admin: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun setupRecyclerView() {
        adapter = ConversationsAdapter { conversation ->
            // Handle conversation click - navigate to chat
            val currentUserId = ApiClient.getUserId()
            println("=== DEBUG: Opening conversation ===")
            println("Conversation ID: ${conversation.id}")
            println("Other User: ${conversation.otherUserName}")
            println("Current User ID: $currentUserId")
            
            // The conversation.id is the other user's ID
            val otherUserId = conversation.id
            println("Other User ID: $otherUserId")
            
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("other_user_id", otherUserId)
            intent.putExtra("other_user_name", conversation.otherUserName)
            startActivity(intent)
        }
        
        conversationsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MessagesActivity)
            adapter = this@MessagesActivity.adapter
        }
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[MessagesViewModel::class.java]
        
        viewModel.conversations.observe(this) { conversations ->
            adapter.submitList(conversations)
            emptyStateLayout.visibility = if (conversations.isEmpty()) View.VISIBLE else View.GONE
        }
        
        viewModel.errorMessage.observe(this) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        }
        
        // Check if user is logged in before loading conversations
        val userId = ApiClient.getUserId()
        val authToken = ApiClient.getAuthToken()
        
        if (userId != null && authToken != null) {
            println("=== DEBUG: User is logged in, loading conversations ===")
            println("User ID: $userId")
            println("Auth token available: ${authToken.isNotEmpty()}")
            viewModel.loadConversations()
        } else {
            println("=== DEBUG: User not logged in ===")
            println("User ID: $userId")
            println("Auth token: $authToken")
            Toast.makeText(this, "Please login to view messages", Toast.LENGTH_SHORT).show()
        }
    }
}
