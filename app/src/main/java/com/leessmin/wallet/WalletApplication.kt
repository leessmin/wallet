package com.leessmin.wallet

import android.app.Application
import com.leessmin.wallet.di.AppContainer
import com.leessmin.wallet.data.reminder.DailyReminderScheduler
import com.leessmin.wallet.data.reminder.ReminderKind

class WalletApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        appContainer.reminderScheduler.createNotificationChannels()
        val settings = appContainer.settingsRepository.settings.value
        // Clear the single-reminder alarm created by older app versions (request code 42).
        appContainer.reminderScheduler.cancel(ReminderKind.DAILY_BALANCE)
        if (settings.dailyBalanceReminderEnabled) {
            appContainer.reminderScheduler.schedule(
                ReminderKind.DAILY_BALANCE,
                settings.dailyBalanceReminderHour,
                settings.dailyBalanceReminderMinute
            )
        }
        if (settings.updateBalanceReminderEnabled) {
            appContainer.reminderScheduler.schedule(
                ReminderKind.UPDATE_BALANCE,
                settings.updateBalanceReminderHour,
                settings.updateBalanceReminderMinute
            )
        }
    }
}
