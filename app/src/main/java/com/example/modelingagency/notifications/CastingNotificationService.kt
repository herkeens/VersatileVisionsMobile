package com.example.modelingagency.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.modelingagency.R
import com.example.modelingagency.admin.AdminDashboardActivity
import com.example.modelingagency.MainActivity

class CastingNotificationService(private val context: Context) {
    
    companion object {
        private const val CHANNEL_ID = "casting_notifications"
        private const val CHANNEL_NAME = "Casting Notifications"
        private const val CHANNEL_DESCRIPTION = "Notifications for casting applications and updates"
        
        // Notification IDs
        const val NEW_APPLICATION_ID = 1001
        const val APPLICATION_APPROVED_ID = 1002
        const val APPLICATION_REJECTED_ID = 1003
        const val NEW_CASTING_ID = 1004
    }
    
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun showNewApplicationNotification(
        applicantName: String,
        castingTitle: String,
        applicationId: String
    ) {
        val intent = Intent(context, AdminDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "castings")
            putExtra("application_id", applicationId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            NEW_APPLICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.new_casting_application))
            .setContentText("$applicantName applied for $castingTitle")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText(context.getString(R.string.application_received) + "\n\n" +
                        "Applicant: $applicantName\n" +
                        "Casting: $castingTitle"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(NEW_APPLICATION_ID, notification)
    }
    
    fun showApplicationApprovedNotification(
        castingTitle: String,
        notificationId: Int = APPLICATION_APPROVED_ID
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.casting_approved))
            .setContentText(context.getString(R.string.your_application_approved))
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText(context.getString(R.string.your_application_approved) + "\n\n" +
                        "Casting: $castingTitle"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(notificationId, notification)
    }
    
    fun showApplicationRejectedNotification(
        castingTitle: String,
        notificationId: Int = APPLICATION_REJECTED_ID
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.casting_rejected))
            .setContentText(context.getString(R.string.your_application_rejected))
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText(context.getString(R.string.your_application_rejected) + "\n\n" +
                        "Casting: $castingTitle"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(notificationId, notification)
    }
    
    fun showNewCastingNotification(
        castingTitle: String,
        notificationId: Int = NEW_CASTING_ID
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("New Casting Available")
            .setContentText("$castingTitle - Apply now!")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("A new casting opportunity is available!\n\n" +
                        "Casting: $castingTitle\n" +
                        "Apply now to be considered for this opportunity."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(notificationId, notification)
    }
}
