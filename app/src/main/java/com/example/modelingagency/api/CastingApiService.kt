package com.example.modelingagency.api

import com.example.modelingagency.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface CastingApiService {
    
    @GET("castings")
    suspend fun getCastings(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null,
        @Query("location") location: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<CastingsResponse>>
    
    @GET("castings/{id}")
    suspend fun getCasting(
        @Path("id") castingId: String
    ): Response<ApiResponse<CastingResponse>>
    
    @POST("castings")
    suspend fun createCasting(
        @Header("Authorization") token: String,
        @Body request: CreateCastingRequest
    ): Response<ApiResponse<CastingResponse>>
    
    @PUT("castings/{id}")
    suspend fun updateCasting(
        @Header("Authorization") token: String,
        @Path("id") castingId: String,
        @Body request: CreateCastingRequest
    ): Response<ApiResponse<CastingResponse>>
    
    @DELETE("castings/{id}")
    suspend fun deleteCasting(
        @Header("Authorization") token: String,
        @Path("id") castingId: String
    ): Response<ApiResponse<Unit>>
    
    @POST("castings/{id}/apply")
    suspend fun applyToCasting(
        @Header("Authorization") token: String,
        @Path("id") castingId: String,
        @Body request: ApplyToCastingRequest
    ): Response<ApiResponse<Unit>>
    
    @PUT("castings/{id}/applications/{userId}")
    suspend fun updateApplicationStatus(
        @Header("Authorization") token: String,
        @Path("id") castingId: String,
        @Path("userId") userId: String,
        @Body request: UpdateApplicationStatusRequest
    ): Response<ApiResponse<Unit>>
    
    @GET("castings/{id}/applications")
    suspend fun getCastingApplications(
        @Header("Authorization") token: String,
        @Path("id") castingId: String
    ): Response<ApiResponse<CastingApplicationsResponse>>
    
    @GET("castings/admin/all")
    suspend fun getAllCastingsForAdmin(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<CastingsResponse>>
}
