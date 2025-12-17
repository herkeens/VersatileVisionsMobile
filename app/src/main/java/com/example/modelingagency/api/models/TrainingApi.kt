package com.example.modelingagency.api.models

import com.google.gson.annotations.SerializedName

data class TrainingsResponse(
    @SerializedName("trainings")
    val trainings: List<TrainingApi>,
    
    @SerializedName("pagination")
    val pagination: PaginationData
)

data class TrainingResponse(
    @SerializedName("training")
    val training: TrainingApi
)

data class TrainingApi(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("instructor")
    val instructor: Instructor,
    
    @SerializedName("duration")
    val duration: Int,
    
    @SerializedName("durationUnit")
    val durationUnit: String,
    
    @SerializedName("level")
    val level: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("price")
    val price: Price,
    
    @SerializedName("schedule")
    val schedule: Schedule,
    
    @SerializedName("location")
    val location: TrainingLocationApi,
    
    @SerializedName("maxParticipants")
    val maxParticipants: Int? = null,
    
    @SerializedName("requirements")
    val requirements: TrainingRequirements? = null,
    
    @SerializedName("curriculum")
    val curriculum: List<CurriculumItem>? = null,
    
    @SerializedName("images")
    val images: List<TrainingImage>? = null,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("isFeatured")
    val isFeatured: Boolean,
    
    @SerializedName("createdBy")
    val createdBy: UserBasicApi,
    
    @SerializedName("enrolledUsers")
    val enrolledUsers: List<Enrollment>? = null,
    
    @SerializedName("reviews")
    val reviews: List<Review>? = null,
    
    @SerializedName("tags")
    val tags: List<String>? = null,
    
    @SerializedName("materials")
    val materials: List<Material>? = null,
    
    @SerializedName("createdAt")
    val createdAt: String,
    
    @SerializedName("updatedAt")
    val updatedAt: String
)

data class Instructor(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("bio")
    val bio: String? = null,
    
    @SerializedName("experience")
    val experience: String? = null,
    
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null
)

data class Price(
    @SerializedName("amount")
    val amount: Double,
    
    @SerializedName("currency")
    val currency: String,
    
    @SerializedName("type")
    val type: String
)

data class Schedule(
    @SerializedName("startDate")
    val startDate: String,
    
    @SerializedName("endDate")
    val endDate: String? = null,
    
    @SerializedName("timeSlots")
    val timeSlots: List<TimeSlot>? = null
)

data class TimeSlot(
    @SerializedName("day")
    val day: String,
    
    @SerializedName("startTime")
    val startTime: String,
    
    @SerializedName("endTime")
    val endTime: String
)

data class TrainingLocationApi(
    @SerializedName("type")
    val type: String,
    
    @SerializedName("address")
    val address: String? = null,
    
    @SerializedName("city")
    val city: String? = null,
    
    @SerializedName("state")
    val state: String? = null,
    
    @SerializedName("country")
    val country: String? = null,
    
    @SerializedName("onlineLink")
    val onlineLink: String? = null,
    
    @SerializedName("meetingId")
    val meetingId: String? = null
)

data class TrainingRequirements(
    @SerializedName("ageRange")
    val ageRange: AgeRange? = null,
    
    @SerializedName("experience")
    val experience: String? = null,
    
    @SerializedName("equipment")
    val equipment: List<String>? = null,
    
    @SerializedName("prerequisites")
    val prerequisites: List<String>? = null
)

data class CurriculumItem(
    @SerializedName("module")
    val module: String,
    
    @SerializedName("topics")
    val topics: List<String>,
    
    @SerializedName("duration")
    val duration: Int,
    
    @SerializedName("description")
    val description: String
)

data class TrainingImage(
    @SerializedName("url")
    val url: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("uploadedAt")
    val uploadedAt: String
)

data class Enrollment(
    @SerializedName("userId")
    val userId: Any, // Can be String or populated object
    
    @SerializedName("enrolledAt")
    val enrolledAt: String,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("progress")
    val progress: Int,
    
    @SerializedName("completionDate")
    val completionDate: String? = null,
    
    @SerializedName("certificateUrl")
    val certificateUrl: String? = null
)

data class Review(
    @SerializedName("userId")
    val userId: String,
    
    @SerializedName("rating")
    val rating: Int,
    
    @SerializedName("comment")
    val comment: String? = null,
    
    @SerializedName("createdAt")
    val createdAt: String
)

data class Material(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("url")
    val url: String,
    
    @SerializedName("description")
    val description: String
)

// Request models
data class CreateTrainingRequest(
    @SerializedName("title")
    val title: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("instructor")
    val instructor: Instructor,
    
    @SerializedName("duration")
    val duration: Int,
    
    @SerializedName("durationUnit")
    val durationUnit: String,
    
    @SerializedName("level")
    val level: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("price")
    val price: Price,
    
    @SerializedName("schedule")
    val schedule: Schedule,
    
    @SerializedName("location")
    val location: TrainingLocationApi,
    
    @SerializedName("maxParticipants")
    val maxParticipants: Int? = null,
    
    @SerializedName("requirements")
    val requirements: TrainingRequirements? = null,
    
    @SerializedName("curriculum")
    val curriculum: List<CurriculumItem>? = null,
    
    @SerializedName("images")
    val images: List<TrainingImage>? = null,
    
    @SerializedName("tags")
    val tags: List<String>? = null,
    
    @SerializedName("materials")
    val materials: List<Material>? = null
)

data class AddReviewRequest(
    @SerializedName("rating")
    val rating: Int,
    
    @SerializedName("comment")
    val comment: String? = null
)

data class UpdateEnrollmentStatusRequest(
    @SerializedName("status")
    val status: String,
    
    @SerializedName("progress")
    val progress: Int? = null
)
