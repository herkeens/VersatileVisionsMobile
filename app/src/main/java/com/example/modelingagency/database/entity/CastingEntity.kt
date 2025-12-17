package com.example.modelingagency.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "castings")
data class CastingEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val client: String,
    val location: String,
    val date: Long, // Date as timestamp
    val time: String,
    val category: String,
    val compensationType: String,
    val compensationAmount: Double?,
    val compensationCurrency: String?,
    val requirements: String?,
    val isActive: Boolean,
    val isSynced: Boolean = false, // Track sync status
    val lastModified: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
