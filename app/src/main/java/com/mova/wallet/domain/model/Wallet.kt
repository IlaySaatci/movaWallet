package com.mova.wallet.domain.model

data class Wallet(
    val id: String,
    val currency: String,
    val balance: Double,
    val createdAt: String
)
