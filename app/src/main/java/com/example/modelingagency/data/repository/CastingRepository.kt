package com.example.modelingagency.data.repository

import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.api.models.*
import com.example.modelingagency.data.model.Casting
import com.example.modelingagency.utils.DataConverter.toCasting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CastingRepository {
    
    private val castingApiService = ApiClient.getCastingApiService()
    private val authenticatedCastingApiService = ApiClient.getAuthenticatedCastingApiService()
    
    data class CastingApplicationAdmin(
        val userId: String,
        val userName: String,
        val appliedAt: java.util.Date,
        val status: String,
        val notes: String?
    )
    
    suspend fun getCastings(page: Int = 1, limit: Int = 20, category: String? = null, location: String? = null, search: String? = null): Result<List<Casting>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = castingApiService.getCastings(page, limit, category, location, search)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val castingsData = response.body()?.data?.castings ?: emptyList()
                    val castings = castingsData.map { it.toCasting() }
                    Result.success(castings)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch castings"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getCastingApplications(castingId: String): Result<List<CastingApplicationAdmin>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                val response = authenticatedCastingApiService.getCastingApplications("Bearer $token", castingId)
                if (response.isSuccessful && response.body()?.success == true) {
                    val apps = response.body()?.data?.applications ?: emptyList()
                    var parsed = apps.map {
                        val date = try {
                            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault()).apply {
                                timeZone = java.util.TimeZone.getTimeZone("UTC")
                            }.parse(it.appliedAt) ?: java.util.Date()
                        } catch (e: Exception) {
                            java.util.Date()
                        }
                        CastingApplicationAdmin(
                            userId = it.userId,
                            userName = it.name,
                            appliedAt = date,
                            status = it.status,
                            notes = it.notes
                        )
                    }
                    // Fallback: if empty, read from public casting details which include applications
                    if (parsed.isEmpty()) {
                        val castResp = castingApiService.getCasting(castingId)
                        if (castResp.isSuccessful && castResp.body()?.success == true) {
                            val casting = castResp.body()?.data?.casting
                            val apps2 = casting?.applications ?: emptyList()
                            parsed = apps2.map { a ->
                                val userId = when (val uid = a.userId) {
                                    is String -> uid
                                    is Map<*, *> -> uid["_id"] as? String ?: ""
                                    else -> (a.userId as? com.google.gson.JsonObject)?.get("_id")?.asString ?: ""
                                }
                                val date = try {
                                    java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault()).apply {
                                        timeZone = java.util.TimeZone.getTimeZone("UTC")
                                    }.parse(a.appliedAt) ?: java.util.Date()
                                } catch (e: Exception) { java.util.Date() }
                                CastingApplicationAdmin(
                                    userId = userId,
                                    userName = "User #${userId.takeLast(4)}",
                                    appliedAt = date,
                                    status = a.status,
                                    notes = a.notes
                                )
                            }
                        }
                    }
                    Result.success(parsed)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch applications"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getCastingById(castingId: String): Result<Casting> {
        return withContext(Dispatchers.IO) {
            try {
                val response = castingApiService.getCasting(castingId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val castingData = response.body()?.data?.casting
                    if (castingData != null) {
                        val casting = castingData.toCasting()
                        Result.success(casting)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch casting"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun createCasting(casting: Casting): Result<Casting> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = CreateCastingRequest(
                    title = casting.title,
                    description = casting.description,
                    client = casting.client,
                    location = casting.location,
                    date = casting.date.toString(), // Convert Date to String
                    time = casting.time,
                    category = casting.category.name.lowercase(),
                    requirements = casting.requirements?.let { requirements ->
                        Requirements(
                            ageRange = requirements.ageRange?.let { ageRange ->
                                AgeRange(
                                    min = ageRange.min,
                                    max = ageRange.max
                                )
                            },
                            gender = requirements.gender,
                            height = requirements.height?.let { height ->
                                HeightRange(
                                    min = height.min,
                                    max = height.max
                                )
                            },
                            experience = requirements.experience,
                            specificRequirements = requirements.specificRequirements
                        )
                    },
                    compensation = Compensation(
                        type = casting.compensation.type.name.lowercase(),
                        amount = casting.compensation.amount,
                        currency = casting.compensation.currency
                    ),
                    images = casting.images.map { image ->
                        CastingImage(
                            url = image.url,
                            description = image.description,
                            uploadedAt = image.uploadedAt.toString()
                        )
                    },
                    tags = casting.tags,
                    contactInfo = casting.contactInfo?.let { contactInfo ->
                        ContactInfo(
                            email = contactInfo.email,
                            phone = contactInfo.phone,
                            website = contactInfo.website
                        )
                    }
                )
                
                val response = authenticatedCastingApiService.createCasting("Bearer $token", request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val castingData = response.body()?.data?.casting
                    if (castingData != null) {
                        val createdCasting = castingData.toCasting()
                        Result.success(createdCasting)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to create casting"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun updateCasting(castingId: String, casting: Casting): Result<Casting> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = CreateCastingRequest(
                    title = casting.title,
                    description = casting.description,
                    client = casting.client,
                    location = casting.location,
                    date = casting.date.toString(),
                    time = casting.time,
                    category = casting.category.name.lowercase(),
                    requirements = casting.requirements?.let { requirements ->
                        Requirements(
                            ageRange = requirements.ageRange?.let { ageRange ->
                                AgeRange(
                                    min = ageRange.min,
                                    max = ageRange.max
                                )
                            },
                            gender = requirements.gender,
                            height = requirements.height?.let { height ->
                                HeightRange(
                                    min = height.min,
                                    max = height.max
                                )
                            },
                            experience = requirements.experience,
                            specificRequirements = requirements.specificRequirements
                        )
                    },
                    compensation = Compensation(
                        type = casting.compensation.type.name.lowercase(),
                        amount = casting.compensation.amount,
                        currency = casting.compensation.currency
                    ),
                    images = casting.images.map { image ->
                        CastingImage(
                            url = image.url,
                            description = image.description,
                            uploadedAt = image.uploadedAt.toString()
                        )
                    },
                    tags = casting.tags,
                    contactInfo = casting.contactInfo?.let { contactInfo ->
                        ContactInfo(
                            email = contactInfo.email,
                            phone = contactInfo.phone,
                            website = contactInfo.website
                        )
                    }
                )
                
                val response = authenticatedCastingApiService.updateCasting("Bearer $token", castingId, request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val castingData = response.body()?.data?.casting
                    if (castingData != null) {
                        val updatedCasting = castingData.toCasting()
                        Result.success(updatedCasting)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to update casting"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun deleteCasting(castingId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedCastingApiService.deleteCasting("Bearer $token", castingId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to delete casting"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun applyToCasting(castingId: String, notes: String? = null): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = ApplyToCastingRequest(notes = notes)
                val response = authenticatedCastingApiService.applyToCasting("Bearer $token", castingId, request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to apply to casting"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getAllCastingsForAdmin(page: Int = 1, limit: Int = 20, status: String? = null, search: String? = null): Result<List<Casting>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedCastingApiService.getAllCastingsForAdmin("Bearer $token", page, limit, status, search)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val castingsData = response.body()?.data?.castings ?: emptyList()
                    val castings = castingsData.map { it.toCasting() }
                    Result.success(castings)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch castings"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun updateApplicationStatus(castingId: String, userId: String, status: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedCastingApiService.updateApplicationStatus(
                    "Bearer $token", 
                    castingId, 
                    userId, 
                    UpdateApplicationStatusRequest(status = status)
                )
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to update application status"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}