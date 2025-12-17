package com.example.modelingagency.data.model

import java.util.Date

data class Training(
    val id: String,
    val title: String,
    val description: String,
    val instructor: Instructor,
    val duration: Int,
    val durationUnit: DurationUnit,
    val level: TrainingLevel,
    val category: TrainingCategory,
    val price: Price,
    val schedule: TrainingSchedule,
    val location: TrainingLocation,
    val maxParticipants: Int? = null,
    val requirements: TrainingRequirements? = null,
    val curriculum: List<CurriculumItem> = emptyList(),
    val images: List<TrainingImage> = emptyList(),
    val status: TrainingStatus,
    val isFeatured: Boolean = false,
    val createdBy: User,
    val enrolledUsers: List<Enrollment> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val tags: List<String> = emptyList(),
    val materials: List<Material> = emptyList(),
    val createdAt: Date,
    val updatedAt: Date
)

data class Instructor(
    val name: String,
    val bio: String? = null,
    val experience: String? = null,
    val profileImageUrl: String? = null
)

enum class DurationUnit {
    MINUTES, HOURS, DAYS, WEEKS
}

enum class TrainingLevel {
    BEGINNER, INTERMEDIATE, ADVANCED
}

enum class TrainingCategory {
    MODELING, PHOTOGRAPHY, FASHION, BUSINESS, FITNESS, MAKEUP, RUNWAY, ACTING, COMMUNICATION, OTHER
}

data class Price(
    val amount: Double,
    val currency: String,
    val type: PriceType
)

enum class PriceType {
    FREE, PAID
}

data class TrainingSchedule(
    val startDate: Date,
    val endDate: Date? = null,
    val timeSlots: List<TimeSlot> = emptyList()
)

data class TimeSlot(
    val day: String,
    val startTime: String,
    val endTime: String
)

data class TrainingLocation(
    val type: LocationType,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    val onlineLink: String? = null,
    val meetingId: String? = null
)

enum class LocationType {
    PHYSICAL, ONLINE, HYBRID
}

data class TrainingRequirements(
    val ageRange: AgeRange? = null,
    val experience: String? = null,
    val equipment: List<String> = emptyList(),
    val prerequisites: List<String> = emptyList()
)

data class CurriculumItem(
    val module: String,
    val topics: List<String>,
    val duration: Int,
    val description: String
)

data class TrainingImage(
    val url: String,
    val description: String,
    val uploadedAt: Date
)

data class Enrollment(
    val userId: String,
    val enrolledAt: Date,
    val status: EnrollmentStatus,
    val progress: Int = 0,
    val completionDate: Date? = null,
    val certificateUrl: String? = null
)

enum class EnrollmentStatus {
    ENROLLED, COMPLETED, DROPPED
}

data class Review(
    val userId: String,
    val rating: Int,
    val comment: String? = null,
    val createdAt: Date
)

data class Material(
    val name: String,
    val type: String,
    val url: String,
    val description: String
)

enum class TrainingStatus {
    DRAFT, PUBLISHED, ARCHIVED, CANCELLED
}