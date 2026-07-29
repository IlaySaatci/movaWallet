package com.mova.wallet.domain.model

data class WalletDashboard(
    val wallet: Wallet,
    val children: List<Child>,
    val recentTransactions: List<Transaction>
) {
    val hasNoActivity: Boolean
        get() = children.isEmpty() && recentTransactions.isEmpty()
}
