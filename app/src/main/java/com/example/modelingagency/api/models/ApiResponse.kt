package com.example.modelingagency.api.models

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: T? = null,
    
    @SerializedName("error")
    val error: String? = null
)

data class PaginationData(
    @SerializedName("currentPage")
    val currentPage: Int,
    
    @SerializedName("totalPages")
    val totalPages: Int,
    
    @SerializedName("totalCastings")
    val totalCastings: Int? = null,
    
    @SerializedName("totalTrainings")
    val totalTrainings: Int? = null,
    
    @SerializedName("totalUsers")
    val totalUsers: Int? = null,
    
    @SerializedName("hasNext")
    val hasNext: Boolean,
    
    @SerializedName("hasPrev")
    val hasPrev: Boolean
)
