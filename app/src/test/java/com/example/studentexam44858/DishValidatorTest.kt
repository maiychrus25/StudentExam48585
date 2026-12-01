package com.example.studentexam44858

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DishValidatorTest {

    @Test
    fun detectsBlankAndWhitespaceFields() {
        assertTrue(DishValidator.isMissing(""))
        assertTrue(DishValidator.isMissing("   \t\n "))
        assertFalse(DishValidator.isMissing("Bánh kem dâu"))
    }

    @Test
    fun validatesAsciiNumericPriceWithoutOverflow() {
        assertTrue(DishValidator.isValidPrice("100000"))
        assertTrue(DishValidator.isValidPrice("  15000000000  "))
        assertTrue(DishValidator.isValidPrice("0"))
        assertFalse(DishValidator.isValidPrice(""))
        assertFalse(DishValidator.isValidPrice("   "))
        assertFalse(DishValidator.isValidPrice("100k"))
        assertFalse(DishValidator.isValidPrice("-50000"))
        assertFalse(DishValidator.isValidPrice("12.5"))
        assertFalse(DishValidator.isValidPrice("١٢٣٤"))
    }

    @Test
    fun formatsPriceWithThousandsSeparatorAndDongUnit() {
        assertEquals("100,000đ", DishValidator.formatPriceVnd("100000"))
        assertEquals("100,000đ", DishValidator.formatPriceVnd("00100000"))
        assertEquals("15,000,000,000đ", DishValidator.formatPriceVnd("15000000000"))
        assertEquals("0đ", DishValidator.formatPriceVnd("000"))
    }
}
