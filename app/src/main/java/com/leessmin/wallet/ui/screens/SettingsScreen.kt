package com.leessmin.wallet.ui.screens

import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings as AndroidSettings
import android.widget.Toast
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import com.leessmin.wallet.ui.WalletUiState

@Composable
fun SettingsScreen(
    uiState: WalletUiState,
    onSaveCycle: (String, String) -> Unit,
    onDailyBalanceReminderEnabledChange: (Boolean) -> Unit,
    onDailyBalanceReminderTimeChange: (Int, Int) -> Unit,
    onUpdateBalanceReminderEnabledChange: (Boolean) -> Unit,
    onUpdateBalanceReminderTimeChange: (Int, Int) -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: suspend (String) -> Int,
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
    var showImportConfirmation by remember { mutableStateOf(false) }
    var backupInProgress by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) coroutineScope.launch {
            backupInProgress = true
            try {
                val json = onExportBackup()
                withContext(Dispatchers.IO) {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("无法写入所选文件。")
                    output.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
                }
                Toast.makeText(context, "数据已导出为 JSON 文件。", Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(context, "导出失败：${error.message ?: "请重试。"}", Toast.LENGTH_LONG).show()
            } finally {
                backupInProgress = false
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) coroutineScope.launch {
            backupInProgress = true
            try {
                val json = withContext(Dispatchers.IO) {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: error("无法读取所选文件。")
                    input.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
                val count = onImportBackup(json)
                Toast.makeText(context, "导入完成，已覆盖本地数据，共恢复 $count 条每日余额。", Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(context, "导入失败：${error.message ?: "文件无效或无法读取。"}", Toast.LENGTH_LONG).show()
            } finally {
                backupInProgress = false
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("周期与预算", color = MaterialTheme.colorScheme.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("按发薪日开始一个周期，并设置这段时间的总预算。", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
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
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(),
                        enabled = paydayInput.toIntOrNull()?.let { it in 1..31 } == true && budgetInput.toDoubleOrNull() != null
                    ) { Text("保存周期设置") }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("通知提醒", color = MaterialTheme.colorScheme.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("按你的习惯设定提醒时间", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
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
                    color = if (notificationsAllowed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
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

        item {
            Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("数据备份", color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                    Text("将余额记录和所有设置保存为 JSON 文件，或从备份文件恢复。", color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = .78f), fontSize = 13.sp)
                    Button(
                        onClick = { exportLauncher.launch("wallet-backup-${LocalDate.now()}.json") },
                        enabled = !backupInProgress,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("导出数据到文件") }
                    OutlinedButton(
                        onClick = { showImportConfirmation = true },
                        enabled = !backupInProgress,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("从 JSON 文件导入") }
                }
            }
        }
    }

    if (showImportConfirmation) {
        AlertDialog(
            onDismissRequest = { showImportConfirmation = false },
            title = { Text("导入并覆盖数据？") },
            text = { Text("导入会替换本机所有余额记录、预算周期和通知设置。建议先导出一份当前数据备份。") },
            confirmButton = {
                TextButton(onClick = {
                    showImportConfirmation = false
                    importLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
                }) { Text("选择备份文件") }
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirmation = false }) { Text("取消") }
            }
        )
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
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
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
