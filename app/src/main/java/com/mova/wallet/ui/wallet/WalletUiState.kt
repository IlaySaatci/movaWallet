package com.mova.wallet.ui.wallet

import androidx.annotation.StringRes
import com.mova.wallet.R
import com.mova.wallet.domain.model.WalletDashboard

sealed interface WalletUiState {
    data object Loading : WalletUiState
    data class Success(val dashboard: WalletDashboard) : WalletUiState
    data class Empty(val dashboard: WalletDashboard) : WalletUiState
    data class Error(@StringRes val messageRes: Int = R.string.error_generic) : WalletUiState
}
