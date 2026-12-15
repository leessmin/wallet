package com.leessmin.wallet.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leessmin.wallet.ui.screens.ReportsScreen
import com.leessmin.wallet.ui.screens.SettingsScreen
import com.leessmin.wallet.ui.screens.WalletHomeScreen
import com.leessmin.wallet.ui.theme.WalletBackground
import com.leessmin.wallet.ui.theme.WalletBlue
import com.leessmin.wallet.ui.theme.WalletBlueSelected
import com.leessmin.wallet.ui.theme.WalletInk
import com.leessmin.wallet.ui.theme.WalletMuted
import java.time.format.DateTimeFormatter

private enum class WalletDestination(val label: String, val symbol: String) {
    WALLET("钱包", "¥"),
    REPORTS("报表", "▤"),
    SETTINGS("设置", "⚙")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletApp(viewModel: WalletViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var destinationName by rememberSaveable { mutableStateOf(WalletDestination.WALLET.name) }
    val destination = WalletDestination.valueOf(destinationName)

    Scaffold(
        containerColor = WalletBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("我的钱包", color = WalletInk)
                        Text(
                            uiState.today.format(DateTimeFormatter.ISO_LOCAL_DATE),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = WalletBlue) {
                WalletDestination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destinationName = item.name },
                        icon = { Text(item.symbol) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.ui.graphics.Color.White,
                            selectedTextColor = androidx.compose.ui.graphics.Color.White,
                            indicatorColor = WalletBlueSelected,
                            unselectedIconColor = WalletMuted,
                            unselectedTextColor = WalletMuted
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
