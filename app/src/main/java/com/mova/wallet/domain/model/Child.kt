package com.mova.wallet.domain.model

data class Child(
    val id: String,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String?,
    val age: Int,
    val grade: String,
    val walletBalance: Double,
    val schoolName: String
) {
    val fullName: String get() = "$firstName $lastName"
    val initials: String
        get() = buildString {
            firstName.firstOrNull()?.let(::append)
            lastName.firstOrNull()?.let(::append)
        }.uppercase()
}
