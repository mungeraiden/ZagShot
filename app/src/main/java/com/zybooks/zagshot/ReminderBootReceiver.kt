package com.zybooks.zagshot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d(
            "ZagShotReminder",
            "Reminder receiver triggered!"
        )
        if (
            intent.action == Intent.ACTION_BOOT_COMPLETED &&
            DailyReminderScheduler.isEnabled(context)
        ) {
            DailyReminderScheduler.scheduleAll(context)
        }
    }
}