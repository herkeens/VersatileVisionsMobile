package com.example.modelingagency.data.model

import java.util.Date

data class Message(
    val id: String,
    val senderId: String,
    val receiverId: String?,
    val content: String,
    val messageType: MessageType,
    val attachmentUrl: String? = null,
    val imageUrl: String? = null,
    val isRead: Boolean = false,
    val readAt: Date? = null,
    val isDeleted: Boolean = false,
    val deletedAt: Date? = null,
    val createdAt: Date,
    val updatedAt: Date
)

enum class MessageType {
    TEXT, IMAGE, FILE
}

data class Conversation(
    val id: String,
    val otherUserName: String,
    val otherUserProfileImageUrl: String? = null,
    val lastMessage: Message,
    val unreadCount: Int = 0,
    val updatedAt: Date
)