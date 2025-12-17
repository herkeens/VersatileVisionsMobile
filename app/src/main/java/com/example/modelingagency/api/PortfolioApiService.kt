package com.example.modelingagency.api

import com.example.modelingagency.api.models.AddPortfolioRequest
import com.example.modelingagency.api.models.ApiResponse
import com.example.modelingagency.api.models.UserResponse
import retrofit2.Response
import retrofit2.http.*

interface PortfolioApiService {
    
    @POST("users/{userId}/portfolio")
    suspend fun addPortfolioItem(
        @Header("Authorization") token: String,
        @Path("userId") userId: String,
        @Body request: AddPortfolioRequest
    ): Response<ApiResponse<UserResponse>>
    
    @DELETE("users/{userId}/portfolio/{imageId}")
    suspend fun removePortfolioItem(
        @Header("Authorization") token: String,
        @Path("userId") userId: String,
        @Path("imageId") imageId: String
    ): Response<ApiResponse<UserResponse>>
}
