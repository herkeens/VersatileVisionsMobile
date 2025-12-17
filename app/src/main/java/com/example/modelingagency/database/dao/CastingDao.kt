package com.example.modelingagency.database.dao

import androidx.room.*
import com.example.modelingagency.database.entity.CastingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CastingDao {
    
    @Query("SELECT * FROM castings WHERE isActive = 1 ORDER BY date ASC")
    fun getAllActiveCastings(): Flow<List<CastingEntity>>
    
    @Query("SELECT * FROM castings WHERE id = :id")
    suspend fun getCastingById(id: String): CastingEntity?
    
    @Query("SELECT * FROM castings WHERE isSynced = 0")
    suspend fun getUnsyncedCastings(): List<CastingEntity>
    
    @Query("SELECT * FROM castings WHERE title LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%' OR client LIKE '%' || :searchQuery || '%'")
    fun searchCastings(searchQuery: String): Flow<List<CastingEntity>>
    
    @Query("SELECT * FROM castings WHERE category = :category AND isActive = 1")
    fun getCastingsByCategory(category: String): Flow<List<CastingEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCasting(casting: CastingEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCastings(castings: List<CastingEntity>)
    
    @Update
    suspend fun updateCasting(casting: CastingEntity)
    
    @Delete
    suspend fun deleteCasting(casting: CastingEntity)
    
    @Query("UPDATE castings SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("DELETE FROM castings WHERE isActive = 0")
    suspend fun deleteInactiveCastings()
}
