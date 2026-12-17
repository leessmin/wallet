package com.leessmin.wallet.data.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.leessmin.wallet.ReminderReceiver
import java.util.Calendar

class DailyReminderScheduler(context: Context) {
    private val appContext = context.applicationContext

    fun schedule(kind: ReminderKind, hour: Int, minute: Int) {
        val pendingIntent = reminderPendingIntent(kind)
        val nextTrigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            nextTrigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancel(kind: ReminderKind) {
        (appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(reminderPendingIntent(kind))
    }

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(
                ReminderKind.DAILY_BALANCE.channelId,
                "今日可用余额",
                NotificationManager.IMPORTANCE_DEFAULT
            ))
            manager.createNotificationChannel(NotificationChannel(
                ReminderKind.UPDATE_BALANCE.channelId,
                "更新今日余额",
                NotificationManager.IMPORTANCE_DEFAULT
            ))
        }
    }

    fun reminderPendingIntent(kind: ReminderKind): PendingIntent = PendingIntent.getBroadcast(
        appContext,
        kind.requestCode,
        Intent(appContext, ReminderReceiver::class.java).putExtra(EXTRA_REMINDER_KIND, kind.name),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    companion object {
        const val EXTRA_REMINDER_KIND = "reminder_kind"
    }
}
