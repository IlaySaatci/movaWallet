package com.mova.wallet.data.mapper

import com.mova.wallet.data.dto.ChildDto
import com.mova.wallet.data.dto.TransactionDto
import com.mova.wallet.data.dto.WalletDashboardDto
import com.mova.wallet.data.dto.WalletDto
import com.mova.wallet.domain.model.Child
import com.mova.wallet.domain.model.Transaction
import com.mova.wallet.domain.model.TransactionType
import com.mova.wallet.domain.model.Wallet
import com.mova.wallet.domain.model.WalletDashboard

fun WalletDashboardDto.toDomain(): WalletDashboard = WalletDashboard(
    wallet = wallet.toDomain(),
    children = children.map { it.toDomain() },
    recentTransactions = recentTransactions.map { it.toDomain() }
)

fun WalletDto.toDomain(): Wallet = Wallet(
    id = id,
    currency = currency,
    balance = balance,
    createdAt = createdAt
)

fun ChildDto.toDomain(): Child = Child(
    id = id,
    firstName = firstName,
    lastName = lastName,
    avatarUrl = avatarUrl,
    age = age,
    grade = grade,
    walletBalance = walletBalance,
    schoolName = schoolName
)

fun TransactionDto.toDomain(): Transaction = Transaction(
    id = id,
    type = when (type.lowercase()) {
        "income" -> TransactionType.INCOME
        else -> TransactionType.EXPENSE
    },
    category = category,
    description = description,
    amount = amount,
    currency = currency,
    date = date,
    childId = childId,
    status = status
)
