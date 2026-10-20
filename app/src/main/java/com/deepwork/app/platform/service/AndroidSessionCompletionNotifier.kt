package com.deepwork.app.platform.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.deepwork.app.MainActivity
import com.deepwork.app.R
import com.deepwork.app.domain.model.Session
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidSessionCompletionNotifier
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : SessionCompletionNotifier {
        override fun notifyCompletedSession(session: Session) {
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    COMPLETION_CHANNEL_ID,
                    context.getString(R.string.completion_notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
            val pendingIntent =
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java).putExtra(
                        MainActivity.EXTRA_REFLECTION_SESSION_ID,
                        session.id,
                    ),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            val notification =
                NotificationCompat
                    .Builder(context, COMPLETION_CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(context.getString(R.string.completion_notification_title))
                    .setContentText(context.getString(R.string.completion_notification_text))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build()

            notificationManager.notify(session.id.hashCode(), notification)
        }

        private companion object {
            const val COMPLETION_CHANNEL_ID = "deep_work_completion"
        }
    }
