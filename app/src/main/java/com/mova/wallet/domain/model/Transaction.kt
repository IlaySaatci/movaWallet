package com.mova.wallet.domain.model

enum class TransactionType {
    INCOME,
    EXPENSE
}

data class Transaction(
    val id: String,
    val type: TransactionType,
    val category: String,
    val description: String,
    val amount: Double,
    val currency: String,
    val date: String,
    val childId: String?,
    val status: String
) {
    val isIncome: Boolean get() = type == TransactionType.INCOME
}
