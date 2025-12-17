package com.example.modelingagency.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trainings")
data class TrainingEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val instructor: String,
    val date: Long, // Date as timestamp
    val time: String,
    val duration: String,
    val locationType: String, // "physical", "online", "hybrid"
    val locationAddress: String?,
    val locationCity: String?,
    val locationState: String?,
    val locationCountry: String?,
    val onlineLink: String?,
    val meetingId: String?,
    val maxParticipants: Int,
    val requirements: String?,
    val isActive: Boolean,
    val isSynced: Boolean = false, // Track sync status
    val lastModified: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
