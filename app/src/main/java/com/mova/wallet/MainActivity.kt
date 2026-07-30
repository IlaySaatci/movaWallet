package com.mova.wallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.mova.wallet.ui.theme.MovaWalletTheme
import com.mova.wallet.ui.wallet.WalletDashboardScreen
import com.mova.wallet.ui.wallet.WalletViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as MovaWalletApp).container
        val viewModel = ViewModelProvider(
            this,
            WalletViewModel.factory(
                repository = container.walletRepository,
                mockRepository = container.mockWalletRepository()
            )
        )[WalletViewModel::class.java]

        setContent {
            MovaWalletTheme {
                WalletDashboardScreen(viewModel = viewModel)
            }
        }
    }
}
