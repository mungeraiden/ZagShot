
package com.zybooks.zagshot

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.Manifest
import java.util.Calendar

object DailyReminderScheduler {

    private val reminders = listOf(
        1 to 10,
        2 to 14,
        3 to 19
    )

    private const val CHANNEL_ID = "zagshot_daily_reminders"
    private const val PREFS = "reminder_settings"
    const val EXTRA_REMINDER_ID = "reminder_id"

    fun scheduleAll(context: Context) {
        reminders.forEach { (id, hour) ->
            scheduleNext(context, id, hour)
        }
    }

    fun cancelAll(context: Context) {
        reminders.forEach { (id, _) ->
            val intent = Intent(context, ReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager =
                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            alarmManager.cancel(pendingIntent)
        }
    }

    fun scheduleNext(context: Context, id: Int, hour: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
        android.util.Log.d(
            "ZagShotReminder",
            "Scheduled reminder $id for ${calendar.time}"
        )
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                CHANNEL_ID,
                "Daily ZagShot Reminders",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to complete the daily photo challenge"
            }

            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE)
                        as android.app.NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun showNotification(context: Context, id: Int) {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val messages = when (id) {
            1 -> "Good morning! Today's ZagShot challenge is waiting."
            2 -> "Don't forget to capture today's campus moment!"
            else -> "Last call! Complete today's ZagShot challenge."
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            100 + id,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ZagShot 📸")
            .setContentText(messages)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messages))
            .setContentIntent(openAppPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(id, notification)
    }

    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("enabled", false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("enabled", enabled)
            .apply()

        if (enabled) {
            createNotificationChannel(context)
            scheduleAll(context)
        } else {
            cancelAll(context)
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(
            DailyReminderScheduler.EXTRA_REMINDER_ID,
            -1
        )

        if (id == -1 || !DailyReminderScheduler.isEnabled(context)) return

        val hour = when (id) {
            1 -> 10
            2 -> 14
            3 -> 19
            else -> return
        }

        DailyReminderScheduler.showNotification(context, id)
        DailyReminderScheduler.scheduleNext(context, id, hour)
    }
}
