package com.leessmin.wallet.data.repository

import com.leessmin.wallet.data.local.DailyBalanceDao
import com.leessmin.wallet.data.local.DailyBalanceEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow

class WalletRepository(private val dailyBalanceDao: DailyBalanceDao) {
    val balances: Flow<List<DailyBalanceEntity>> = dailyBalanceDao.observeAll()

    suspend fun allBalances(): List<DailyBalanceEntity> = dailyBalanceDao.getAll()

    suspend fun replaceBalances(balances: List<DailyBalanceEntity>) {
        dailyBalanceDao.replaceAll(balances)
    }

    suspend fun currentBalanceSummary(today: LocalDate, payday: Int, cycleBudget: Double): CurrentBalanceSummary {
        val start = cycleStart(today, payday)
        val endMonth = YearMonth.from(start).plusMonths(1)
        val nextPayday = endMonth.atDay(minOf(payday, endMonth.lengthOfMonth()))
        val remaining = dailyBalanceDao.latestBetween(start.toString(), today.toString())?.remaining ?: cycleBudget
        val daysRemaining = ChronoUnit.DAYS.between(today, nextPayday).coerceAtLeast(1)
        return CurrentBalanceSummary(remaining, remaining / daysRemaining, daysRemaining)
    }

    suspend fun saveBalance(date: LocalDate, remaining: Double, payday: Int, cycleBudget: Double) {
        val cycleStart = cycleStart(date, payday)
        val previousBalance = if (date == cycleStart) {
            cycleBudget
        } else {
            dailyBalanceDao.latestBefore(cycleStart.toString(), date.toString())?.remaining
        }
        dailyBalanceDao.upsert(
            DailyBalanceEntity(
                date = date.toString(),
                remaining = remaining,
                spent = previousBalance?.minus(remaining)
            )
        )
    }

    suspend fun importLegacyBalances(records: List<Pair<String, Double>>, payday: Int, cycleBudget: Double) {
        val sortedRecords = records.mapNotNull { (date, remaining) ->
            runCatching { LocalDate.parse(date) }.getOrNull()?.let { it to remaining }
        }.sortedBy { it.first }
        val balanceByDate = sortedRecords.toMap()
        val legacyEntities = sortedRecords.map { (date, remaining) ->
            val start = cycleStart(date, payday)
            val previousBalance = if (date == start) {
                cycleBudget
            } else {
                balanceByDate.entries
                    .lastOrNull { (previousDate, _) -> previousDate >= start && previousDate < date }
                    ?.value
            }
            DailyBalanceEntity(
                date = date.toString(),
                remaining = remaining,
                spent = previousBalance?.minus(remaining)
            )
        }
        dailyBalanceDao.insertIfAbsent(legacyEntities)
    }

    suspend fun recalculateSpending(payday: Int, cycleBudget: Double) {
        val balances = dailyBalanceDao.getAll()
        balances.forEachIndexed { index, balance ->
            val date = LocalDate.parse(balance.date)
            val start = cycleStart(date, payday)
            val previousBalance = if (date == start) {
                cycleBudget
            } else {
                balances.subList(0, index)
                    .lastOrNull { LocalDate.parse(it.date) >= start }
                    ?.remaining
            }
            dailyBalanceDao.updateSpent(balance.date, previousBalance?.minus(balance.remaining))
        }
    }

    private fun cycleStart(date: LocalDate, payday: Int): LocalDate {
        val thisMonth = YearMonth.from(date)
        val candidate = thisMonth.atDay(minOf(payday, thisMonth.lengthOfMonth()))
        if (!date.isBefore(candidate)) return candidate
        val previousMonth = thisMonth.minusMonths(1)
        return previousMonth.atDay(minOf(payday, previousMonth.lengthOfMonth()))
    }
}

data class CurrentBalanceSummary(
    val remaining: Double,
    val suggestedDaily: Double,
    val daysRemaining: Long
)
