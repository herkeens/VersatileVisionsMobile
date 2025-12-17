package com.example.modelingagency.data.model

import java.util.Date

data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val profileImageUrl: String? = null,
    val role: UserRole,
    val isActive: Boolean = true,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val height: String? = null,
    val weight: String? = null,
    val measurements: Measurements? = null,
    val eyeColor: String? = null,
    val hairColor: String? = null,
    val experience: ExperienceLevel,
    val location: Location? = null,
    val bio: String? = null,
    val socialMedia: SocialMedia? = null,
    val portfolio: List<PortfolioItem> = emptyList(),
    val lastLogin: Date? = null,
    val createdAt: Date,
    val updatedAt: Date
)

enum class UserRole {
    USER, ADMIN
}

enum class ExperienceLevel {
    BEGINNER, INTERMEDIATE, ADVANCED
}

data class Measurements(
    val chest: String? = null,
    val waist: String? = null,
    val hips: String? = null,
    val bust: String? = null,
    val cup: String? = null,
    val collar: String? = null,
    val suit: String? = null,
    val shoe: String? = null
)

data class Location(
    val city: String? = null,
    val state: String? = null,
    val country: String? = null
)

data class SocialMedia(
    val instagram: String? = null,
    val facebook: String? = null,
    val twitter: String? = null,
    val website: String? = null
)

data class PortfolioItem(
    val id: String,
    val imageUrl: String, // Main/primary image URL
    val imageUrls: List<String> = emptyList(), // All uploaded image URLs
    val description: String,
    val category: String,
    val height: String? = null,
    val chest: String? = null,
    val bust: String? = null,
    val cup: String? = null,
    val waist: String? = null,
    val hips: String? = null,
    val collar: String? = null,
    val suit: String? = null,
    val shoe: String? = null,
    val hairColor: String? = null,
    val eyeColor: String? = null,
    val instagram: String? = null,
    val uploadedAt: Date
)