package com.mova.wallet.di

import android.content.Context
import com.mova.wallet.data.repository.MockWalletRepository
import com.mova.wallet.data.repository.WalletRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val mockWalletRepository = MockWalletRepository(appContext)

    val walletRepository: WalletRepository = mockWalletRepository

    // Keep the concrete type around so we can flip mock modes from the UI.
    fun mockWalletRepository(): MockWalletRepository = mockWalletRepository
}
