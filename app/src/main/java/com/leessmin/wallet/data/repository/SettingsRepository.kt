package com.leessmin.wallet.data.repository

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object WalletPreferenceKeys {
    const val SETTINGS = "wallet_cycle"
    const val PAYDAY = "payday"
    const val BUDGET = "budget"
    const val DAILY_BALANCE_REMINDER_ENABLED = "daily_balance_reminder"
    const val DAILY_BALANCE_REMINDER_HOUR = "daily_balance_hour"
    const val DAILY_BALANCE_REMINDER_MINUTE = "daily_balance_minute"
    const val UPDATE_BALANCE_REMINDER_ENABLED = "reminder"
    const val UPDATE_BALANCE_REMINDER_HOUR = "hour"
    const val UPDATE_BALANCE_REMINDER_MINUTE = "minute"
}

class SettingsRepository(private val preferences: SharedPreferences) {
    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<WalletSettings> = _settings.asStateFlow()

    fun saveCycle(payday: Int, budget: Double) {
        preferences.edit().putInt(WalletPreferenceKeys.PAYDAY, payday)
            .putString(WalletPreferenceKeys.BUDGET, budget.toString()).apply()
        _settings.value = _settings.value.copy(payday = payday, cycleBudget = budget)
    }

    fun setDailyBalanceReminderEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(dailyBalanceReminderEnabled = enabled)
    }

    fun setDailyBalanceReminderTime(hour: Int, minute: Int) {
        preferences.edit()
            .putInt(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_HOUR, hour)
            .putInt(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_MINUTE, minute)
            .apply()
        _settings.value = _settings.value.copy(dailyBalanceReminderHour = hour, dailyBalanceReminderMinute = minute)
    }

    fun setUpdateBalanceReminderEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(updateBalanceReminderEnabled = enabled)
    }

    fun setUpdateBalanceReminderTime(hour: Int, minute: Int) {
        preferences.edit()
            .putInt(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_HOUR, hour)
            .putInt(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_MINUTE, minute)
            .apply()
        _settings.value = _settings.value.copy(updateBalanceReminderHour = hour, updateBalanceReminderMinute = minute)
    }

    fun replaceSettings(settings: WalletSettings) {
        val editor = preferences.edit()
        preferences.all.keys.filter { it.startsWith("balance_") }.forEach(editor::remove)
        editor.putInt(WalletPreferenceKeys.PAYDAY, settings.payday)
            .putString(WalletPreferenceKeys.BUDGET, settings.cycleBudget.toString())
            .putBoolean(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_ENABLED, settings.dailyBalanceReminderEnabled)
            .putInt(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_HOUR, settings.dailyBalanceReminderHour)
            .putInt(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_MINUTE, settings.dailyBalanceReminderMinute)
            .putBoolean(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_ENABLED, settings.updateBalanceReminderEnabled)
            .putInt(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_HOUR, settings.updateBalanceReminderHour)
            .putInt(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_MINUTE, settings.updateBalanceReminderMinute)
            .apply()
        _settings.value = settings
    }

    fun legacyBalances(): List<Pair<String, Double>> = preferences.all.mapNotNull { (key, value) ->
        if (!key.startsWith("balance_") || value !is String) return@mapNotNull null
        value.toDoubleOrNull()?.let { key.removePrefix("balance_") to it }
    }

    private fun readSettings() = WalletSettings(
        payday = preferences.getInt(WalletPreferenceKeys.PAYDAY, 15).coerceIn(1, 31),
        cycleBudget = preferences.getString(WalletPreferenceKeys.BUDGET, "2000")?.toDoubleOrNull() ?: 2000.0,
        dailyBalanceReminderEnabled = preferences.getBoolean(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_ENABLED, false),
        dailyBalanceReminderHour = preferences.getInt(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_HOUR, 9).coerceIn(0, 23),
        dailyBalanceReminderMinute = preferences.getInt(WalletPreferenceKeys.DAILY_BALANCE_REMINDER_MINUTE, 0).coerceIn(0, 59),
        updateBalanceReminderEnabled = preferences.getBoolean(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_ENABLED, false),
        updateBalanceReminderHour = preferences.getInt(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_HOUR, 21).coerceIn(0, 23),
        updateBalanceReminderMinute = preferences.getInt(WalletPreferenceKeys.UPDATE_BALANCE_REMINDER_MINUTE, 0).coerceIn(0, 59)
    )
}
