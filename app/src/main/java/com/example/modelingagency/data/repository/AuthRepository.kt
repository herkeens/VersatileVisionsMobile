package com.example.modelingagency.data.repository

import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.api.GoogleSignInRequest
import com.example.modelingagency.api.FirebaseSignInRequest
import com.example.modelingagency.api.FirebaseGoogleLoginRequest
import com.example.modelingagency.api.RefreshTokenRequest
import com.example.modelingagency.api.TokenResponse
import com.example.modelingagency.api.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    
    private val authApiService = ApiClient.getAuthApiService()
    
    suspend fun register(email: String, password: String, displayName: String, phone: String? = null, location: String? = null, role: String, firstName: String? = null, lastName: String? = null): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("AuthRepository", "=== Register API Call ===")
                android.util.Log.d("AuthRepository", "Email: $email")
                android.util.Log.d("AuthRepository", "DisplayName: $displayName")
                android.util.Log.d("AuthRepository", "Role: $role")
                android.util.Log.d("AuthRepository", "Phone: $phone")
                android.util.Log.d("AuthRepository", "Location: $location")
                
                val request = RegisterRequest(email, password, displayName, firstName, lastName, phone, location, role)
                val response = authApiService.register(request)
                
                android.util.Log.d("AuthRepository", "Response code: ${response.code()}")
                android.util.Log.d("AuthRepository", "Response success: ${response.isSuccessful}")
                android.util.Log.d("AuthRepository", "Response body success: ${response.body()?.success}")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val authData = response.body()?.data
                    if (authData != null) {
                        // Store auth token
                        ApiClient.setAuthToken(authData.token)
                        Result.success(authData)
                    } else {
                        android.util.Log.e("AuthRepository", "Invalid response data")
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Registration failed"
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("AuthRepository", "Registration failed: $errorMessage")
                    android.util.Log.e("AuthRepository", "Error body: $errorBody")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Exception during registration", e)
                Result.failure(e)
            }
        }
    }
    
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = LoginRequest(email, password)
                val response = authApiService.login(request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val authData = response.body()?.data
                    if (authData != null) {
                        // Store auth token
                        ApiClient.setAuthToken(authData.token)
                        Result.success(authData)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Login failed"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun refreshToken(refreshToken: String): Result<TokenResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = RefreshTokenRequest(refreshToken)
                val response = authApiService.refreshToken(request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val tokenData = response.body()?.data
                    if (tokenData != null) {
                        // Update auth token
                        ApiClient.setAuthToken(tokenData.token)
                        Result.success(tokenData)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Token refresh failed"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getCurrentUser(): Result<UserApi> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authApiService.getCurrentUser("Bearer $token")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val userData = response.body()?.data?.user
                    if (userData != null) {
                        Result.success(userData)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to get current user"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun logout(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authApiService.logout("Bearer $token")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    // Clear auth token
                    ApiClient.clearAuthToken()
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Logout failed"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                // Clear token even if logout request fails
                ApiClient.clearAuthToken()
                Result.success(Unit)
            }
        }
    }
    
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = ChangePasswordRequest(currentPassword, newPassword)
                val response = authApiService.changePassword("Bearer $token", request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Password change failed"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    fun isLoggedIn(): Boolean {
        return ApiClient.getAuthToken() != null
    }
    
    fun getStoredToken(): String? {
        return ApiClient.getAuthToken()
    }
    
    suspend fun googleSignIn(idToken: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("AuthRepository", "=== Google Sign-In API Call ===")
                android.util.Log.d("AuthRepository", "ID Token (first 50 chars): ${idToken.take(50)}...")
                
                val request = GoogleSignInRequest(idToken)
                android.util.Log.d("AuthRepository", "Sending request to backend...")
                val response = authApiService.googleSignIn(request)
                
                android.util.Log.d("AuthRepository", "Response code: ${response.code()}")
                android.util.Log.d("AuthRepository", "Response success: ${response.isSuccessful}")
                android.util.Log.d("AuthRepository", "Response body success: ${response.body()?.success}")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val authData = response.body()?.data
                    android.util.Log.d("AuthRepository", "Auth data present: ${authData != null}")
                    
                    if (authData != null) {
                        android.util.Log.d("AuthRepository", "User ID: ${authData.user.id}")
                        android.util.Log.d("AuthRepository", "User Email: ${authData.user.email}")
                        ApiClient.setAuthToken(authData.token)
                        Result.success(authData)
                    } else {
                        android.util.Log.e("AuthRepository", "Invalid response data")
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Google Sign-In failed"
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("AuthRepository", "Google Sign-In failed: $errorMessage")
                    android.util.Log.e("AuthRepository", "Error body: $errorBody")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Exception during Google Sign-In", e)
                Result.failure(e)
            }
        }
    }
    
    suspend fun firebaseSignIn(firebaseIdToken: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("AuthRepository", "=== Firebase Sign-In API Call ===")
                android.util.Log.d("AuthRepository", "Firebase ID Token (first 50 chars): ${firebaseIdToken.take(50)}...")
                
                val request = FirebaseSignInRequest(firebaseIdToken)
                val response = authApiService.firebaseSignIn(request)
                
                android.util.Log.d("AuthRepository", "Firebase Sign-In response code: ${response.code()}")
                
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    val authResponse = apiResponse?.data
                    android.util.Log.d("AuthRepository", "Firebase Sign-In successful")
                    Result.success(authResponse!!)
                } else {
                    val apiResponse = response.body()
                    val errorMessage = apiResponse?.message ?: "Firebase Sign-In failed"
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("AuthRepository", "Firebase Sign-In failed: $errorMessage")
                    android.util.Log.e("AuthRepository", "Error body: $errorBody")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Exception during Firebase Sign-In", e)
                Result.failure(e)
            }
        }
    }
    
    suspend fun firebaseGoogleLogin(name: String, email: String, uid: String, photoUrl: String): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("AuthRepository", "=== Firebase Google Login API Call ===")
                android.util.Log.d("AuthRepository", "Name: $name")
                android.util.Log.d("AuthRepository", "Email: $email")
                android.util.Log.d("AuthRepository", "UID: $uid")
                android.util.Log.d("AuthRepository", "Photo URL: $photoUrl")
                
                val request = FirebaseGoogleLoginRequest(name, email, uid, photoUrl)
                val response = authApiService.firebaseGoogleLogin(request)
                
                android.util.Log.d("AuthRepository", "Firebase Google Login response code: ${response.code()}")
                
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    android.util.Log.d("AuthRepository", "Firebase Google Login successful")
                    android.util.Log.d("AuthRepository", "User ID: ${apiResponse?.data?.user?.id}")
                    android.util.Log.d("AuthRepository", "Token present: ${apiResponse?.data?.token != null}")
                    Result.success(apiResponse?.data!!)
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = "Firebase Google Login failed: ${response.code()}"
                    android.util.Log.e("AuthRepository", errorMessage)
                    android.util.Log.e("AuthRepository", "Error body: $errorBody")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Exception during Firebase Google Login", e)
                Result.failure(e)
            }
        }
    }
}
