package com.example.modelingagency.api.models

import com.google.gson.annotations.SerializedName

data class ConversationsResponse(
    @SerializedName("conversations")
    val conversations: List<ConversationApi>
)

data class MessagesResponse(
    @SerializedName("messages")
    val messages: List<MessageApi>,
    
    @SerializedName("otherUser")
    val otherUser: UserApi
)

data class MessageResponse(
    @SerializedName("message")
    val message: MessageApi
)

data class UnreadCountResponse(
    @SerializedName("unreadCount")
    val unreadCount: Int
)

data class ConversationApi(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("otherUser")
    val otherUser: UserApi,
    
    @SerializedName("lastMessage")
    val lastMessage: MessageApi,
    
    @SerializedName("unreadCount")
    val unreadCount: Int
)

data class MessageUserApi(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("displayName")
    val displayName: String,
    
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null
)

data class MessageApi(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("senderId")
    val senderId: Any, // Can be String or MessageUserApi object
    
    @SerializedName("receiverId")
    val receiverId: Any, // Can be String or MessageUserApi object
    
    @SerializedName("content")
    val content: String,
    
    @SerializedName("messageType")
    val messageType: String,
    
    @SerializedName("attachmentUrl")
    val attachmentUrl: String? = null,
    
    @SerializedName("imageUrl")
    val imageUrl: String? = null,
    
    @SerializedName("isRead")
    val isRead: Boolean,
    
    @SerializedName("readAt")
    val readAt: String? = null,
    
    @SerializedName("isDeleted")
    val isDeleted: Boolean,
    
    @SerializedName("deletedAt")
    val deletedAt: String? = null,
    
    @SerializedName("createdAt")
    val createdAt: String,
    
    @SerializedName("updatedAt")
    val updatedAt: String
)

// Request models
data class SendMessageRequest(
    @SerializedName("receiverId")
    val receiverId: String,
    
    @SerializedName("content")
    val content: String,
    
    @SerializedName("messageType")
    val messageType: String = "text",
    
    @SerializedName("attachmentUrl")
    val attachmentUrl: String? = null,
    
    @SerializedName("imageUrl")
    val imageUrl: String? = null
)
