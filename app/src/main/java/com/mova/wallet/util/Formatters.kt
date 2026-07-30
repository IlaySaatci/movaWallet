package com.mova.wallet.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object MoneyFormatter {
    private val tryFormat = NumberFormat.getCurrencyInstance(Locale("tr", "TR"))

    fun format(amount: Double): String = tryFormat.format(amount)

    fun formatSigned(amount: Double): String {
        val value = tryFormat.format(abs(amount))
        return when {
            amount > 0 -> "+$value"
            amount < 0 -> "-$value"
            else -> value
        }
    }
}

object DateFormatter {
    private val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val display = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("tr", "TR"))

    fun formatIso(iso: String): String = runCatching {
        val date = parser.parse(iso) ?: return iso
        display.format(date)
    }.getOrDefault(iso)
}
