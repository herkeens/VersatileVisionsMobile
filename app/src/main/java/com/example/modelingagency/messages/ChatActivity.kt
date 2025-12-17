package com.example.modelingagency.messages

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.modelingagency.R
import com.example.modelingagency.data.model.Conversation
import com.example.modelingagency.data.model.Message
import com.example.modelingagency.data.model.MessageType
import com.example.modelingagency.data.model.User
import com.example.modelingagency.data.repository.MessageRepository
import com.example.modelingagency.data.repository.UserRepository
import com.example.modelingagency.messages.adapter.MessagesAdapter
import com.example.modelingagency.api.ApiClient
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.Date

class ChatActivity : com.example.modelingagency.base.BaseActivity() {

    companion object {
        private const val TAG = "ChatActivity"
    }

    private lateinit var backButton: ImageView
    private lateinit var profileImageView: CircleImageView
    private lateinit var userNameText: TextView
    private lateinit var userStatusText: TextView
    private lateinit var moreButton: ImageView
    private lateinit var messagesRecyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var imagePickerButton: ImageView
    private lateinit var messageInput: EditText
    private lateinit var sendButton: ImageView

    private val messageRepository = MessageRepository()
    private val userRepository = UserRepository()
    
    private var conversationId: String? = null
    private var otherUserId: String? = null
    private var otherUser: User? = null
    private var messages = mutableListOf<Message>()
    private lateinit var messagesAdapter: MessagesAdapter
    
    // Image picker launcher
    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { imageUri ->
                uploadImageAndSendMessage(imageUri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)
        
        initializeViews()
        setupClickListeners()
        loadConversationData()
        setupRecyclerView()
    }

    private fun initializeViews() {
        backButton = findViewById(R.id.backButton)
        profileImageView = findViewById(R.id.profileImageView)
        userNameText = findViewById(R.id.userNameText)
        userStatusText = findViewById(R.id.userStatusText)
        moreButton = findViewById(R.id.moreButton)
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        imagePickerButton = findViewById(R.id.imagePickerButton)
        messageInput = findViewById(R.id.messageInput)
        sendButton = findViewById(R.id.sendButton)
    }

