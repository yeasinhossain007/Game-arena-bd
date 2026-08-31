package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.database.GameArenaDatabase
import com.example.data.model.NotificationEntity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Firebase Cloud Messaging Service for GameArena BD.
 * Supports push alerts for:
 * - Tournament start / Room ID & Password releases
 * - Tournament status changes & verified match results
 * - Shop order fulfillment / Digital top-up pin delivery
 * - Admin announcements & broadcast alerts
 * - Customer support ticket responses
 */
class GameArenaMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "GameArenaFCM"
        const val CHANNEL_TOURNAMENTS = "channel_tournaments"
        const val CHANNEL_ORDERS = "channel_orders"
        const val CHANNEL_ANNOUNCEMENTS = "channel_announcements"
        const val CHANNEL_GENERAL = "channel_general"

        fun createNotificationChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                val tournamentsChannel = NotificationChannel(
                    CHANNEL_TOURNAMENTS,
                    "Tournament Alerts & Room Codes",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts for room codes, passwords, tournament start times and prizes"
                    enableLights(true)
                    enableVibration(true)
                }

                val ordersChannel = NotificationChannel(
                    CHANNEL_ORDERS,
                    "Shop Orders & Top-Ups",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Updates on digital diamond top-ups, game pins and gear delivery"
                }

                val announcementsChannel = NotificationChannel(
                    CHANNEL_ANNOUNCEMENTS,
                    "Announcements & Events",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "GameArena BD tournaments, promotions and community updates"
                }

                val generalChannel = NotificationChannel(
                    CHANNEL_GENERAL,
                    "General Notifications",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Account, verification and system alerts"
                }

                notificationManager.createNotificationChannels(
                    listOf(tournamentsChannel, ordersChannel, announcementsChannel, generalChannel)
                )
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM Token received: $token")
        // In production, token is synced to Supabase profile for targeted user push notifications
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title 
            ?: remoteMessage.data["title"] 
            ?: "GameArena BD Alert"
        val body = remoteMessage.notification?.body 
            ?: remoteMessage.data["body"] 
            ?: "You have a new esports notification"
        val type = remoteMessage.data["type"] ?: "general"
        val targetScreen = remoteMessage.data["screen"] ?: "notifications"
        val targetId = remoteMessage.data["id"] ?: ""
        val userId = remoteMessage.data["user_id"] ?: ""

        // 1. Record in local Room Database inbox
        try {
            val db = GameArenaDatabase.getDatabase(applicationContext)
            CoroutineScope(Dispatchers.IO).launch {
                val notif = NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    user_id = userId,
                    title = title,
                    message = body,
                    type = type,
                    is_read = false,
                    created_at = System.currentTimeMillis()
                )
                db.notificationDao().insertNotification(notif)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist notification into Room: ${e.message}")
        }

        // 2. Show System Status Bar Notification
        showSystemNotification(title, body, type, targetScreen, targetId)
    }

    private fun showSystemNotification(
        title: String,
        body: String,
        type: String,
        targetScreen: String,
        targetId: String
    ) {
        createNotificationChannels(this)

        val channelId = when (type) {
            "match_start", "tournament_start", "result_out", "tournament_results" -> CHANNEL_TOURNAMENTS
            "order_status", "shop_order", "digital_pin" -> CHANNEL_ORDERS
            "announcement", "broadcast" -> CHANNEL_ANNOUNCEMENTS
            else -> CHANNEL_GENERAL
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_SCREEN", targetScreen)
            putExtra("EXTRA_ID", targetId)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(
                if (channelId == CHANNEL_TOURNAMENTS) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setContentIntent(pendingIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifId = (System.currentTimeMillis() % 100000).toInt()
        notificationManager.notify(notifId, notificationBuilder.build())
    }
}
