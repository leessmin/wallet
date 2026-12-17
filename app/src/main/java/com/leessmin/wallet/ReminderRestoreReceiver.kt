package com.leessmin.wallet

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.leessmin.wallet.data.reminder.ReminderKind

class ReminderRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as WalletApplication
        val settings = app.appContainer.settingsRepository.settings.value
        val scheduler = app.appContainer.reminderScheduler

        if (settings.dailyBalanceReminderEnabled) {
            scheduler.schedule(
                ReminderKind.DAILY_BALANCE,
                settings.dailyBalanceReminderHour,
                settings.dailyBalanceReminderMinute
            )
        }
        if (settings.updateBalanceReminderEnabled) {
            scheduler.schedule(
                ReminderKind.UPDATE_BALANCE,
                settings.updateBalanceReminderHour,
                settings.updateBalanceReminderMinute
            )
        }
    }
}