    private fun setupClickListeners() {
        backButton.setOnClickListener {
            onBackPressed()
        }

        sendButton.setOnClickListener {
            sendMessage()
        }
        
        imagePickerButton.setOnClickListener {
            pickImage()
        }

        moreButton.setOnClickListener {
            // Show more options (block user, report, etc.)
            Toast.makeText(this, "More options coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadConversationData() {
        conversationId = intent.getStringExtra("conversation_id")
        otherUserId = intent.getStringExtra("other_user_id")

        if (otherUserId == null) {
            Toast.makeText(this, "Invalid conversation", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Load other user's information
        loadOtherUserInfo()
        
        // Load messages
        loadMessages()
    }

    private fun loadOtherUserInfo() {
        otherUserId?.let { userId ->
            println("=== DEBUG: loadOtherUserInfo called ===")
            println("Looking for user ID: $userId")
            println("Current user ID: ${ApiClient.getUserId()}")
            
            // For admin users, always use fallback to ensure correct name
            if (userId.contains("admin") || userId == "68f28bcd6cbbd90e9c34dd6b") {
                println("=== DEBUG: Using fallback user for admin ID: $userId ===")
                createFallbackUser(userId)
                return
            }
            
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val result = userRepository.getUserById(userId)
                    result.fold(
                        onSuccess = { user ->
                            println("=== DEBUG: Successfully loaded user from database ===")
                            println("User: ${user.displayName} (${user.id}) - ${user.role}")
                            
                            // Double-check: if this is supposed to be admin but we got a different user, use fallback
                            if ((userId.contains("admin") || userId == "68f28bcd6cbbd90e9c34dd6b") && user.role != com.example.modelingagency.data.model.UserRole.ADMIN) {
                                println("=== DEBUG: Expected admin but got ${user.role}, using fallback ===")
                                createFallbackUser(userId)
                            } else {
                                otherUser = user
                                updateUserInfo(user)
                            }
                        },
                        onFailure = { exception ->
                            println("=== DEBUG: Failed to load user from database: ${exception.message} ===")
                            // If user doesn't exist, create a fallback user
                            createFallbackUser(userId)
                        }
                    )
                } catch (e: Exception) {
                    println("=== DEBUG: Exception loading user: ${e.message} ===")
                    // If there's an error, create a fallback user
                    createFallbackUser(userId)
                }
            }
        }
    }
    
    private fun createFallbackUser(userId: String) {
        // Create a fallback user object for demo purposes
        val fallbackUser = when {
            userId.contains("admin") || userId == "68f28bcd6cbbd90e9c34dd6b" || userId == "68f21d4473f334d80d17e215" -> {
                User(
                    id = userId,
                    email = "admin@modelingagency.com",
                    displayName = intent.getStringExtra("other_user_name") ?: "Admin",
                    role = com.example.modelingagency.data.model.UserRole.ADMIN,
                    profileImageUrl = null,
                    experience = com.example.modelingagency.data.model.ExperienceLevel.ADVANCED,
                    createdAt = java.util.Date(),
                    updatedAt = java.util.Date()
                )
            }
            else -> {
                User(
                    id = userId,
                    email = "user@modelingagency.com",
                    displayName = "User",
                    role = com.example.modelingagency.data.model.UserRole.USER,
                    profileImageUrl = null,
                    experience = com.example.modelingagency.data.model.ExperienceLevel.BEGINNER,
                    createdAt = java.util.Date(),
                    updatedAt = java.util.Date()
                )
            }
        }
        
        otherUser = fallbackUser
        updateUserInfo(fallbackUser)
    }

    private fun updateUserInfo(user: User) {
        println("=== DEBUG: updateUserInfo called ===")
        println("User ID: ${user.id}")
        println("User Name: ${user.displayName}")
        println("User Role: ${user.role}")
        println("Current User ID: ${ApiClient.getUserId()}")
        println("Other User ID: $otherUserId")
        
        // Make sure we're showing the OTHER user's name, not current user's name
        userNameText.text = user.displayName
        
        // Load profile image
        user.profileImageUrl?.let { imageUrl ->
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_profile_placeholder)
                .error(R.drawable.ic_profile_placeholder)
                .into(profileImageView)
        }

        // Set status (you can implement online/offline status later)
        userStatusText.text = "Online"
    }

    private fun loadMessages() {
        println("=== DEBUG: loadMessages called ===")
        println("Conversation ID: $conversationId")
        val currentUserId = ApiClient.getUserId()
        val isAuthenticated = ApiClient.getAuthToken() != null
        println("Current User: $currentUserId")
        println("Is Authenticated: $isAuthenticated")
        
        otherUserId?.let { otherId ->
            if (currentUserId != null) {
                println("=== DEBUG: Loading messages with user: $otherId ===")
                CoroutineScope(Dispatchers.Main).launch {
                    try {
                        val result = messageRepository.getMessages(otherId, currentUserId)
                        result.fold(
                            onSuccess = { messageList ->
                                println("=== DEBUG: Loaded ${messageList.size} messages ===")
                                messageList.forEach { msg ->
                                    println("Message: ${msg.content} from ${msg.senderId} at ${msg.createdAt}")
                                }
                                
                                // Only update if we have messages from API
                                if (messageList.isNotEmpty()) {
                                    messages.clear()
                                    messages.addAll(messageList)
                                }
                                
                                println("=== DEBUG: Updated messages list ===")
                                println("Messages count: ${messages.size}")
                                messages.forEach { msg ->
                                    println("Message: '${msg.content}' from ${msg.senderId}")
                                }
                                
                                messagesAdapter.notifyDataSetChanged()
                                println("=== DEBUG: Adapter notified of data change ===")
                                
                                // Scroll to bottom
                                if (messages.isNotEmpty()) {
                                    messagesRecyclerView.scrollToPosition(messages.size - 1)
                                }
                                
                                // Show/hide empty state
                                emptyStateLayout.visibility = if (messages.isEmpty()) {
                                    android.view.View.VISIBLE
                                } else {
                                    android.view.View.GONE
                                }
                            },
                            onFailure = { exception ->
                                println("=== DEBUG: Failed to load messages: ${exception.message} ===")
                                Toast.makeText(this@ChatActivity, "Failed to load messages: ${exception.message}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } catch (e: Exception) {
                        println("=== DEBUG: Exception loading messages: ${e.message} ===")
                        Toast.makeText(this@ChatActivity, "Error loading messages: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                println("=== DEBUG: No current user, cannot load messages ===")
            }
        } ?: run {
            println("=== DEBUG: No other user ID, cannot load messages ===")
        }
    }

    private fun setupRecyclerView() {
        messagesAdapter = MessagesAdapter(messages) { message ->
            // Handle message click if needed
        }
        
        messagesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity).apply {
                stackFromEnd = true
            }
            adapter = messagesAdapter
        }
    }

    private fun sendMessage() {
        val messageText = messageInput.text.toString().trim()
        if (messageText.isEmpty()) {
            return
        }

        val currentUserId = ApiClient.getUserId()
        Log.d(TAG, "sendMessage - currentUserId: $currentUserId")
        if (currentUserId == null) {
            Toast.makeText(this, "Please login to send messages", Toast.LENGTH_SHORT).show()
            return
        }

        otherUserId?.let { receiverId ->
            val message = Message(
                id = System.currentTimeMillis().toString(),
                senderId = currentUserId,
                receiverId = receiverId,
                content = messageText,
                messageType = MessageType.TEXT,
                isRead = false,
                createdAt = Date(),
                updatedAt = Date()
            )

            // Clear input
            messageInput.text.clear()

            // Send message
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    // Debug: Print message details
                    println("=== DEBUG: Sending message ===")
                    println("Sender ID: $currentUserId")
                    println("Receiver ID: $receiverId")
                    println("Message: $messageText")
                    println("Conversation ID: ${conversationId ?: "Will create new"}")
                    
                    val result = messageRepository.sendMessage(message)
                    result.fold(
                        onSuccess = { sentMessage ->
                            // Message sent successfully
                            println("=== DEBUG: Message sent successfully ===")
                            println("Message ID: ${sentMessage.id}")
                            
                            // Add message to local list immediately and update UI
                            messages.add(sentMessage)
                            messagesAdapter.notifyItemInserted(messages.size - 1)
                            
                            // Hide empty state if it was showing
                            emptyStateLayout.visibility = android.view.View.GONE
                            
                            // Scroll to bottom to show the new message
                            messagesRecyclerView.post {
                                messagesRecyclerView.scrollToPosition(messages.size - 1)
                            }
                            
                            // Don't call loadMessages() as it might overwrite our local message
                        },
                        onFailure = { exception ->
                            println("=== DEBUG: Failed to send message ===")
                            println("Error: ${exception.message}")
                            
                            Toast.makeText(this@ChatActivity, "Failed to send message: ${exception.message}", Toast.LENGTH_SHORT).show()
                            // Restore message text
                            messageInput.setText(messageText)
                        }
                    )
                } catch (e: Exception) {
                    println("=== DEBUG: Exception sending message ===")
                    println("Error: ${e.message}")
                    
                    Toast.makeText(this@ChatActivity, "Error sending message: ${e.message}", Toast.LENGTH_SHORT).show()
                    // Restore message text
                    messageInput.setText(messageText)
                }
            }
        }
    }
    
    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    private fun uploadImageAndSendMessage(imageUri: Uri) {
        val currentUserId = ApiClient.getUserId()
        if (currentUserId == null) {
            Toast.makeText(this, "Please login to send images", Toast.LENGTH_SHORT).show()
            return
        }
        
        otherUserId?.let { receiverId ->
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    Log.d(TAG, "=== Uploading Image ===")
                    Log.d(TAG, "Image URI: $imageUri")
                    Toast.makeText(this@ChatActivity, "Uploading image...", Toast.LENGTH_SHORT).show()
                    
                    // Convert URI to File using a more reliable method
                    val file = uriToFile(imageUri)
                    Log.d(TAG, "File path: ${file.absolutePath}")
                    Log.d(TAG, "File exists: ${file.exists()}")
                    Log.d(TAG, "File size: ${file.length()} bytes")
                    
                    if (!file.exists() || file.length() == 0L) {
                        throw Exception("File not found or empty")
                    }
                    
                    // Upload image to server
                    val imageUrl = messageRepository.uploadChatImage(file)
                    Log.d(TAG, "Image uploaded successfully: $imageUrl")
                    
                    // Send message with image
                    val message = Message(
                        id = System.currentTimeMillis().toString(),
                        senderId = currentUserId,
                        receiverId = receiverId,
                        content = "📷 Photo", // Placeholder text with emoji
                        messageType = MessageType.IMAGE,
                        imageUrl = imageUrl,
                        isRead = false,
                        createdAt = Date(),
                        updatedAt = Date()
                    )
                    
                    Log.d(TAG, "Sending message with image...")
                    val result = messageRepository.sendMessage(message)
                    result.fold(
                        onSuccess = { sentMessage ->
                            Log.d(TAG, "Image message sent successfully")
                            messages.add(sentMessage)
                            messagesAdapter.notifyItemInserted(messages.size - 1)
                            emptyStateLayout.visibility = android.view.View.GONE
                            messagesRecyclerView.post {
                                messagesRecyclerView.scrollToPosition(messages.size - 1)
                            }
                            Toast.makeText(this@ChatActivity, "Image sent!", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { exception ->
                            Log.e(TAG, "Failed to send image message", exception)
                            Toast.makeText(this@ChatActivity, "Failed to send image: ${exception.message}", Toast.LENGTH_SHORT).show()
                        }
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error uploading image", e)
                    Toast.makeText(this@ChatActivity, "Error uploading image: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    private fun uriToFile(uri: Uri): File {
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw Exception("Cannot open input stream from URI")

        // Get the original file extension from URI
        val originalExtension = getFileExtension(uri)
        val extension = if (originalExtension.isNotEmpty()) ".$originalExtension" else ".jpg"
        
        val tempFile = File(cacheDir, "chat_image_${System.currentTimeMillis()}$extension")
        tempFile.outputStream().use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()

        return tempFile
    }
    
    private fun getFileExtension(uri: Uri): String {
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val displayNameIndex = it.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                if (displayNameIndex >= 0) {
                    val displayName = it.getString(displayNameIndex)
                    if (displayName != null && displayName.contains(".")) {
                        return displayName.substringAfterLast(".", "")
                    }
                }
            }
        }
        return ""
    }
    
    private fun getFilePathFromUri(uri: Uri): String {
        var filePath = ""
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndex(MediaStore.Images.Media.DATA)
                filePath = it.getString(columnIndex)
            }
        }
        return filePath
    }

    @SuppressLint("GestureBackNavigation")
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}