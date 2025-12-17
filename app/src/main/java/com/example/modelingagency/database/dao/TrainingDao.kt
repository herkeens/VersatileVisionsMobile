package com.example.modelingagency.database.dao

import androidx.room.*
import com.example.modelingagency.database.entity.TrainingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingDao {
    
    @Query("SELECT * FROM trainings WHERE isActive = 1 ORDER BY date ASC")
    fun getAllActiveTrainings(): Flow<List<TrainingEntity>>
    
    @Query("SELECT * FROM trainings WHERE id = :id")
    suspend fun getTrainingById(id: String): TrainingEntity?
    
    @Query("SELECT * FROM trainings WHERE isSynced = 0")
    suspend fun getUnsyncedTrainings(): List<TrainingEntity>
    
    @Query("SELECT * FROM trainings WHERE title LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%' OR instructor LIKE '%' || :searchQuery || '%'")
    fun searchTrainings(searchQuery: String): Flow<List<TrainingEntity>>
    
    @Query("SELECT * FROM trainings WHERE locationType = :locationType AND isActive = 1")
    fun getTrainingsByLocationType(locationType: String): Flow<List<TrainingEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTraining(training: TrainingEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrainings(trainings: List<TrainingEntity>)
    
    @Update
    suspend fun updateTraining(training: TrainingEntity)
    
    @Delete
    suspend fun deleteTraining(training: TrainingEntity)
    
    @Query("UPDATE trainings SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("DELETE FROM trainings WHERE isActive = 0")
    suspend fun deleteInactiveTrainings()
}
