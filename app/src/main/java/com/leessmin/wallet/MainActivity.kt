package com.leessmin.wallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.leessmin.wallet.ui.WalletApp
import com.leessmin.wallet.ui.WalletViewModel
import com.leessmin.wallet.ui.theme.WalletTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val app = application as WalletApplication
        val viewModel = ViewModelProvider(
            this,
            app.appContainer.walletViewModelFactory
        )[WalletViewModel::class.java]

        setContent {
            WalletTheme {
                WalletApp(viewModel)
            }
        }
    }
}
