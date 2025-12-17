package com.example.modelingagency.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val castingId: String? = null,
    val trainingId: String? = null,
    val applicationType: String, // "casting" or "training"
    val status: String = "pending", // "pending", "approved", "rejected"
    val message: String? = null,
    val isSynced: Boolean = false, // Track sync status
    val lastModified: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
