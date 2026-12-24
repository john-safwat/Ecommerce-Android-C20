package com.route.ecommercec20.core.utils

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {
    fun formatAmount(
        amount: Double,
        locale: Locale = Locale.getDefault(),
    ): String {
        val formatter = NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
            isGroupingUsed = true
        }
        return formatter.format(amount)
    }

    fun formatRating(
        rating: Double,
        locale: Locale = Locale.getDefault(),
    ): String = String.format(locale, "%.1f", rating)

    fun formatCount(
        count: Long,
        locale: Locale = Locale.getDefault(),
    ): String {
        val formatter = NumberFormat.getIntegerInstance(locale).apply {
            isGroupingUsed = true
        }
        return formatter.format(count)
    }
}
