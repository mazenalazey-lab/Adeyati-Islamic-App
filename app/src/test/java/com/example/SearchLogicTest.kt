package com.example

import org.junit.Test
import org.junit.Assert.*
import com.example.ui.normalizeArabicText

class SearchLogicTest {
    @Test
    fun testNormalize() {
        val t1 = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"
        val t2 = normalizeArabicText(t1)
        println("Original: $t1")
        println("Normalized: $t2")
        assertTrue(t2.contains("الحمد"))
    }
}
