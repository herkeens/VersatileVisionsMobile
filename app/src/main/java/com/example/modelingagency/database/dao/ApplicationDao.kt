package com.example.modelingagency.database.dao

import androidx.room.*
import com.example.modelingagency.database.entity.ApplicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicationDao {
    
    @Query("SELECT * FROM applications WHERE userId = :userId")
    fun getApplicationsByUser(userId: String): Flow<List<ApplicationEntity>>
    
    @Query("SELECT * FROM applications WHERE userId = :userId AND applicationType = :type")
    fun getApplicationsByUserAndType(userId: String, type: String): Flow<List<ApplicationEntity>>
    
    @Query("SELECT * FROM applications WHERE castingId = :castingId")
    suspend fun getApplicationsForCasting(castingId: String): List<ApplicationEntity>
    
    @Query("SELECT * FROM applications WHERE trainingId = :trainingId")
    suspend fun getApplicationsForTraining(trainingId: String): List<ApplicationEntity>
    
    @Query("SELECT * FROM applications WHERE isSynced = 0")
    suspend fun getUnsyncedApplications(): List<ApplicationEntity>
    
    @Query("SELECT * FROM applications WHERE id = :id")
    suspend fun getApplicationById(id: String): ApplicationEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: ApplicationEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplications(applications: List<ApplicationEntity>)
    
    @Update
    suspend fun updateApplication(application: ApplicationEntity)
    
    @Delete
    suspend fun deleteApplication(application: ApplicationEntity)
    
    @Query("UPDATE applications SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("SELECT COUNT(*) FROM applications WHERE userId = :userId AND castingId = :castingId")
    suspend fun hasUserAppliedForCasting(userId: String, castingId: String): Int
    
    @Query("SELECT COUNT(*) FROM applications WHERE userId = :userId AND trainingId = :trainingId")
    suspend fun hasUserAppliedForTraining(userId: String, trainingId: String): Int
}
