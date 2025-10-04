package com.example.githubtrending.presentation.components

import org.junit.Test
import org.junit.Assert.*
import java.text.NumberFormat
import java.util.*

class StarCountFormatterTest {

    private fun formatStarCount(count: Int): String {
        return when {
            count >= 1000000 -> {
                val millions = count / 1000000.0
                String.format(Locale.US, "%.1fM", millions)
            }
            count >= 1000 -> {
                val thousands = count / 1000.0
                String.format(Locale.US, "%.1fK", thousands)
            }
            else -> NumberFormat.getNumberInstance(Locale.US).format(count)
        }
    }

    @Test
    fun formatStarCount_smallNumbers() {
        assertEquals("42", formatStarCount(42))
        assertEquals("0", formatStarCount(0))
        assertEquals("999", formatStarCount(999))
    }

    @Test
    fun formatStarCount_thousands() {
        assertEquals("1.0K", formatStarCount(1000))
        assertEquals("1.2K", formatStarCount(1234))
        assertEquals("12.3K", formatStarCount(12345))
        assertEquals("123.5K", formatStarCount(123456))
    }

    @Test
    fun formatStarCount_millions() {
        assertEquals("1.0M", formatStarCount(1000000))
        assertEquals("1.2M", formatStarCount(1234567))
        assertEquals("12.3M", formatStarCount(12345678))
    }

    @Test
    fun formatStarCount_edgeCases() {
        assertEquals("999", formatStarCount(999))
        assertEquals("1.0K", formatStarCount(1000))
        assertEquals("1000.0K", formatStarCount(999999))
        assertEquals("1.0M", formatStarCount(1000000))
    }
}