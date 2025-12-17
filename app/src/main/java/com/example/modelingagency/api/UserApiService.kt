package com.example.modelingagency.api

import com.example.modelingagency.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface UserApiService {
    
    @GET("users")
    suspend fun getUsers(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("role") role: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<UsersResponse>>
    
    @GET("users/admins")
    suspend fun getAdminUsers(
        @Header("Authorization") token: String
    ): Response<ApiResponse<AdminsResponse>>
    
    @GET("users/{id}")
    suspend fun getUser(
        @Header("Authorization") token: String,
        @Path("id") userId: String
    ): Response<ApiResponse<UserResponse>>
    
    @PUT("users/{id}")
    suspend fun updateUser(
        @Header("Authorization") token: String,
        @Path("id") userId: String,
        @Body user: UserApi
    ): Response<ApiResponse<UserResponse>>
    
    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Header("Authorization") token: String,
        @Path("id") userId: String
    ): Response<ApiResponse<Unit>>
    
    @PUT("users/{id}/role")
    suspend fun updateUserRole(
        @Header("Authorization") token: String,
        @Path("id") userId: String,
        @Body request: UpdateRoleRequest
    ): Response<ApiResponse<UserResponse>>
    
    @POST("users/{id}/portfolio")
    suspend fun addPortfolioImage(
        @Header("Authorization") token: String,
        @Path("id") userId: String,
        @Body request: AddPortfolioRequest
    ): Response<ApiResponse<UserResponse>>
    
    @DELETE("users/{id}/portfolio/{imageId}")
    suspend fun removePortfolioImage(
        @Header("Authorization") token: String,
        @Path("id") userId: String,
        @Path("imageId") imageId: String
    ): Response<ApiResponse<UserResponse>>
}

data class UpdateRoleRequest(
    val role: String
)

data class AddPortfolioRequest(
    val imageUrl: String,
    val description: String? = null,
    val category: String = "general"
)

data class AdminsResponse(
    val admins: List<UserApi>
)
