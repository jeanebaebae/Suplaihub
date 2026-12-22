package com.example.suplaihub.data.util

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val idNumberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    private const val MAX_NUMERIC_DIGITS = 15

    fun formatRupiah(amount: Double): String {
        return "Rp ${idNumberFormat.format(amount.toLong())}"
    }

    fun formatNumber(value: Int): String {
        return idNumberFormat.format(value)
    }

    fun formatNumber(value: Long): String {
        return idNumberFormat.format(value)
    }

    fun formatDigitsWithDots(rawDigits: String): String {
        val digitsOnly = rawDigits.filter { it.isDigit() }.take(MAX_NUMERIC_DIGITS)
        if (digitsOnly.isEmpty()) return ""
        val normalized = digitsOnly.trimStart('0').ifEmpty { "0" }
        val sb = StringBuilder()
        val len = normalized.length
        for (i in 0 until len) {
            sb.append(normalized[i])
            val remaining = len - 1 - i
            if (remaining > 0 && remaining % 3 == 0) {
                sb.append('.')
            }
        }
        return sb.toString()
    }

    fun parseDigitsToLong(text: CharSequence?): Long? {
        val digits = text?.toString().orEmpty().filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return digits.toLongOrNull()
    }

    fun attachThousandSeparator(editText: EditText) {
        editText.addTextChangedListener(object : TextWatcher {
            private var isUpdating = false
            private var deletingDotAtIndex = -1

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                if (isUpdating || s == null) return
                deletingDotAtIndex = if (count == 1 && after == 0 && start < s.length && s[start] == '.') {
                    start
                } else {
                    -1
                }
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                if (isUpdating || s == null) return
                isUpdating = true
                try {
                    val original = s.toString()
                    var cursorPos = editText.selectionStart.coerceIn(0, original.length)

                    // Jika pengguna menekan backspace tepat pada tanda titik '.', hapus juga 1 digit di kirinya
                    var workingText = original
                    if (deletingDotAtIndex > 0 && deletingDotAtIndex <= workingText.length) {
                        val digitIdxToRemove = deletingDotAtIndex - 1
                        workingText = workingText.removeRange(digitIdxToRemove, deletingDotAtIndex)
                        if (cursorPos > digitIdxToRemove) {
                            cursorPos = (cursorPos - 1).coerceAtLeast(0)
                        }
                    }
                    deletingDotAtIndex = -1

                    val digitsBeforeCursor = workingText
                        .take(cursorPos)
                        .count { it.isDigit() }

                    val formatted = formatDigitsWithDots(workingText)
                    if (formatted != original) {
                        editText.setText(formatted)
                    }

                    // Hitung posisi kursor yang tepat berdasarkan jumlah digit di sebelah kiri kursor
                    var targetCursor = 0
                    var seenDigits = 0
                    for (i in formatted.indices) {
                        if (seenDigits >= digitsBeforeCursor) break
                        if (formatted[i].isDigit()) {
                            seenDigits++
                        }
                        targetCursor = i + 1
                    }
                    editText.setSelection(targetCursor.coerceIn(0, formatted.length))
                } finally {
                    isUpdating = false
                }
            }
        })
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
