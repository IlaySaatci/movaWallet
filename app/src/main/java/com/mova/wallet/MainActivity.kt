package com.mova.wallet

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.mova.wallet.ui.MovaApp
import com.mova.wallet.ui.theme.MovaWalletTheme
import com.mova.wallet.ui.wallet.WalletViewModel

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as MovaWalletApp).container
        val walletViewModel = ViewModelProvider(
            this,
            WalletViewModel.factory(
                repository = container.walletRepository,
                mockRepository = container.mockWalletRepository()
            )
        )[WalletViewModel::class.java]

        setContent {
            MovaWalletTheme {
                MovaApp(walletViewModel = walletViewModel)
            }
        }
    }
}
