package com.leessmin.wallet

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.leessmin.wallet.data.reminder.DailyReminderScheduler
import com.leessmin.wallet.data.reminder.ReminderKind
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val kind = intent?.getStringExtra(DailyReminderScheduler.EXTRA_REMINDER_KIND)
            ?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() }
            ?: ReminderKind.UPDATE_BALANCE
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as WalletApplication
                val scheduler = app.appContainer.reminderScheduler
                scheduler.createNotificationChannels()
                val settings = app.appContainer.settingsRepository.settings.value
                val enabled = when (kind) {
                    ReminderKind.DAILY_BALANCE -> settings.dailyBalanceReminderEnabled
                    ReminderKind.UPDATE_BALANCE -> settings.updateBalanceReminderEnabled
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                Log.i(TAG, "Alarm received: kind=$kind, enabled=$enabled, notificationsEnabled=${manager.areNotificationsEnabled()}")

                if (enabled) {
                    val openApp = PendingIntent.getActivity(
                        context,
                        kind.requestCode + 100,
                        Intent(context, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val (title, body) = when (kind) {
                        ReminderKind.DAILY_BALANCE -> {
                            val summary = app.appContainer.walletRepository.currentBalanceSummary(
                                LocalDate.now(), settings.payday, settings.cycleBudget
                            )
                            "今日可用余额" to "周期剩余 ¥${summary.remaining.toMoney()}；今天建议可花 ¥${summary.suggestedDaily.toMoney()}（还剩 ${summary.daysRemaining} 天）"
                        }
                        ReminderKind.UPDATE_BALANCE -> "更新今天的余额" to "输入今天还剩多少钱，自动计算今天花了多少。"
                    }
                    val notification = NotificationCompat.Builder(context, kind.channelId)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setContentIntent(openApp)
                        .setAutoCancel(true)
                        .build()
                    manager.notify(kind.notificationId, notification)
                    Log.i(TAG, "Notification posted: kind=$kind")
                }

                if (enabled) {
                    val (hour, minute) = when (kind) {
                        ReminderKind.DAILY_BALANCE -> settings.dailyBalanceReminderHour to settings.dailyBalanceReminderMinute
                        ReminderKind.UPDATE_BALANCE -> settings.updateBalanceReminderHour to settings.updateBalanceReminderMinute
                    }
                    scheduler.schedule(kind, hour, minute)
                }
            } catch (error: Exception) {
                Log.e(TAG, "Failed to handle $kind reminder", error)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun Double.toMoney(): String = "%.2f".format(this)

    private companion object {
        const val TAG = "WalletReminder"
    }
}
