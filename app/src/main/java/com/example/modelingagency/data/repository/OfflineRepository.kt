package com.example.modelingagency.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.modelingagency.database.AppDatabase
import com.example.modelingagency.database.entity.ApplicationEntity
import com.example.modelingagency.database.entity.CastingEntity
import com.example.modelingagency.database.entity.TrainingEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

class OfflineRepository(context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val castingDao = database.castingDao()
    private val trainingDao = database.trainingDao()
    private val applicationDao = database.applicationDao()
    
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    
    companion object {
        private const val TAG = "OfflineRepository"
    }
    
    // Network connectivity check
    fun isOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    
    // Casting operations
    suspend fun getAllCastings(): Flow<List<CastingEntity>> = withContext(Dispatchers.IO) {
        castingDao.getAllActiveCastings()
    }
    
    suspend fun searchCastings(query: String): Flow<List<CastingEntity>> = withContext(Dispatchers.IO) {
        castingDao.searchCastings(query)
    }
    
    suspend fun getCastingById(id: String): CastingEntity? = withContext(Dispatchers.IO) {
        castingDao.getCastingById(id)
    }
    
    suspend fun syncCastings(remoteCastings: List<CastingEntity>) = withContext(Dispatchers.IO) {
        try {
            castingDao.insertCastings(remoteCastings)
            Log.d(TAG, "Synced ${remoteCastings.size} castings")
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing castings", e)
        }
    }
    
    // Training operations
    suspend fun getAllTrainings(): Flow<List<TrainingEntity>> = withContext(Dispatchers.IO) {
        trainingDao.getAllActiveTrainings()
    }
    
    suspend fun searchTrainings(query: String): Flow<List<TrainingEntity>> = withContext(Dispatchers.IO) {
        trainingDao.searchTrainings(query)
    }
    
    suspend fun getTrainingById(id: String): TrainingEntity? = withContext(Dispatchers.IO) {
        trainingDao.getTrainingById(id)
    }
    
    suspend fun syncTrainings(remoteTrainings: List<TrainingEntity>) = withContext(Dispatchers.IO) {
        try {
            trainingDao.insertTrainings(remoteTrainings)
            Log.d(TAG, "Synced ${remoteTrainings.size} trainings")
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing trainings", e)
        }
    }
    
    // Application operations
    suspend fun applyForCasting(userId: String, castingId: String, message: String? = null) = withContext(Dispatchers.IO) {
        val application = ApplicationEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            castingId = castingId,
            applicationType = "casting",
            status = "pending",
            message = message,
            isSynced = false
        )
        
        applicationDao.insertApplication(application)
        
        if (isOnline()) {
            // Try to sync immediately if online
            syncApplications()
        }
    }
    
    suspend fun applyForTraining(userId: String, trainingId: String, message: String? = null) = withContext(Dispatchers.IO) {
        val application = ApplicationEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            trainingId = trainingId,
            applicationType = "training",
            status = "pending",
            message = message,
            isSynced = false
        )
        
        applicationDao.insertApplication(application)
        
        if (isOnline()) {
            // Try to sync immediately if online
            syncApplications()
        }
    }
    
    suspend fun getUserApplications(userId: String): Flow<List<ApplicationEntity>> = withContext(Dispatchers.IO) {
        applicationDao.getApplicationsByUser(userId)
    }
    
    suspend fun hasUserAppliedForCasting(userId: String, castingId: String): Boolean = withContext(Dispatchers.IO) {
        applicationDao.hasUserAppliedForCasting(userId, castingId) > 0
    }
    
    suspend fun hasUserAppliedForTraining(userId: String, trainingId: String): Boolean = withContext(Dispatchers.IO) {
        applicationDao.hasUserAppliedForTraining(userId, trainingId) > 0
    }
    
    // Sync operations
    suspend fun syncAllData() = withContext(Dispatchers.IO) {
        if (!isOnline()) {
            Log.d(TAG, "No internet connection, skipping sync")
            return@withContext
        }
        
        try {
            syncApplications()
            Log.d(TAG, "Sync completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error during sync", e)
        }
    }
    
    private suspend fun syncApplications() {
        val unsyncedApplications = applicationDao.getUnsyncedApplications()
        
        for (application in unsyncedApplications) {
            try {
                // Here you would call your API to submit the application
                // For now, we'll just mark it as synced
                applicationDao.markAsSynced(application.id)
                Log.d(TAG, "Synced application: ${application.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to sync application: ${application.id}", e)
            }
        }
    }
    
    suspend fun getUnsyncedApplicationsCount(): Int = withContext(Dispatchers.IO) {
        applicationDao.getUnsyncedApplications().size
    }
}
