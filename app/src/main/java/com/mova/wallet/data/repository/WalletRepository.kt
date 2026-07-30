package com.mova.wallet.data.repository

import com.mova.wallet.domain.model.WalletDashboard

interface WalletRepository {
    suspend fun getDashboard(): Result<WalletDashboard>
}
