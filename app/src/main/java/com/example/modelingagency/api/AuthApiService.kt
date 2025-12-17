package com.example.modelingagency.api

import com.example.modelingagency.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface AuthApiService {
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthResponse>>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>
    
    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiResponse<TokenResponse>>
    
    @GET("auth/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): Response<ApiResponse<UserResponse>>
    
    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<ApiResponse<Unit>>
    
    @POST("auth/change-password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body request: ChangePasswordRequest
    ): Response<ApiResponse<Unit>>
    
    @POST("auth/google")
    suspend fun googleSignIn(@Body request: GoogleSignInRequest): Response<ApiResponse<AuthResponse>>
    
    @POST("auth/firebase")
    suspend fun firebaseSignIn(@Body request: FirebaseSignInRequest): Response<ApiResponse<AuthResponse>>
    
    @POST("auth/firebase-google-login")
    suspend fun firebaseGoogleLogin(@Body request: FirebaseGoogleLoginRequest): Response<ApiResponse<AuthResponse>>
}

data class RefreshTokenRequest(
    val refreshToken: String
)

data class TokenResponse(
    val token: String,
    val refreshToken: String
)

data class GoogleSignInRequest(
    val idToken: String
)
