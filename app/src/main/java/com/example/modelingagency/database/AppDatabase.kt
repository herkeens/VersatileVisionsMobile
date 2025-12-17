package com.example.modelingagency.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.modelingagency.database.dao.ApplicationDao
import com.example.modelingagency.database.dao.CastingDao
import com.example.modelingagency.database.dao.TrainingDao
import com.example.modelingagency.database.entity.ApplicationEntity
import com.example.modelingagency.database.entity.CastingEntity
import com.example.modelingagency.database.entity.TrainingEntity

@Database(
    entities = [
        CastingEntity::class,
        TrainingEntity::class,
        ApplicationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun castingDao(): CastingDao
    abstract fun trainingDao(): TrainingDao
    abstract fun applicationDao(): ApplicationDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "modeling_agency_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
