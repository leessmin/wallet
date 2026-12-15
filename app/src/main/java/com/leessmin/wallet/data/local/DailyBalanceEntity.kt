package com.leessmin.wallet.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_balances")
data class DailyBalanceEntity(
    @PrimaryKey
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "remaining")
    val remaining: Double,
    @ColumnInfo(name = "spent")
    val spent: Double?
)
