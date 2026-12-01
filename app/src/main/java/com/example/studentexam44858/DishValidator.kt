package com.example.studentexam44858

import java.math.BigInteger
import java.text.NumberFormat
import java.util.Locale

// Câu 2a: Tách riêng quy tắc kiểm tra đầy đủ và kiểm tra giá là số để dễ kiểm thử đơn vị.
object DishValidator {
    fun isMissing(value: String): Boolean = value.isBlank()

    fun isValidPrice(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isNotEmpty() && trimmed.all { it in '0'..'9' }
    }

    fun normalizeDigits(value: String): String {
        val trimmed = value.trim()
        if (!isValidPrice(trimmed)) return ""
        return BigInteger(trimmed).toString()
    }

    fun formatPriceVnd(rawDigits: String): String {
        val normalized = normalizeDigits(rawDigits)
        if (normalized.isEmpty()) return rawDigits
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(BigInteger(normalized))
        return "${formatted}đ"
    }
}
