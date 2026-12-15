package com.leessmin.wallet.data.repository

data class WalletSettings(
    val payday: Int = 15,
    val cycleBudget: Double = 2000.0,
    val dailyBalanceReminderEnabled: Boolean = false,
    val dailyBalanceReminderHour: Int = 9,
    val dailyBalanceReminderMinute: Int = 0,
    val updateBalanceReminderEnabled: Boolean = false,
    val updateBalanceReminderHour: Int = 21,
    val updateBalanceReminderMinute: Int = 0
)
