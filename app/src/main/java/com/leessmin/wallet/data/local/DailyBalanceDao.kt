package com.leessmin.wallet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyBalanceDao {
    @Query("SELECT * FROM daily_balances ORDER BY date")
    fun observeAll(): Flow<List<DailyBalanceEntity>>

    @Query("SELECT * FROM daily_balances WHERE date = :date LIMIT 1")
    suspend fun findByDate(date: String): DailyBalanceEntity?

    @Query("SELECT * FROM daily_balances WHERE date >= :start AND date <= :end ORDER BY date DESC LIMIT 1")
    suspend fun latestBetween(start: String, end: String): DailyBalanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(balance: DailyBalanceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(balances: List<DailyBalanceEntity>)
}
