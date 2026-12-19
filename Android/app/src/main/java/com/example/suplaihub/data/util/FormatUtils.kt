package com.example.suplaihub.data.util

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val idNumberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

    fun formatRupiah(amount: Double): String {
        return "Rp ${idNumberFormat.format(amount.toLong())}"
    }

    fun formatNumber(value: Int): String {
        return idNumberFormat.format(value)
    }

    fun initialsFromName(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "SH"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    fun formatDateIsoShort(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return isoDate.take(10)
    }
}
