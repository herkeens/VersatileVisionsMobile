package com.example.modelingagency.data.model

import java.util.Date

data class Casting(
    val id: String,
    val title: String,
    val description: String,
    val client: String,
    val location: String,
    val date: Date,
    val time: String,
    val category: CastingCategory,
    val requirements: CastingRequirements? = null,
    val compensation: Compensation,
    val images: List<CastingImage> = emptyList(),
    val status: CastingStatus,
    val isFeatured: Boolean = false,
    val createdBy: User,
    val applications: List<Application> = emptyList(),
    val tags: List<String> = emptyList(),
    val contactInfo: ContactInfo? = null,
    val createdAt: Date,
    val updatedAt: Date
)

enum class CastingCategory {
    FASHION, COMMERCIAL, EDITORIAL, RUNWAY, PHOTOSHOOT, OTHER
}

enum class CastingStatus {
    ACTIVE, PAUSED, COMPLETED, CANCELLED
}

data class CastingRequirements(
    val ageRange: AgeRange? = null,
    val gender: String? = null,
    val height: HeightRange? = null,
    val experience: String? = null,
    val specificRequirements: List<String> = emptyList()
)

data class AgeRange(
    val min: Int? = null,
    val max: Int? = null
)

data class HeightRange(
    val min: String? = null,
    val max: String? = null
)

data class Compensation(
    val type: CompensationType,
    val amount: String? = null,
    val currency: String = "USD"
)

enum class CompensationType {
    PAID, TFP, PORTFOLIO
}

data class CastingImage(
    val url: String,
    val description: String,
    val uploadedAt: Date
)

data class Application(
    val userId: String,
    val appliedAt: Date,
    val status: ApplicationStatus,
    val notes: String? = null
)

enum class ApplicationStatus {
    PENDING, ACCEPTED, REJECTED
}

data class ContactInfo(
    val email: String? = null,
    val phone: String? = null,
    val website: String? = null
)