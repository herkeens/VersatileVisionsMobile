package com.example.modelingagency.data.repository

import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.api.models.AddPortfolioRequest
import com.example.modelingagency.data.model.PortfolioItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PortfolioRepository {
    
    private val portfolioApiService = ApiClient.getPortfolioApiService()
    private val userRepository = UserRepository()
    
    suspend fun getUserPortfolio(userId: String): Result<List<PortfolioItem>> {
        return withContext(Dispatchers.IO) {
            try {
                // Get user data which includes portfolio items
                val userResult = userRepository.getUserById(userId)
                userResult.fold(
                    onSuccess = { user ->
                        Result.success(user.portfolio ?: emptyList())
                    },
                    onFailure = { exception ->
                        Result.failure(exception)
                    }
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun uploadPortfolioItem(userId: String, portfolioItem: PortfolioItem): Result<PortfolioItem> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    android.util.Log.e("PortfolioRepository", "No authentication token")
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                android.util.Log.d("PortfolioRepository", "Uploading portfolio item for user: $userId")
                val request = AddPortfolioRequest(
                    imageUrl = portfolioItem.imageUrl,
                    imageUrls = portfolioItem.imageUrls,
                    description = portfolioItem.description,
                    category = portfolioItem.category,
                    height = portfolioItem.height,
                    chest = portfolioItem.chest,
                    bust = portfolioItem.bust,
                    cup = portfolioItem.cup,
                    waist = portfolioItem.waist,
                    hips = portfolioItem.hips,
                    collar = portfolioItem.collar,
                    suit = portfolioItem.suit,
                    shoe = portfolioItem.shoe,
                    hairColor = portfolioItem.hairColor,
                    eyeColor = portfolioItem.eyeColor,
                    instagram = portfolioItem.instagram
                )
                
                val response = portfolioApiService.addPortfolioItem("Bearer $token", userId, request)
                android.util.Log.d("PortfolioRepository", "Response code: ${response.code()}, success: ${response.isSuccessful}")
                
                if (response.isSuccessful && response.body()?.success == true) {
                    // Find the newly added portfolio item from the user data
                    val userData = response.body()?.data?.user
                    val newPortfolioItem = userData?.portfolio?.lastOrNull()
                    
                    if (newPortfolioItem != null) {
                        // Convert API model to domain model
                        val domainPortfolioItem = PortfolioItem(
                            id = newPortfolioItem.id,
                            imageUrl = newPortfolioItem.imageUrl,
                            description = newPortfolioItem.description,
                            category = newPortfolioItem.category,
                            height = newPortfolioItem.height,
                            chest = newPortfolioItem.chest,
                            bust = newPortfolioItem.bust,
                            cup = newPortfolioItem.cup,
                            waist = newPortfolioItem.waist,
                            hips = newPortfolioItem.hips,
                            collar = newPortfolioItem.collar,
                            suit = newPortfolioItem.suit,
                            shoe = newPortfolioItem.shoe,
                            hairColor = newPortfolioItem.hairColor,
                            eyeColor = newPortfolioItem.eyeColor,
                            instagram = newPortfolioItem.instagram,
                            uploadedAt = java.util.Date()
                        )
                        Result.success(domainPortfolioItem)
                    } else {
                        Result.failure(Exception("Failed to get newly added portfolio item"))
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = response.body()?.message ?: errorBody ?: "Failed to upload portfolio item (HTTP ${response.code()})"
                    android.util.Log.e("PortfolioRepository", "Upload failed: $errorMessage")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                android.util.Log.e("PortfolioRepository", "Upload exception: ${e.message}", e)
                Result.failure(Exception("Upload error: ${e.message}"))
            }
        }
    }
    
    suspend fun deletePortfolioItem(userId: String, itemId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = portfolioApiService.removePortfolioItem("Bearer $token", userId, itemId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to delete portfolio item"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun updatePortfolioItem(userId: String, itemId: String, portfolioItem: PortfolioItem): Result<PortfolioItem> {
        // For now, we'll delete and re-add since the backend doesn't have an update endpoint
        return withContext(Dispatchers.IO) {
            try {
                // First delete the item
                val deleteResult = deletePortfolioItem(userId, itemId)
                if (deleteResult.isFailure) {
                    return@withContext Result.failure(deleteResult.exceptionOrNull() ?: Exception("Failed to delete portfolio item"))
                }
                
                // Then add the updated item
                uploadPortfolioItem(userId, portfolioItem)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}