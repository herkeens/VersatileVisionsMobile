package com.example.modelingagency.api

import com.example.modelingagency.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface TrainingApiService {
    
    @GET("trainings")
    suspend fun getTrainings(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null,
        @Query("level") level: String? = null,
        @Query("location") location: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<TrainingsResponse>>
    
    @GET("trainings/{id}")
    suspend fun getTraining(
        @Path("id") trainingId: String
    ): Response<ApiResponse<TrainingResponse>>
    
    @POST("trainings")
    suspend fun createTraining(
        @Header("Authorization") token: String,
        @Body request: CreateTrainingRequest
    ): Response<ApiResponse<TrainingResponse>>
    
    @PUT("trainings/{id}")
    suspend fun updateTraining(
        @Header("Authorization") token: String,
        @Path("id") trainingId: String,
        @Body request: CreateTrainingRequest
    ): Response<ApiResponse<TrainingResponse>>
    
    @DELETE("trainings/{id}")
    suspend fun deleteTraining(
        @Header("Authorization") token: String,
        @Path("id") trainingId: String
    ): Response<ApiResponse<Unit>>
    
    @POST("trainings/{id}/enroll")
    suspend fun enrollInTraining(
        @Header("Authorization") token: String,
        @Path("id") trainingId: String
    ): Response<ApiResponse<Unit>>
    
    @POST("trainings/{id}/review")
    suspend fun addReview(
        @Header("Authorization") token: String,
        @Path("id") trainingId: String,
        @Body request: AddReviewRequest
    ): Response<ApiResponse<Unit>>
    
    @GET("trainings/admin/all")
    suspend fun getAllTrainingsForAdmin(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<TrainingsResponse>>
    
    @PUT("trainings/{id}/enrollment/{userId}")
    suspend fun updateEnrollmentStatus(
        @Header("Authorization") token: String,
        @Path("id") trainingId: String,
        @Path("userId") userId: String,
        @Body request: UpdateEnrollmentStatusRequest
    ): Response<ApiResponse<Unit>>
}
