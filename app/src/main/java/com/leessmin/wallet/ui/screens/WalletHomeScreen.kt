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
import com.leessmin.wallet.ui.theme.WalletBlue
import com.leessmin.wallet.ui.theme.WalletInk
import com.leessmin.wallet.ui.theme.WalletMuted
import com.leessmin.wallet.ui.theme.WalletPale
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
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = WalletBlue)
            ) {
                Column(Modifier.fillMaxWidth().padding(24.dp)) {
                    Text("本周期当前剩余金额", color = WalletMuted, fontSize = 14.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("¥${formatMoney(uiState.currentBalance)}", color = WalletInk, fontSize = 39.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = WalletInk.copy(alpha = .12f))
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Metric("每天建议", "¥${formatMoney(uiState.dailySuggestedAmount)}")
                        Metric("剩余天数", "${uiState.daysRemaining}天")
                        Metric(
                            "今日净支出",
                            uiState.todaySpent?.let { if (it >= 0) "¥${formatMoney(it)}" else "增加¥${formatMoney(-it)}" } ?: "待记录"
                        )
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
                Column(Modifier.padding(20.dp)) {
                    Text("更新今天的剩余金额", color = WalletInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text("输入现在还剩多少钱，我们会和昨天的记录对比，算出今天花了多少。", color = WalletMuted, fontSize = 13.sp)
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
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = { onSaveBalance(balanceInput) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                        ) { Text("保存") }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        uiState.todaySpent?.let { amount ->
                            if (amount >= 0) "今天花了 ¥${formatMoney(amount)}" else "余额比昨天多 ¥${formatMoney(-amount)}"
                        } ?: "保存今天的余额后，这里会显示今天花了多少",
                        color = WalletMuted,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(42.dp).background(WalletPale, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("↻", color = WalletInk, fontSize = 22.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("周期概览", color = WalletInk, fontWeight = FontWeight.Bold)
                        Text("${uiState.cycleStart} — ${uiState.nextPayday}", color = WalletMuted, fontSize = 13.sp)
                    }
                    Text("每月${uiState.settings.payday}号", color = WalletInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        item {
            Column {
                Text("最近每日余额", color = WalletInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                if (uiState.recentBalances.isEmpty()) {
                    Text("保存每日余额后，会显示在这里。", color = WalletMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                } else {
                    uiState.recentBalances.forEach { record -> BalanceRow(record) }
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(label, color = WalletMuted, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = WalletInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun BalanceRow(record: DailyBalanceEntity) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(record.date, color = WalletInk, fontWeight = FontWeight.Medium)
            Text(
                record.spent?.let {
                    if (it >= 0) "花销 ¥${formatMoney(it)}" else "余额增加 ¥${formatMoney(-it)}"
                } ?: "花销未计算",
                color = WalletMuted,
                fontSize = 12.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("余额", color = WalletMuted, fontSize = 12.sp)
            Text("¥${formatMoney(record.remaining)}", color = WalletInk, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun formatMoney(value: Double): String = String.format("%.2f", value)
