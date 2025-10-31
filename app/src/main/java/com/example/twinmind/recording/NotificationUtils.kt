package com.example.twinmind.recording

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.twinmind.ui.MainActivity

object NotificationUtils {
    const val CHANNEL_ID = "recording_channel"
    const val NOTIF_ID = 98765

    fun createChannel(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "Recording", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(ch)
        }
    }

    fun buildForegroundNotification(ctx: Context, title: String, content: String, actions: List<NotificationCompat.Action> = emptyList()): Notification {
        val pi = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val builder = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.presence_audio_online)
            .setContentIntent(pi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
        actions.forEach { builder.addAction(it) }
        return builder.build()
    }
}