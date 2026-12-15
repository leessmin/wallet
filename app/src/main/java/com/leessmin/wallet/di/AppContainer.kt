package com.leessmin.wallet.di

import android.content.Context
import androidx.room.Room
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.leessmin.wallet.data.backup.WalletBackupRepository
import com.leessmin.wallet.data.local.WalletDatabase
import com.leessmin.wallet.data.reminder.DailyReminderScheduler
import com.leessmin.wallet.data.repository.SettingsRepository
import com.leessmin.wallet.data.repository.WalletRepository
import com.leessmin.wallet.ui.WalletViewModel

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("wallet_cycle", Context.MODE_PRIVATE)
    private val database = Room.databaseBuilder(
        appContext,
        WalletDatabase::class.java,
        "wallet.db"
    ).build()

    val settingsRepository = SettingsRepository(preferences)
    val walletRepository = WalletRepository(database.dailyBalanceDao())
    val walletBackupRepository = WalletBackupRepository(walletRepository, settingsRepository)
    val reminderScheduler = DailyReminderScheduler(appContext)

    val walletViewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (!modelClass.isAssignableFrom(WalletViewModel::class.java)) {
                throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
            }
            return WalletViewModel(
                walletRepository,
                settingsRepository,
                reminderScheduler,
                walletBackupRepository
            ) as T
        }
    }
}
