package com.example.modelingagency.messages

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modelingagency.data.model.Conversation
import com.example.modelingagency.data.repository.MessageRepository
import com.example.modelingagency.api.ApiClient
import kotlinx.coroutines.launch
import java.util.Date

class MessagesViewModel : ViewModel() {

    private val messageRepository = MessageRepository()

    private val _conversations = MutableLiveData<List<Conversation>>()
    val conversations: LiveData<List<Conversation>> = _conversations

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun loadConversations() {
        val authToken = ApiClient.getAuthToken()
        val userId = ApiClient.getUserId()
        
        if (authToken != null && userId != null) {
            println("=== DEBUG: MessagesViewModel.loadConversations ===")
            println("Auth token available, User ID: $userId")
            _isLoading.value = true
            viewModelScope.launch {
                val result = messageRepository.getConversations(userId)
                _isLoading.value = false
                result.fold(
                    onSuccess = { conversations ->
                        println("=== DEBUG: Loaded ${conversations.size} conversations ===")
                        conversations.forEach { conv ->
                            println("Conversation: ${conv.id} with ${conv.otherUserName}")
                        }
                        _conversations.value = conversations
                    },
                    onFailure = { exception ->
                        println("=== DEBUG: Failed to load conversations: ${exception.message} ===")
                        _errorMessage.value = exception.message ?: "Failed to load conversations"
                    }
                )
            }
        } else {
            println("=== DEBUG: No auth token found ===")
            _errorMessage.value = "No user logged in"
        }
    }
    
    fun createSampleConversations() {
        val authToken = ApiClient.getAuthToken()
        val userId = ApiClient.getUserId()
        
        if (authToken != null && userId != null) {
            viewModelScope.launch {
                try {
                    // Create sample conversations for testing with real admin user IDs
                    val sampleConversations = listOf(
                        com.example.modelingagency.data.model.Conversation(
                            id = "68f28bcd6cbbd90e9c34dd6b", // Real admin user ID
                            otherUserName = "Admin",
                            lastMessage = com.example.modelingagency.data.model.Message(
                                id = "msg1",
                                senderId = "68f28bcd6cbbd90e9c34dd6b",
                                receiverId = userId,
                                content = "Welcome to our modeling agency! How can I help you today?",
                                messageType = com.example.modelingagency.data.model.MessageType.TEXT,
                                createdAt = Date(System.currentTimeMillis() - 3600000), // 1 hour ago
                                updatedAt = Date(System.currentTimeMillis() - 3600000)
                            ),
                            unreadCount = 1,
                            updatedAt = Date(System.currentTimeMillis() - 3600000)
                        )
                    )
                    
                    _conversations.value = sampleConversations
                } catch (e: Exception) {
                    _errorMessage.value = "Failed to create sample conversations: ${e.message}"
                }
            }
        }
    }
}
