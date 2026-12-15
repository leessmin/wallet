package com.leessmin.wallet.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leessmin.wallet.data.local.DailyBalanceEntity
import com.leessmin.wallet.ui.ReportPeriod
import com.leessmin.wallet.ui.WalletUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters

@Composable
fun ReportsScreen(
    uiState: WalletUiState,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onMoveDate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }
    val reportTotal = uiState.reportBalances.sumOf { it.spent ?: 0.0 }
    val reportCompleteDays = uiState.reportBalances.count { it.spent != null }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("收支报表", color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("看看每段时间的消费变化", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(16.dp)).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ReportPeriod.entries.forEach { period ->
                            val selected = uiState.reportPeriod == period
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                                    .selectable(
                                        selected = selected,
                                        onClick = { onSelectPeriod(period) },
                                        role = Role.Tab
                                    )
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = period.label,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            when (uiState.reportPeriod) {
                                ReportPeriod.DAY, ReportPeriod.WEEK -> DatePickerDialog(
                                    context,
                                    { _, year, month, day -> onSelectDate(LocalDate.of(year, month + 1, day)) },
                                    uiState.reportDate.year,
                                    uiState.reportDate.monthValue - 1,
                                    uiState.reportDate.dayOfMonth
                                ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                                ReportPeriod.MONTH -> showMonthPicker = true
                                ReportPeriod.YEAR -> showYearPicker = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        contentPadding = PaddingValues(vertical = 13.dp)
                    ) {
                        Text("${periodTitle(uiState)} ▾", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onMoveDate(-1) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Text("‹", fontSize = 28.sp, lineHeight = 28.sp)
                                Spacer(Modifier.width(4.dp))
                                Text("上一${uiState.reportPeriod.unit}", fontSize = 13.sp)
                            }
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onMoveDate(1) },
                            enabled = canMoveForward(uiState),
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Text("下一${uiState.reportPeriod.unit}", fontSize = 13.sp)
                                Spacer(Modifier.width(4.dp))
                                Text("›", fontSize = 28.sp, lineHeight = 28.sp)
                            }
                        }
                    }
                    if (uiState.reportPeriod == ReportPeriod.DAY) {
                        val record = uiState.reportBalances.firstOrNull()
                        ReportMetric("当日净支出", record?.spent?.let { "¥${money(it)}" } ?: "暂无完整记录")
                        ReportMetric("当天剩余", record?.let { "¥${money(it.remaining)}" } ?: "未记录")
                    } else {
                        Text("本期净支出", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Text("¥${money(reportTotal)}", color = MaterialTheme.colorScheme.onSurface, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                        HorizontalDivider()
                        ReportMetric("有余额记录", "${uiState.reportBalances.size} 天")
                        ReportMetric("可计算支出", "$reportCompleteDays 天")
                    }
                    Text(
                        "净支出根据相邻日期的余额变化计算；缺少前一日余额的记录不会计入合计。",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (uiState.reportPeriod == ReportPeriod.MONTH || uiState.reportPeriod == ReportPeriod.WEEK) {
            item {
                Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("每日明细", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        if (uiState.reportBalances.isEmpty()) {
                            Text(if (uiState.reportPeriod == ReportPeriod.WEEK) "这一周还没有余额记录。" else "这个月还没有余额记录。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            uiState.reportBalances.forEach { DailyReportRow(it) }
                        }
                    }
                }
            }
        }

        if (uiState.reportPeriod == ReportPeriod.YEAR) {
            item {
                Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("每月净支出", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        if (uiState.reportBalances.isEmpty()) {
                            Text("这一年还没有余额记录。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            uiState.reportBalances.groupBy { YearMonth.parse(it.date.substring(0, 7)) }
                                .toSortedMap()
                                .forEach { (month, entries) ->
                                    ReportMetric("${month.monthValue}月", "¥${money(entries.sumOf { it.spent ?: 0.0 })}")
                                }
                        }
                    }
                }
            }
        }
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            selectedDate = uiState.reportDate,
            today = uiState.today,
            onDismiss = { showMonthPicker = false },
            onSelect = { year, month ->
                onSelectDate(LocalDate.of(year, month, 1))
                showMonthPicker = false
            }
        )
    }

    if (showYearPicker) {
        YearPickerDialog(
            selectedYear = uiState.reportDate.year,
            currentYear = uiState.today.year,
            onDismiss = { showYearPicker = false },
            onSelect = { year ->
                onSelectDate(LocalDate.of(year, 1, 1))
                showYearPicker = false
            }
        )
    }
}

