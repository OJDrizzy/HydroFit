package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderNotificationHelper {
    const val CHANNEL_ID = "hydration_reminders_channel"
    private const val NOTIFICATION_ID_REMINDER = 1001
    private const val NOTIFICATION_ID_TEST = 1002

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showHydrationNotification(
        context: Context,
        title: String,
        body: String,
        isTest: Boolean = false
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(
                if (isTest) NOTIFICATION_ID_TEST else NOTIFICATION_ID_REMINDER,
                notification
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun isWithinActiveWindow(hourNow: Int, startHour: Int, endHour: Int): Boolean {
        return if (startHour <= endHour) {
            hourNow in startHour..endHour
        } else {
            hourNow >= startHour || hourNow <= endHour
        }
    }
}

class HydrationReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = LocalPrefsStore(applicationContext).getSnapshot()
        if (!prefs.remindersEnabled) return Result.success()

        val hourNow = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (!ReminderNotificationHelper.isWithinActiveWindow(hourNow, prefs.reminderStartHour, prefs.reminderEndHour)) {
            return Result.success()
        }

        ReminderNotificationHelper.showHydrationNotification(
            context = applicationContext,
            title = "HydroFit Reminder",
            body = prefs.reminderMessage.ifBlank {
                applicationContext.getString(R.string.default_reminder_message)
            }
        )
        return Result.success()
    }
}

class ReminderScheduler(private val context: Context) {
    private val workName = "hydrofit_periodic_hydration_reminder"

    fun syncSchedule(
        enabled: Boolean,
        intervalMinutes: Int
    ) {
        ReminderNotificationHelper.ensureChannel(context)
        val manager = WorkManager.getInstance(context)
        if (!enabled) {
            manager.cancelUniqueWork(workName)
            return
        }
        val safeInterval = intervalMinutes.coerceIn(15, 240).toLong()
        val request = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            safeInterval,
            TimeUnit.MINUTES
        ).build()
        manager.enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun sendTestNotification(message: String): Boolean {
        return ReminderNotificationHelper.showHydrationNotification(
            context = context,
            title = "HydroFit Test Reminder",
            body = message.ifBlank { context.getString(R.string.default_reminder_message) },
            isTest = true
        )
    }
}
