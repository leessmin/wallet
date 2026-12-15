package com.leessmin.wallet.data.reminder

enum class ReminderKind(
    val requestCode: Int,
    val notificationId: Int,
    val channelId: String
) {
    DAILY_BALANCE(42, 42, "daily_balance"),
    UPDATE_BALANCE(43, 43, "update_balance")
}
