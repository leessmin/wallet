package com.leessmin.wallet.ui.screens

import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.app.NotificationManager
import android.content.Intent
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import com.leessmin.wallet.ui.WalletUiState
import com.leessmin.wallet.ui.theme.WalletInk
import com.leessmin.wallet.ui.theme.WalletMuted

@Composable
fun SettingsScreen(
    uiState: WalletUiState,
    onSaveCycle: (String, String) -> Unit,
    onDailyBalanceReminderEnabledChange: (Boolean) -> Unit,
    onDailyBalanceReminderTimeChange: (Int, Int) -> Unit,
    onUpdateBalanceReminderEnabledChange: (Boolean) -> Unit,
    onUpdateBalanceReminderTimeChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notificationManager = context.getSystemService(NotificationManager::class.java)
    val notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || listOf("daily_balance", "update_balance").all {
            notificationManager.getNotificationChannel(it)?.importance != NotificationManager.IMPORTANCE_NONE
        })
    var paydayInput by remember(uiState.settings.payday) { mutableStateOf(uiState.settings.payday.toString()) }
    var budgetInput by remember(uiState.settings.cycleBudget) { mutableStateOf(uiState.settings.cycleBudget.toString()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("周期与预算", color = WalletInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("按发薪日开始一个周期，并设置这段时间的总预算。", color = WalletMuted, fontSize = 13.sp)
                    OutlinedTextField(
                        value = paydayInput,
                        onValueChange = { value ->
                            if (value.isEmpty() || value.toIntOrNull()?.let { it in 1..31 } == true) paydayInput = value
                        },
                        label = { Text("每月周期开始日（1–31号）") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = { value ->
                            if (value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) budgetInput = value
                        },
                        label = { Text("每周期预算") },
                        prefix = { Text("¥") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveCycle(paydayInput, budgetInput) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        enabled = paydayInput.toIntOrNull()?.let { it in 1..31 } == true && budgetInput.toDoubleOrNull() != null
                    ) { Text("保存周期设置") }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("通知设置", color = WalletInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                ReminderSettingCard(
                    title = "今日余额通知",
                    description = "查看本周期剩余金额和今天建议可花额度。",
                    enabled = uiState.settings.dailyBalanceReminderEnabled,
                    hour = uiState.settings.dailyBalanceReminderHour,
                    minute = uiState.settings.dailyBalanceReminderMinute,
                    onEnabledChange = onDailyBalanceReminderEnabledChange,
                    onTimeChange = onDailyBalanceReminderTimeChange,
                    onRequestPermission = { permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
                )
                ReminderSettingCard(
                    title = "更新余额通知",
                    description = "提醒你输入今天还剩多少钱，以计算今天花销。",
                    enabled = uiState.settings.updateBalanceReminderEnabled,
                    hour = uiState.settings.updateBalanceReminderHour,
                    minute = uiState.settings.updateBalanceReminderMinute,
                    onEnabledChange = onUpdateBalanceReminderEnabledChange,
                    onTimeChange = onUpdateBalanceReminderTimeChange,
                    onRequestPermission = { permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
                )
                Text(
                    if (notificationsAllowed) "系统通知权限正常" else "系统通知或其中一个通知渠道已关闭",
                    color = if (notificationsAllowed) WalletMuted else MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
                if (!notificationsAllowed) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("打开系统通知设置") }
                }
            }
        }
    }
}

@Composable
private fun ReminderSettingCard(
    title: String,
    description: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onRequestPermission: () -> Unit
) {
    val context = LocalContext.current
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = WalletInk, fontWeight = FontWeight.Bold)
                    Text(description, color = WalletMuted, fontSize = 13.sp)
                }
                Switch(checked = enabled, onCheckedChange = { value ->
                    onEnabledChange(value)
                    if (value && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                            context, android.Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) onRequestPermission()
                })
            }
            OutlinedButton(
                onClick = {
                    TimePickerDialog(context, { _, selectedHour, selectedMinute ->
                        onTimeChange(selectedHour, selectedMinute)
                        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                                context, android.Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) onRequestPermission()
                    }, hour, minute, true).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) { Text("提醒时间：${"%02d:%02d".format(hour, minute)}") }
        }
    }
}
