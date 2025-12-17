package com.example.modelingagency.data.repository

import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.api.models.*
import com.example.modelingagency.data.model.Training
import com.example.modelingagency.utils.DataConverter.toTraining
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TrainingRepository {
    
    private val trainingApiService = ApiClient.getTrainingApiService()
    private val authenticatedTrainingApiService = ApiClient.getAuthenticatedTrainingApiService()
    
    suspend fun getTrainings(page: Int = 1, limit: Int = 20, category: String? = null, level: String? = null, location: String? = null, search: String? = null): Result<List<Training>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = trainingApiService.getTrainings("Bearer $token", page, limit, category, level, location, search)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val trainingsData = response.body()?.data?.trainings ?: emptyList()
                    val trainings = trainingsData.map { it.toTraining() }
                    Result.success(trainings)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch trainings"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getTrainingById(trainingId: String): Result<Training> {
        return withContext(Dispatchers.IO) {
            try {
                val response = trainingApiService.getTraining(trainingId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val trainingData = response.body()?.data?.training
                    if (trainingData != null) {
                        val training = trainingData.toTraining()
                        Result.success(training)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch training"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun createTraining(training: Training): Result<Training> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = CreateTrainingRequest(
                    title = training.title,
                    description = training.description,
                    instructor = Instructor(
                        name = training.instructor.name,
                        bio = training.instructor.bio,
                        experience = training.instructor.experience,
                        profileImageUrl = training.instructor.profileImageUrl
                    ),
                    duration = training.duration,
                    durationUnit = training.durationUnit.name.lowercase(),
                    level = training.level.name.lowercase(),
                    category = training.category.name.lowercase(),
                    price = Price(
                        amount = training.price.amount,
                        currency = training.price.currency,
                        type = training.price.type.name.lowercase()
                    ),
                    schedule = Schedule(
                        startDate = training.schedule.startDate.toString(),
                        endDate = training.schedule.endDate?.toString(),
                        timeSlots = training.schedule.timeSlots.map { timeSlot ->
                            TimeSlot(
                                day = timeSlot.day,
                                startTime = timeSlot.startTime,
                                endTime = timeSlot.endTime
                            )
                        }
                    ),
                    location = TrainingLocationApi(
                        type = training.location.type.name.lowercase(),
                        address = training.location.address,
                        city = training.location.city,
                        state = training.location.state,
                        country = training.location.country,
                        onlineLink = training.location.onlineLink,
                        meetingId = training.location.meetingId
                    ),
                    maxParticipants = training.maxParticipants,
                    requirements = training.requirements?.let { requirements ->
                        TrainingRequirements(
                            ageRange = requirements.ageRange?.let { ageRange ->
                                AgeRange(
                                    min = ageRange.min,
                                    max = ageRange.max
                                )
                            },
                            experience = requirements.experience,
                            equipment = requirements.equipment,
                            prerequisites = requirements.prerequisites
                        )
                    },
                    curriculum = training.curriculum.map { curriculumItem ->
                        CurriculumItem(
                            module = curriculumItem.module,
                            topics = curriculumItem.topics,
                            duration = curriculumItem.duration,
                            description = curriculumItem.description
                        )
                    },
                    images = training.images.map { image ->
                        TrainingImage(
                            url = image.url,
                            description = image.description,
                            uploadedAt = image.uploadedAt.toString()
                        )
                    },
                    tags = training.tags,
                    materials = training.materials.map { material ->
                        Material(
                            name = material.name,
                            type = material.type,
                            url = material.url,
                            description = material.description
                        )
                    }
                )
                
                val response = authenticatedTrainingApiService.createTraining("Bearer $token", request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val trainingData = response.body()?.data?.training
                    if (trainingData != null) {
                        val createdTraining = trainingData.toTraining()
                        Result.success(createdTraining)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to create training"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun updateTraining(trainingId: String, training: Training): Result<Training> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = CreateTrainingRequest(
                    title = training.title,
                    description = training.description,
                    instructor = Instructor(
                        name = training.instructor.name,
                        bio = training.instructor.bio,
                        experience = training.instructor.experience,
                        profileImageUrl = training.instructor.profileImageUrl
                    ),
                    duration = training.duration,
                    durationUnit = training.durationUnit.name.lowercase(),
                    level = training.level.name.lowercase(),
                    category = training.category.name.lowercase(),
                    price = Price(
                        amount = training.price.amount,
                        currency = training.price.currency,
                        type = training.price.type.name.lowercase()
                    ),
                    schedule = Schedule(
                        startDate = training.schedule.startDate.toString(),
                        endDate = training.schedule.endDate?.toString(),
                        timeSlots = training.schedule.timeSlots.map { timeSlot ->
                            TimeSlot(
                                day = timeSlot.day,
                                startTime = timeSlot.startTime,
                                endTime = timeSlot.endTime
                            )
                        }
                    ),
                    location = TrainingLocationApi(
                        type = training.location.type.name.lowercase(),
                        address = training.location.address,
                        city = training.location.city,
                        state = training.location.state,
                        country = training.location.country,
                        onlineLink = training.location.onlineLink,
                        meetingId = training.location.meetingId
                    ),
                    maxParticipants = training.maxParticipants,
                    requirements = training.requirements?.let { requirements ->
                        TrainingRequirements(
                            ageRange = requirements.ageRange?.let { ageRange ->
                                AgeRange(
                                    min = ageRange.min,
                                    max = ageRange.max
                                )
                            },
                            experience = requirements.experience,
                            equipment = requirements.equipment,
                            prerequisites = requirements.prerequisites
                        )
                    },
                    curriculum = training.curriculum.map { curriculumItem ->
                        CurriculumItem(
                            module = curriculumItem.module,
                            topics = curriculumItem.topics,
                            duration = curriculumItem.duration,
                            description = curriculumItem.description
                        )
                    },
                    images = training.images.map { image ->
                        TrainingImage(
                            url = image.url,
                            description = image.description,
                            uploadedAt = image.uploadedAt.toString()
                        )
                    },
                    tags = training.tags,
                    materials = training.materials.map { material ->
                        Material(
                            name = material.name,
                            type = material.type,
                            url = material.url,
                            description = material.description
                        )
                    }
                )
                
                val response = authenticatedTrainingApiService.updateTraining("Bearer $token", trainingId, request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val trainingData = response.body()?.data?.training
                    if (trainingData != null) {
                        val updatedTraining = trainingData.toTraining()
                        Result.success(updatedTraining)
                    } else {
                        Result.failure(Exception("Invalid response data"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to update training"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun deleteTraining(trainingId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedTrainingApiService.deleteTraining("Bearer $token", trainingId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to delete training"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun enrollInTraining(trainingId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedTrainingApiService.enrollInTraining("Bearer $token", trainingId)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to enroll in training"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun addReview(trainingId: String, rating: Int, comment: String? = null): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val request = AddReviewRequest(rating = rating, comment = comment)
                val response = authenticatedTrainingApiService.addReview("Bearer $token", trainingId, request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to add review"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getAllTrainingsForAdmin(page: Int = 1, limit: Int = 20, status: String? = null, search: String? = null): Result<List<Training>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedTrainingApiService.getAllTrainingsForAdmin("Bearer $token", page, limit, status, search)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val trainingsData = response.body()?.data?.trainings ?: emptyList()
                    val trainings = trainingsData.map { it.toTraining() }
                    Result.success(trainings)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to fetch trainings"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun updateEnrollmentStatus(trainingId: String, userId: String, status: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = ApiClient.getAuthToken()
                if (token == null) {
                    return@withContext Result.failure(Exception("No authentication token"))
                }
                
                val response = authenticatedTrainingApiService.updateEnrollmentStatus(
                    "Bearer $token", 
                    trainingId, 
                    userId, 
                    UpdateEnrollmentStatusRequest(status = status)
                )
                
                if (response.isSuccessful && response.body()?.success == true) {
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to update enrollment status"
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}