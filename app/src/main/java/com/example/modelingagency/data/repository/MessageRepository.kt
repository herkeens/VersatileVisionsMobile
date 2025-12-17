package com.example.modelingagency.data.repository

import com.example.modelingagency.BuildConfig
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.api.models.*
import com.example.modelingagency.data.model.Conversation
import com.example.modelingagency.data.model.Message
import com.example.modelingagency.utils.DataConverter.toConversation
import com.example.modelingagency.utils.DataConverter.toMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class MessageRepository {
    
    private val messageApiService = ApiClient.getMessageApiService()
    
    suspend fun getConversations(userId: String): Result<List<Conversation>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = messageApiService.getConversations("Bearer $token")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val conversationsData = response.body()?.data?.conversations ?: emptyList()
                    val conversations = conversationsData.map { it.toConversation() }
                    Result.success(conversations)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch conversations"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getMessages(otherUserId: String, currentUserId: String, limit: Int = 50, skip: Int = 0): Result<List<Message>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = messageApiService.getMessages("Bearer $token", otherUserId, limit, skip)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val messagesData = response.body()?.data?.messages ?: emptyList()
                    val messages = messagesData.map { it.toMessage() }
                    Result.success(messages)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch messages"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun sendMessage(message: Message): Result<Message> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = SendMessageRequest(
                    receiverId = message.receiverId ?: throw Exception("Receiver ID is required"),
                    content = message.content,
                    messageType = when (message.messageType) {
                        com.example.modelingagency.data.model.MessageType.TEXT -> "text"
                        com.example.modelingagency.data.model.MessageType.IMAGE -> "image"
                        com.example.modelingagency.data.model.MessageType.FILE -> "file"
                    },
                    attachmentUrl = message.attachmentUrl,
                    imageUrl = message.imageUrl
                )
                
                val response = messageApiService.sendMessage("Bearer $token", request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val messageData = response.body()?.data?.message
                    if (messageData != null) {
                        val sentMessage = messageData.toMessage()
                        Result.success(sentMessage)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to send message"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun markMessageAsRead(messageId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = messageApiService.markMessageAsRead("Bearer $token", messageId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to mark message as read"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun deleteMessage(messageId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = messageApiService.deleteMessage("Bearer $token", messageId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to delete message"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getUnreadCount(): Result<Int> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = messageApiService.getUnreadCount("Bearer $token")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val unreadCount = response.body()?.data?.unreadCount ?: 0
                    Result.success(unreadCount)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to get unread count"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun markAllMessagesAsRead(userId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = messageApiService.markAllMessagesAsRead("Bearer $token", userId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to mark messages as read"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun uploadChatImage(imageFile: File): String {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("MessageRepository", "=== Upload Chat Image ===")
                android.util.Log.d("MessageRepository", "File: ${imageFile.absolutePath}")
                android.util.Log.d("MessageRepository", "File exists: ${imageFile.exists()}")
                android.util.Log.d("MessageRepository", "File size: ${imageFile.length()} bytes")
                
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    throw Exception("No authentication token")
                }
                android.util.Log.d("MessageRepository", "Token present: ${token.take(20)}...")
                
                val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
                val imagePart = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)
                
                android.util.Log.d("MessageRepository", "Calling upload API...")
                val response = messageApiService.uploadImage("Bearer $token", imagePart)
                
                android.util.Log.d("MessageRepository", "Response code: ${response.code()}")
                android.util.Log.d("MessageRepository", "Response successful: ${response.isSuccessful}")
                android.util.Log.d("MessageRepository", "Response body success: ${response.body()?.success}")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val imageUrl = response.body()?.data?.imageUrl ?: throw Exception("No image URL in response")
                    // Build full URL from base URL
                    val baseUrl = BuildConfig.API_BASE_URL.replace("/api/", "")
                    val fullUrl = if (imageUrl.startsWith("/")) {
                        "$baseUrl$imageUrl"
                    } else {
                        "$baseUrl/$imageUrl"
                    }
                    android.util.Log.d("MessageRepository", "Image uploaded successfully: $fullUrl")
                    fullUrl
                } else {
                    val errorMessage = response.body()?.message ?: response.errorBody()?.string() ?: "Failed to upload image"
                    android.util.Log.e("MessageRepository", "Upload failed: $errorMessage")
                    throw Exception(errorMessage)
                }
            } catch (e: Exception) {
                android.util.Log.e("MessageRepository", "Exception during upload", e)
                throw e
            }
        }
    }
}