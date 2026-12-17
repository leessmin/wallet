package com.leessmin.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leessmin.wallet.data.backup.WalletBackupRepository
import com.leessmin.wallet.data.reminder.DailyReminderScheduler
import com.leessmin.wallet.data.reminder.ReminderKind
import com.leessmin.wallet.data.repository.SettingsRepository
import com.leessmin.wallet.data.repository.WalletRepository
import com.leessmin.wallet.data.repository.WalletSettings
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(
    private val walletRepository: WalletRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: DailyReminderScheduler,
    private val walletBackupRepository: WalletBackupRepository
) : ViewModel() {
    private val reportPeriod = MutableStateFlow(ReportPeriod.DAY)
    private val reportDate = MutableStateFlow(LocalDate.now())

    val uiState = combine(
        walletRepository.balances,
        settingsRepository.settings,
        reportPeriod,
        reportDate
    ) { balances, settings, selectedPeriod, selectedDate ->
        buildUiState(balances, settings, selectedPeriod, selectedDate)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WalletUiState()
    )

    init {
        viewModelScope.launch {
            val settings = settingsRepository.settings.value
            walletRepository.importLegacyBalances(
                settingsRepository.legacyBalances(),
                settings.payday,
                settings.cycleBudget
            )
            walletRepository.recalculateSpending(settings.payday, settings.cycleBudget)
        }
    }

    fun saveTodayBalance(input: String) {
        val remaining = input.toDoubleOrNull()?.takeIf { it >= 0 } ?: return
        val currentSettings = settingsRepository.settings.value
        viewModelScope.launch {
            walletRepository.saveBalance(
                date = LocalDate.now(),
                remaining = remaining,
                payday = currentSettings.payday,
                cycleBudget = currentSettings.cycleBudget
            )
        }
    }

    fun saveCycleSettings(paydayInput: String, budgetInput: String) {
        val payday = paydayInput.toIntOrNull()?.takeIf { it in 1..31 } ?: return
        val budget = budgetInput.toDoubleOrNull()?.takeIf { it >= 0 } ?: return
        settingsRepository.saveCycle(payday, budget)
    }

    fun setDailyBalanceReminderEnabled(enabled: Boolean) {
        settingsRepository.setDailyBalanceReminderEnabled(enabled)
        if (enabled) {
            val settings = settingsRepository.settings.value
            reminderScheduler.schedule(ReminderKind.DAILY_BALANCE, settings.dailyBalanceReminderHour, settings.dailyBalanceReminderMinute)
        } else {
            reminderScheduler.cancel(ReminderKind.DAILY_BALANCE)
        }
    }

    fun setDailyBalanceReminderTime(hour: Int, minute: Int) {
        settingsRepository.setDailyBalanceReminderTime(hour, minute)
        if (!settingsRepository.settings.value.dailyBalanceReminderEnabled) {
            settingsRepository.setDailyBalanceReminderEnabled(true)
        }
        reminderScheduler.schedule(ReminderKind.DAILY_BALANCE, hour, minute)
    }

    fun setUpdateBalanceReminderEnabled(enabled: Boolean) {
        settingsRepository.setUpdateBalanceReminderEnabled(enabled)
        if (enabled) {
            val settings = settingsRepository.settings.value
            reminderScheduler.schedule(ReminderKind.UPDATE_BALANCE, settings.updateBalanceReminderHour, settings.updateBalanceReminderMinute)
        } else {
            reminderScheduler.cancel(ReminderKind.UPDATE_BALANCE)
        }
    }

    fun setUpdateBalanceReminderTime(hour: Int, minute: Int) {
        settingsRepository.setUpdateBalanceReminderTime(hour, minute)
        if (!settingsRepository.settings.value.updateBalanceReminderEnabled) {
            settingsRepository.setUpdateBalanceReminderEnabled(true)
        }
        reminderScheduler.schedule(ReminderKind.UPDATE_BALANCE, hour, minute)
    }

    suspend fun exportBackupJson(): String = walletBackupRepository.exportJson()

    suspend fun importBackupJson(json: String): Int {
        val importedCount = walletBackupRepository.importJson(json)
        val settings = settingsRepository.settings.value
        reminderScheduler.cancel(ReminderKind.DAILY_BALANCE)
        reminderScheduler.cancel(ReminderKind.UPDATE_BALANCE)
        if (settings.dailyBalanceReminderEnabled) {
            reminderScheduler.schedule(
                ReminderKind.DAILY_BALANCE,
                settings.dailyBalanceReminderHour,
                settings.dailyBalanceReminderMinute
            )
        }
        if (settings.updateBalanceReminderEnabled) {
            reminderScheduler.schedule(
                ReminderKind.UPDATE_BALANCE,
                settings.updateBalanceReminderHour,
                settings.updateBalanceReminderMinute
            )
        }
        return importedCount
    }

    fun selectReportPeriod(period: ReportPeriod) {
        reportPeriod.value = period
    }

    fun selectReportDate(date: LocalDate) {
        if (!date.isAfter(LocalDate.now())) reportDate.value = date
    }

    fun moveReportDate(direction: Int) {
        val currentDate = reportDate.value
        val nextDate = when (reportPeriod.value) {
            ReportPeriod.DAY -> currentDate.plusDays(direction.toLong())
            ReportPeriod.WEEK -> currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(direction.toLong())
            ReportPeriod.MONTH -> YearMonth.from(currentDate).plusMonths(direction.toLong()).atDay(1)
            ReportPeriod.YEAR -> LocalDate.of(currentDate.year + direction, 1, 1)
        }
        if (!nextDate.isAfter(LocalDate.now())) reportDate.value = nextDate
    }

    private fun buildUiState(
        balances: List<com.leessmin.wallet.data.local.DailyBalanceEntity>,
        settings: WalletSettings,
        selectedPeriod: ReportPeriod,
        selectedDate: LocalDate
    ): WalletUiState {
        val today = LocalDate.now()
        val cycleStart = cycleStart(today, settings.payday)
        val nextPaydayMonth = YearMonth.from(cycleStart).plusMonths(1)
        val nextPayday = nextPaydayMonth.atDay(minOf(settings.payday, nextPaydayMonth.lengthOfMonth()))
        val todayRecord = balances.firstOrNull { it.date == today.toString() }
        val currentBalance = todayRecord?.remaining
            ?: balances.lastOrNull { it.date >= cycleStart.toString() && it.date <= today.toString() }?.remaining
            ?: settings.cycleBudget
        val daysRemaining = ChronoUnit.DAYS.between(today, nextPayday).coerceAtLeast(1)
        val rangeStart = when (selectedPeriod) {
            ReportPeriod.DAY -> selectedDate
            ReportPeriod.WEEK -> selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            ReportPeriod.MONTH -> selectedDate.withDayOfMonth(1)
            ReportPeriod.YEAR -> selectedDate.withDayOfYear(1)
        }
        val rangeEnd = when (selectedPeriod) {
            ReportPeriod.DAY -> selectedDate
            ReportPeriod.WEEK -> selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusDays(6)
            ReportPeriod.MONTH -> YearMonth.from(selectedDate).atEndOfMonth()
            ReportPeriod.YEAR -> selectedDate.withMonth(12).withDayOfMonth(31)
        }

        return WalletUiState(
            today = today,
            settings = settings,
            cycleStart = cycleStart,
            nextPayday = nextPayday,
            currentBalance = currentBalance,
            dailySuggestedAmount = currentBalance / daysRemaining,
            daysRemaining = daysRemaining,
            todayBalance = todayRecord?.remaining,
            todaySpent = todayRecord?.spent,
            reportPeriod = selectedPeriod,
            reportDate = selectedDate,
            reportBalances = balances.filter { it.date >= rangeStart.toString() && it.date <= rangeEnd.toString() },
            recentBalances = balances.sortedByDescending { it.date }.take(5)
        )
    }

    private fun cycleStart(date: LocalDate, payday: Int): LocalDate {
        val currentMonth = YearMonth.from(date)
        val candidate = currentMonth.atDay(minOf(payday, currentMonth.lengthOfMonth()))
        if (!date.isBefore(candidate)) return candidate
        val previousMonth = currentMonth.minusMonths(1)
        return previousMonth.atDay(minOf(payday, previousMonth.lengthOfMonth()))
    }
}
