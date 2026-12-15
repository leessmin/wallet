package com.leessmin.wallet.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leessmin.wallet.ui.screens.ReportsScreen
import com.leessmin.wallet.ui.screens.SettingsScreen
import com.leessmin.wallet.ui.screens.WalletHomeScreen
import java.time.format.DateTimeFormatter

private enum class WalletDestination(val label: String) {
    WALLET("钱包"),
    REPORTS("报表"),
    SETTINGS("设置")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletApp(viewModel: WalletViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = isSystemInDarkTheme()
    var destinationName by rememberSaveable { mutableStateOf(WalletDestination.WALLET.name) }
    val destination = WalletDestination.valueOf(destinationName)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("我的钱包", color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            uiState.today.format(DateTimeFormatter.ISO_LOCAL_DATE),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.primaryContainer, tonalElevation = 0.dp) {
                WalletDestination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destinationName = item.name },
                        icon = {
                            NavigationIcon(
                                item,
                                if (destination == item) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = if (darkTheme) Color(0xFF496F8D) else MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { contentPadding ->
        when (destination) {
            WalletDestination.WALLET -> WalletHomeScreen(
                uiState = uiState,
                onSaveBalance = viewModel::saveTodayBalance,
                modifier = Modifier.padding(contentPadding)
            )

            WalletDestination.REPORTS -> ReportsScreen(
                uiState = uiState,
                onSelectPeriod = viewModel::selectReportPeriod,
                onSelectDate = viewModel::selectReportDate,
                onMoveDate = viewModel::moveReportDate,
                modifier = Modifier.padding(contentPadding)
            )

            WalletDestination.SETTINGS -> SettingsScreen(
                uiState = uiState,
                onSaveCycle = viewModel::saveCycleSettings,
                onDailyBalanceReminderEnabledChange = viewModel::setDailyBalanceReminderEnabled,
                onDailyBalanceReminderTimeChange = viewModel::setDailyBalanceReminderTime,
                onUpdateBalanceReminderEnabledChange = viewModel::setUpdateBalanceReminderEnabled,
                onUpdateBalanceReminderTimeChange = viewModel::setUpdateBalanceReminderTime,
                onExportBackup = viewModel::exportBackupJson,
                onImportBackup = viewModel::importBackupJson,
                modifier = Modifier.padding(contentPadding)
            )
        }
    }
}

@Composable
private fun NavigationIcon(destination: WalletDestination, color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (destination) {
            WalletDestination.WALLET -> {
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .25f), size = androidx.compose.ui.geometry.Size(size.width * .76f, size.height * .58f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()), style = stroke)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .4f), androidx.compose.ui.geometry.Offset(size.width * .88f, size.height * .4f), strokeWidth = 1.8.dp.toPx())
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * .58f, size.height * .49f), size = androidx.compose.ui.geometry.Size(size.width * .3f, size.height * .19f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()), style = stroke)
                drawCircle(color, radius = 1.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * .68f, size.height * .585f))
            }
            WalletDestination.REPORTS -> {
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .18f, size.height * .84f), androidx.compose.ui.geometry.Offset(size.width * .84f, size.height * .84f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .84f), androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .16f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .34f, size.height * .52f), androidx.compose.ui.geometry.Size(size.width * .12f, size.height * .32f), androidx.compose.ui.geometry.CornerRadius(1.dp.toPx()))
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .55f, size.height * .36f), androidx.compose.ui.geometry.Size(size.width * .12f, size.height * .48f), androidx.compose.ui.geometry.CornerRadius(1.dp.toPx()))
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .76f, size.height * .2f), androidx.compose.ui.geometry.Size(size.width * .12f, size.height * .64f), androidx.compose.ui.geometry.CornerRadius(1.dp.toPx()))
            }
            WalletDestination.SETTINGS -> {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                drawCircle(color, radius = size.minDimension * .29f, center = center, style = stroke)
                drawCircle(color, radius = size.minDimension * .1f, center = center, style = stroke)
                for (angle in 0 until 8) {
                    val radians = Math.toRadians(angle * 45.0)
                    val inner = size.minDimension * .34f
                    val outer = size.minDimension * .45f
                    drawLine(color,
                        androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(radians).toFloat() * inner, center.y + kotlin.math.sin(radians).toFloat() * inner),
                        androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(radians).toFloat() * outer, center.y + kotlin.math.sin(radians).toFloat() * outer),
                        strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}
