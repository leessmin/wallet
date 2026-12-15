package com.leessmin.wallet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [DailyBalanceEntity::class], version = 1, exportSchema = false)
abstract class WalletDatabase : RoomDatabase() {
    abstract fun dailyBalanceDao(): DailyBalanceDao
}
