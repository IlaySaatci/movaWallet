package com.mova.wallet.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WalletDashboardDto(
    val wallet: WalletDto,
    val children: List<ChildDto> = emptyList(),
    @SerialName("recent_transactions")
    val recentTransactions: List<TransactionDto> = emptyList()
)

@Serializable
data class WalletDto(
    val id: String,
    val currency: String,
    val balance: Double,
    @SerialName("created_at")
    val createdAt: String
)

@Serializable
data class ChildDto(
    val id: String,
    @SerialName("first_name")
    val firstName: String,
    @SerialName("last_name")
    val lastName: String,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    val age: Int,
    val grade: String,
    @SerialName("wallet_balance")
    val walletBalance: Double,
    @SerialName("school_name")
    val schoolName: String
)

@Serializable
data class TransactionDto(
    val id: String,
    val type: String,
    val category: String,
    val description: String,
    val amount: Double,
    val currency: String,
    val date: String,
    @SerialName("child_id")
    val childId: String? = null,
    val status: String
)
