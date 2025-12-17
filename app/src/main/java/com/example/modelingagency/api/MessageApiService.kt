package com.example.modelingagency.api

import com.example.modelingagency.api.models.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface MessageApiService {
    
    @GET("messages/conversations")
    suspend fun getConversations(
        @Header("Authorization") token: String
    ): Response<ApiResponse<ConversationsResponse>>
    
    @GET("messages/{userId}")
    suspend fun getMessages(
        @Header("Authorization") token: String,
        @Path("userId") userId: String,
        @Query("limit") limit: Int = 50,
        @Query("skip") skip: Int = 0
    ): Response<ApiResponse<MessagesResponse>>
    
    @POST("messages")
    suspend fun sendMessage(
        @Header("Authorization") token: String,
        @Body request: SendMessageRequest
    ): Response<ApiResponse<MessageResponse>>
    
    @PUT("messages/{messageId}/read")
    suspend fun markMessageAsRead(
        @Header("Authorization") token: String,
        @Path("messageId") messageId: String
    ): Response<ApiResponse<Unit>>
    
    @Multipart
    @POST("messages/upload-image")
    suspend fun uploadImage(
        @Header("Authorization") token: String,
        @Part image: MultipartBody.Part
    ): Response<ApiResponse<ImageUploadResponse>>
    
    @DELETE("messages/{messageId}")
    suspend fun deleteMessage(
        @Header("Authorization") token: String,
        @Path("messageId") messageId: String
    ): Response<ApiResponse<Unit>>
    
    @GET("messages/unread/count")
    suspend fun getUnreadCount(
        @Header("Authorization") token: String
    ): Response<ApiResponse<UnreadCountResponse>>
    
    @POST("messages/{userId}/read-all")
    suspend fun markAllMessagesAsRead(
        @Header("Authorization") token: String,
        @Path("userId") userId: String
    ): Response<ApiResponse<Unit>>
}

data class ImageUploadResponse(
    val imageUrl: String,
    val filename: String,
    val size: Int
)