@Composable
private fun MonthPickerDialog(
    selectedDate: LocalDate,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSelect: (Int, Int) -> Unit
) {
    var selectedYear by remember(selectedDate) { mutableIntStateOf(selectedDate.year) }
    var selectedMonth by remember(selectedDate) { mutableIntStateOf(selectedDate.monthValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择月份") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    androidx.compose.material3.IconButton(onClick = { selectedYear-- }, modifier = Modifier.size(48.dp)) { Text("‹", fontSize = 30.sp) }
                    Text("${selectedYear}年", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    androidx.compose.material3.IconButton(onClick = { selectedYear++ }, enabled = selectedYear < today.year, modifier = Modifier.size(48.dp)) { Text("›", fontSize = 30.sp) }
                }
                listOf(1, 5, 9).forEach { firstMonth ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (firstMonth until firstMonth + 4).forEach { month ->
                            val isFutureMonth = selectedYear == today.year && month > today.monthValue
                            val selected = selectedMonth == month
                            Box(
                                Modifier.weight(1f).height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .selectable(selected, enabled = !isFutureMonth, role = Role.RadioButton, onClick = { selectedMonth = month }),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${month}月", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSelect(selectedYear, selectedMonth) },
                enabled = selectedYear < today.year || selectedMonth <= today.monthValue
            ) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun YearPickerDialog(
    selectedYear: Int,
    currentYear: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    var decadeStart by remember(selectedYear) { mutableIntStateOf(selectedYear / 10 * 10) }
    val years = (decadeStart..minOf(decadeStart + 9, currentYear)).toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择年份") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    androidx.compose.material3.IconButton(onClick = { decadeStart = (decadeStart - 10).coerceAtLeast(1900) }, enabled = decadeStart > 1900, modifier = Modifier.size(48.dp)) { Text("‹", fontSize = 30.sp) }
                    Text("${decadeStart}–${minOf(decadeStart + 9, currentYear)}年", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    androidx.compose.material3.IconButton(onClick = { decadeStart += 10 }, enabled = decadeStart + 10 <= currentYear, modifier = Modifier.size(48.dp)) { Text("›", fontSize = 30.sp) }
                }
                years.chunked(3).forEach { rowYears ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowYears.forEach { year ->
                            val selected = year == selectedYear
                            Box(
                                Modifier.weight(1f).height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .selectable(selected, role = Role.RadioButton, onClick = { onSelect(year) }),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$year", color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
                            }
                        }
                        repeat(3 - rowYears.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
    )
}

private val ReportPeriod.label: String
    get() = when (this) {
        ReportPeriod.DAY -> "日报"
        ReportPeriod.WEEK -> "周报"
        ReportPeriod.MONTH -> "月报"
        ReportPeriod.YEAR -> "年报"
    }

private val ReportPeriod.unit: String
    get() = when (this) {
        ReportPeriod.DAY -> "天"
        ReportPeriod.WEEK -> "周"
        ReportPeriod.MONTH -> "月"
        ReportPeriod.YEAR -> "年"
    }

private fun periodTitle(uiState: WalletUiState): String = when (uiState.reportPeriod) {
    ReportPeriod.DAY -> uiState.reportDate.toString()
    ReportPeriod.WEEK -> {
        val start = uiState.reportDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val end = start.plusDays(6)
        "${start.year}年${start.monthValue}月${start.dayOfMonth}日–${end.year}年${end.monthValue}月${end.dayOfMonth}日"
    }
    ReportPeriod.MONTH -> "${uiState.reportDate.year}年${uiState.reportDate.monthValue}月"
    ReportPeriod.YEAR -> "${uiState.reportDate.year}年"
}

private fun canMoveForward(uiState: WalletUiState): Boolean = when (uiState.reportPeriod) {
    ReportPeriod.DAY -> uiState.reportDate < uiState.today
    ReportPeriod.WEEK -> uiState.reportDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(1) <= uiState.today
    ReportPeriod.MONTH -> YearMonth.from(uiState.reportDate).plusMonths(1) <= YearMonth.from(uiState.today)
    ReportPeriod.YEAR -> uiState.reportDate.year < uiState.today.year
}

@Composable
private fun DailyReportRow(record: DailyBalanceEntity) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(record.date, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
            Text("剩余 ¥${money(record.remaining)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Text(record.spent?.let { "¥${money(it)}" } ?: "—", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ReportMetric(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

private fun money(value: Double): String = String.format("%.2f", value)
