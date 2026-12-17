package com.leessmin.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leessmin.wallet.data.local.DailyBalanceEntity
import com.leessmin.wallet.ui.WalletUiState
import java.time.LocalDate

@Composable
fun WalletHomeScreen(
    uiState: WalletUiState,
    onSaveBalance: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var balanceInput by remember(uiState.today, uiState.todayBalance) {
        mutableStateOf(uiState.todayBalance?.let(::formatMoney).orEmpty())
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("本周期预算", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(9.dp))
            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.fillMaxWidth().padding(24.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("本周期可用余额", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("每月${uiState.settings.payday}日重置", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    Text("¥${formatMoney(uiState.currentBalance)}", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Metric("每天还能花费", "¥${formatMoney(uiState.dailySuggestedAmount)}", Modifier.weight(1f))
                        Metric("还剩", "${uiState.daysRemaining} 天", Modifier.weight(1f))
                        Metric(
                            "今日花销",
                            uiState.todaySpent?.let { if (it >= 0) "¥${formatMoney(it)}" else "+¥${formatMoney(-it)}" } ?: "待记录",
                            Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("记一笔今天的余额", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text("输入现在还剩多少钱，我们会和昨天的记录对比，算出今天花了多少。", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = balanceInput,
                            onValueChange = { balanceInput = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("今天还剩") },
                            prefix = { Text("¥") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Button(
                            onClick = { onSaveBalance(balanceInput) },
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                        ) { Text("保存") }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        uiState.todaySpent?.let { amount ->
                            if (amount >= 0) "今天花了 ¥${formatMoney(amount)}" else "余额比昨天多 ¥${formatMoney(-amount)}"
                        } ?: "保存今天的余额后，这里会显示今天花了多少",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(42.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("↻", color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("周期概览", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("${uiState.cycleStart} — ${uiState.nextPayday}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                    Text("每月${uiState.settings.payday}号", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        item {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("最近记录", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("每天记录余额，自动算出花销", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                    Text("${uiState.recentBalances.size} 条", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                if (uiState.recentBalances.isEmpty()) {
                    Text("保存每日余额后，会显示在这里。", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                } else {
                    uiState.recentBalances.forEach { record -> BalanceRow(record) }
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = .48f), RoundedCornerShape(18.dp))
            .padding(horizontal = 11.dp, vertical = 12.dp)
    ) {
        Text(label, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .72f), fontSize = 11.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
private fun BalanceRow(record: DailyBalanceEntity) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(record.date, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
            Text(
                record.spent?.let {
                    if (it >= 0) "花销 ¥${formatMoney(it)}" else "余额增加 ¥${formatMoney(-it)}"
                } ?: "花销未计算",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("余额", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text("¥${formatMoney(record.remaining)}", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

private fun formatMoney(value: Double): String = String.format("%.2f", value)
