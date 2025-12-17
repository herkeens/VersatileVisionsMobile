package com.example.modelingagency.sync

import android.content.Context
import android.util.Log
import com.example.modelingagency.data.repository.OfflineRepository
import kotlinx.coroutines.*

class SyncManager(private val context: Context) {
    
    private val offlineRepository = OfflineRepository(context)
    private val syncScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    companion object {
        private const val TAG = "SyncManager"
        private const val SYNC_INTERVAL = 30_000L // 30 seconds
    }
    
    fun startPeriodicSync() {
        syncScope.launch {
            while (true) {
                try {
                    if (offlineRepository.isOnline()) {
                        Log.d(TAG, "Starting periodic sync...")
                        offlineRepository.syncAllData()
                    } else {
                        Log.d(TAG, "No internet connection, skipping sync")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error during periodic sync", e)
                }
                
                delay(SYNC_INTERVAL)
            }
        }
    }
    
    suspend fun syncNow(): Boolean {
        return try {
            if (offlineRepository.isOnline()) {
                Log.d(TAG, "Starting manual sync...")
                offlineRepository.syncAllData()
                true
            } else {
                Log.d(TAG, "No internet connection for manual sync")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during manual sync", e)
            false
        }
    }
    
    suspend fun getUnsyncedCount(): Int {
        return offlineRepository.getUnsyncedApplicationsCount()
    }
    
    fun stopSync() {
        syncScope.cancel()
    }
    
    fun isOnline(): Boolean {
        return offlineRepository.isOnline()
    }
}
