package com.example.modelingagency.api.models

import com.google.gson.annotations.SerializedName

data class UserResponse(
    @SerializedName("user")
    val user: UserApi
)

data class AddPortfolioRequest(
    @SerializedName("imageUrl")
    val imageUrl: String,
    
    @SerializedName("imageUrls")
    val imageUrls: List<String>? = null,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("category")
    val category: String? = "general",
    
    @SerializedName("height")
    val height: String? = null,
    
    @SerializedName("chest")
    val chest: String? = null,
    
    @SerializedName("bust")
    val bust: String? = null,
    
    @SerializedName("cup")
    val cup: String? = null,
    
    @SerializedName("waist")
    val waist: String? = null,
    
    @SerializedName("hips")
    val hips: String? = null,
    
    @SerializedName("collar")
    val collar: String? = null,
    
    @SerializedName("suit")
    val suit: String? = null,
    
    @SerializedName("shoe")
    val shoe: String? = null,
    
    @SerializedName("hairColor")
    val hairColor: String? = null,
    
    @SerializedName("eyeColor")
    val eyeColor: String? = null,
    
    @SerializedName("instagram")
    val instagram: String? = null
)

data class UsersResponse(
    @SerializedName("users")
    val users: List<UserApi>,
    
    @SerializedName("pagination")
    val pagination: PaginationData
)

// Simplified user info for casting responses
data class UserBasicApi(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("displayName")
    val displayName: String,
    
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null
)

data class UserApi(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String,
    
    @SerializedName("email")
    val email: String? = null,
    
    @SerializedName("displayName")
    val displayName: String,
    
    @SerializedName("firstName")
    val firstName: String? = null,
    
    @SerializedName("lastName")
    val lastName: String? = null,
    
    @SerializedName("phone")
    val phone: String? = null,
    
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null,
    
    @SerializedName("role")
    val role: String,
    
    @SerializedName("isActive")
    val isActive: Boolean? = null,
    
    @SerializedName("dateOfBirth")
    val dateOfBirth: String? = null,
    
    @SerializedName("gender")
    val gender: String? = null,
    
    @SerializedName("height")
    val height: String? = null,
    
    @SerializedName("weight")
    val weight: String? = null,
    
    @SerializedName("measurements")
    val measurements: Measurements? = null,
    
    @SerializedName("eyeColor")
    val eyeColor: String? = null,
    
    @SerializedName("hairColor")
    val hairColor: String? = null,
    
    @SerializedName("experience")
    val experience: String,
    
    @SerializedName("location")
    val location: Location? = null,
    
    @SerializedName("bio")
    val bio: String? = null,
    
    @SerializedName("socialMedia")
    val socialMedia: SocialMedia? = null,
    
    @SerializedName("portfolio")
    val portfolio: List<PortfolioItem>? = null,
    
    @SerializedName("lastLogin")
    val lastLogin: String,
    
    @SerializedName("createdAt")
    val createdAt: String,
    
    @SerializedName("updatedAt")
    val updatedAt: String
)

data class Measurements(
    @SerializedName("chest")
    val chest: String? = null,
    
    @SerializedName("waist")
    val waist: String? = null,
    
    @SerializedName("hips")
    val hips: String? = null,
    
    @SerializedName("bust")
    val bust: String? = null,
    
    @SerializedName("cup")
    val cup: String? = null,
    
    @SerializedName("collar")
    val collar: String? = null,
    
    @SerializedName("suit")
    val suit: String? = null,
    
    @SerializedName("shoe")
    val shoe: String? = null
)

data class Location(
    @SerializedName("city")
    val city: String? = null,
    
    @SerializedName("state")
    val state: String? = null,
    
    @SerializedName("country")
    val country: String? = null
)

data class SocialMedia(
    @SerializedName("instagram")
    val instagram: String? = null,
    
    @SerializedName("facebook")
    val facebook: String? = null,
    
    @SerializedName("twitter")
    val twitter: String? = null,
    
    @SerializedName("website")
    val website: String? = null
)

data class PortfolioItem(
    @SerializedName("_id")
    val id: String,
    
    @SerializedName("imageUrl")
    val imageUrl: String,
    
    @SerializedName("imageUrls")
    val imageUrls: List<String>? = null,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("height")
    val height: String? = null,
    
    @SerializedName("chest")
    val chest: String? = null,
    
    @SerializedName("bust")
    val bust: String? = null,
    
    @SerializedName("cup")
    val cup: String? = null,
    
    @SerializedName("waist")
    val waist: String? = null,
    
    @SerializedName("hips")
    val hips: String? = null,
    
    @SerializedName("collar")
    val collar: String? = null,
    
    @SerializedName("suit")
    val suit: String? = null,
    
    @SerializedName("shoe")
    val shoe: String? = null,
    
    @SerializedName("hairColor")
    val hairColor: String? = null,
    
    @SerializedName("eyeColor")
    val eyeColor: String? = null,
    
    @SerializedName("instagram")
    val instagram: String? = null,
    
    @SerializedName("uploadedAt")
    val uploadedAt: String
)

// Request models
data class RegisterRequest(
    @SerializedName("email")
    val email: String,
    
    @SerializedName("password")
    val password: String,
    
    @SerializedName("displayName")
    val displayName: String,
    
    @SerializedName("firstName")
    val firstName: String? = null,
    
    @SerializedName("lastName")
    val lastName: String? = null,
    
    @SerializedName("phone")
    val phone: String? = null,
    
    @SerializedName("location")
    val location: String? = null,
    
    @SerializedName("role")
    val role: String
)

data class LoginRequest(
    @SerializedName("email")
    val email: String,
    
    @SerializedName("password")
    val password: String
)

data class ChangePasswordRequest(
    @SerializedName("currentPassword")
    val currentPassword: String,
    
    @SerializedName("newPassword")
    val newPassword: String
)

data class AuthResponse(
    @SerializedName("user")
    val user: UserApi,
    
    @SerializedName("token")
    val token: String,
    
    @SerializedName("refreshToken")
    val refreshToken: String
)
