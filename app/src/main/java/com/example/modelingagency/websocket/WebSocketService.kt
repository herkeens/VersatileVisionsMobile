package com.example.modelingagency.websocket

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.modelingagency.BuildConfig
import com.example.modelingagency.api.ApiClient
import com.example.modelingagency.notifications.CastingNotificationService
import kotlinx.coroutines.*
import okhttp3.*
import okio.ByteString
import org.json.JSONObject

class WebSocketService : Service() {
    
    companion object {
        private const val TAG = "WebSocketService"
        
        // Derive WebSocket URL from API base URL
        // Convert https://domain.com/api/ -> wss://domain.com/ws
        // Convert http://domain.com/api/ -> ws://domain.com/ws
        private fun getWebSocketUrl(): String {
            val baseUrl = BuildConfig.API_BASE_URL
            return baseUrl
                .replace("https://", "wss://")
                .replace("http://", "ws://")
                .replace("/api/", "/ws")
        }
        
        private val WS_URL = getWebSocketUrl()
    }
    
    private var webSocket: WebSocket? = null
    private var client: OkHttpClient? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var notificationService: CastingNotificationService
    
    override fun onCreate() {
        super.onCreate()
        notificationService = CastingNotificationService(this)
        connectWebSocket()
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    private fun connectWebSocket() {
        val token = ApiClient.getAuthToken()
        if (token == null) {
            Log.w(TAG, "No auth token available, cannot connect to WebSocket")
            return
        }
        
        client = OkHttpClient.Builder()
            .build()
        
        val request = Request.Builder()
            .url("$WS_URL?token=$token")
            .build()
        
        webSocket = client?.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connection opened")
                sendHeartbeat()
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "WebSocket message received: $text")
                handleMessage(text)
            }
            
            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                Log.d(TAG, "WebSocket binary message received")
                handleMessage(bytes.utf8())
            }
            
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: $code - $reason")
            }
            
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code - $reason")
                // Attempt to reconnect after a delay
                serviceScope.launch {
                    delay(5000)
                    connectWebSocket()
                }
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket connection failed", t)
                // Attempt to reconnect after a delay
                serviceScope.launch {
                    delay(5000)
                    connectWebSocket()
                }
            }
        })
    }
    
    private fun sendHeartbeat() {
        serviceScope.launch {
            while (true) {
                delay(30000) // Send heartbeat every 30 seconds
                webSocket?.send("ping")
            }
        }
    }
    
    private fun handleMessage(message: String) {
        try {
            val json = JSONObject(message)
            val type = json.optString("type")
            
            when (type) {
                "new_application" -> {
                    val applicantName = json.optString("applicantName")
                    val castingTitle = json.optString("castingTitle")
                    val applicationId = json.optString("applicationId")
                    notificationService.showNewApplicationNotification(
                        applicantName, castingTitle, applicationId
                    )
                }
                "application_approved" -> {
                    val castingTitle = json.optString("castingTitle")
                    val userId = json.optString("userId")
                    if (userId == ApiClient.getUserId()) {
                        notificationService.showApplicationApprovedNotification(castingTitle)
                    }
                }
                "application_rejected" -> {
                    val castingTitle = json.optString("castingTitle")
                    val userId = json.optString("userId")
                    if (userId == ApiClient.getUserId()) {
                        notificationService.showApplicationRejectedNotification(castingTitle)
                    }
                }
                "new_casting" -> {
                    val castingTitle = json.optString("castingTitle")
                    notificationService.showNewCastingNotification(castingTitle)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing WebSocket message", e)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        webSocket?.close(1000, "Service destroyed")
        client?.dispatcher?.executorService?.shutdown()
        serviceScope.cancel()
    }
}
