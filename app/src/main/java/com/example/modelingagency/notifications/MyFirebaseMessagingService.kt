package com.example.modelingagency.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.modelingagency.MainActivity
import com.example.modelingagency.R
import com.example.modelingagency.messages.ChatActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCMService"
        private const val CHANNEL_ID = "modeling_agency_channel"
        private const val CHANNEL_NAME = "Modeling Agency Notifications"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token: $token")
        
        // Send token to your server
        //sendRegistrationToServer(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        Log.d(TAG, "From: ${remoteMessage.from}")

        // Check if message contains data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        }

        // Check if message contains notification payload
        remoteMessage.notification?.let {
            Log.d(TAG, "Message Notification Body: ${it.body}")
            sendNotification(
                title = it.title ?: "New Notification",
                messageBody = it.body ?: "",
                data = remoteMessage.data
            )
        }
    }

    private fun handleDataMessage(data: Map<String, String>) {
        val type = data["type"]
        
        when (type) {
            "new_casting" -> {
                sendNotification(
                    title = "New Casting Available",
                    messageBody = data["message"] ?: "A new casting has been posted",
                    data = data
                )
            }
            "new_training" -> {
                sendNotification(
                    title = "New Training Session",
                    messageBody = data["message"] ?: "A new training session is available",
                    data = data
                )
            }
            "new_message" -> {
                sendNotification(
                    title = "New Message",
                    messageBody = data["message"] ?: "You have a new message",
                    data = data,
                    notificationType = "message"
                )
            }
            "application_status" -> {
                sendNotification(
                    title = "Application Update",
                    messageBody = data["message"] ?: "Your application status has been updated",
                    data = data
                )
            }
            else -> {
                sendNotification(
                    title = data["title"] ?: "Notification",
                    messageBody = data["message"] ?: "You have a new notification",
                    data = data
                )
            }
        }
    }

    private fun sendNotification(
        title: String,
        messageBody: String,
        data: Map<String, String> = emptyMap(),
        notificationType: String = "general"
    ) {
        val intent = when (notificationType) {
            "message" -> {
                Intent(this, ChatActivity::class.java).apply {
                    putExtra("conversationId", data["conversationId"])
                    putExtra("otherUserId", data["otherUserId"])
                }
            }
            else -> {
                Intent(this, MainActivity::class.java)
            }
        }
        
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        
        val pendingIntent = PendingIntent.getActivity(
            this, 
            0, 
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for castings, trainings, and messages"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }


}

