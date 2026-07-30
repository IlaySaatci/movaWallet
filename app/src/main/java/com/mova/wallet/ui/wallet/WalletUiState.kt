package com.mova.wallet.ui.wallet

import com.mova.wallet.domain.model.WalletDashboard

sealed interface WalletUiState {
    data object Loading : WalletUiState
    data class Success(val dashboard: WalletDashboard) : WalletUiState
    data class Empty(val dashboard: WalletDashboard) : WalletUiState
    data class Error(val message: String) : WalletUiState
}
