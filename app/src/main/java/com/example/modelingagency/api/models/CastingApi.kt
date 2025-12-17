package com.example.modelingagency.api.models

import com.google.gson.annotations.SerializedName

data class CastingsResponse(
    @SerializedName("castings")
    val castings: List<CastingApi>,
    
    @SerializedName("pagination")
    val pagination: PaginationData
)

data class CastingResponse(
    @SerializedName("casting")
    val casting: CastingApi
)

data class CastingApi(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("client")
    val client: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("date")
    val date: String,
    
    @SerializedName("time")
    val time: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("requirements")
    val requirements: Requirements? = null,
    
    @SerializedName("compensation")
    val compensation: Compensation,
    
    @SerializedName("images")
    val images: List<CastingImage>? = null,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("isFeatured")
    val isFeatured: Boolean,
    
    @SerializedName("createdBy")
    val createdBy: UserBasicApi,
    
    @SerializedName("applications")
    val applications: List<Application>? = null,
    
    @SerializedName("tags")
    val tags: List<String>? = null,
    
    @SerializedName("contactInfo")
    val contactInfo: ContactInfo? = null,
    
    @SerializedName("createdAt")
    val createdAt: String,
    
    @SerializedName("updatedAt")
    val updatedAt: String
)

data class Requirements(
    @SerializedName("ageRange")
    val ageRange: AgeRange? = null,
    
    @SerializedName("gender")
    val gender: String? = null,
    
    @SerializedName("height")
    val height: HeightRange? = null,
    
    @SerializedName("experience")
    val experience: String? = null,
    
    @SerializedName("specificRequirements")
    val specificRequirements: List<String>? = null
)

data class AgeRange(
    @SerializedName("min")
    val min: Int? = null,
    
    @SerializedName("max")
    val max: Int? = null
)

data class HeightRange(
    @SerializedName("min")
    val min: String? = null,
    
    @SerializedName("max")
    val max: String? = null
)

data class Compensation(
    @SerializedName("type")
    val type: String,
    
    @SerializedName("amount")
    val amount: String? = null,
    
    @SerializedName("currency")
    val currency: String
)

data class CastingImage(
    @SerializedName("url")
    val url: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("uploadedAt")
    val uploadedAt: String
)

data class Application(
    @SerializedName("userId")
    val userId: Any, // Can be String or populated object
    
    @SerializedName("appliedAt")
    val appliedAt: String,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("notes")
    val notes: String? = null
)

data class ContactInfo(
    @SerializedName("email")
    val email: String? = null,
    
    @SerializedName("phone")
    val phone: String? = null,
    
    @SerializedName("website")
    val website: String? = null
)

data class CastingApplicationsResponse(
    @SerializedName("castingId")
    val castingId: String,
    @SerializedName("castingTitle")
    val castingTitle: String,
    @SerializedName("applications")
    val applications: List<CastingApplicationEntry>
)

data class CastingApplicationEntry(
    @SerializedName("userId")
    val userId: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null,
    @SerializedName("appliedAt")
    val appliedAt: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("notes")
    val notes: String? = null
)

// Request models
data class CreateCastingRequest(
    @SerializedName("title")
    val title: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("client")
    val client: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("date")
    val date: String,
    
    @SerializedName("time")
    val time: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("requirements")
    val requirements: Requirements? = null,
    
    @SerializedName("compensation")
    val compensation: Compensation,
    
    @SerializedName("images")
    val images: List<CastingImage>? = null,
    
    @SerializedName("tags")
    val tags: List<String>? = null,
    
    @SerializedName("contactInfo")
    val contactInfo: ContactInfo? = null
)

data class ApplyToCastingRequest(
    @SerializedName("notes")
    val notes: String? = null
)

data class UpdateApplicationStatusRequest(
    @SerializedName("status")
    val status: String,
    
    @SerializedName("notes")
    val notes: String? = null
)
