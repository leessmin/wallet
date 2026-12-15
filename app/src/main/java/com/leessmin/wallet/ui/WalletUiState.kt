package com.leessmin.wallet.ui

import com.leessmin.wallet.data.local.DailyBalanceEntity
import com.leessmin.wallet.data.repository.WalletSettings
import java.time.LocalDate

enum class ReportPeriod {
    DAY,
    WEEK,
    MONTH,
    YEAR
}

data class WalletUiState(
    val today: LocalDate = LocalDate.now(),
    val settings: WalletSettings = WalletSettings(),
    val cycleStart: LocalDate = LocalDate.now(),
    val nextPayday: LocalDate = LocalDate.now().plusMonths(1),
    val currentBalance: Double = 2000.0,
    val dailySuggestedAmount: Double = 0.0,
    val daysRemaining: Long = 1,
    val todayBalance: Double? = null,
    val todaySpent: Double? = null,
    val reportPeriod: ReportPeriod = ReportPeriod.DAY,
    val reportDate: LocalDate = LocalDate.now(),
    val reportBalances: List<DailyBalanceEntity> = emptyList(),
    val recentBalances: List<DailyBalanceEntity> = emptyList()
)
