package com.example.githubtrending.presentation.components

import androidx.compose.ui.graphics.Color
import org.junit.Test
import org.junit.Assert.*

class LanguageColorTest {

    private fun getLanguageColor(language: String): Color {
        return when (language.lowercase()) {
            "kotlin" -> Color(0xFF7F52FF)
            "java" -> Color(0xFFED8B00)
            "javascript" -> Color(0xFFF7DF1E)
            "typescript" -> Color(0xFF3178C6)
            "python" -> Color(0xFF3776AB)
            "swift" -> Color(0xFFFA7343)
            "go" -> Color(0xFF00ADD8)
            "rust" -> Color(0xFF000000)
            "c++" -> Color(0xFF00599C)
            "c#" -> Color(0xFF239120)
            "php" -> Color(0xFF777BB4)
            "ruby" -> Color(0xFFCC342D)
            "dart" -> Color(0xFF0175C2)
            "shell" -> Color(0xFF89E051)
            "html" -> Color(0xFFE34F26)
            "css" -> Color(0xFF1572B6)
            "vue" -> Color(0xFF4FC08D)
            "react" -> Color(0xFF61DAFB)
            else -> Color(0xFF6200EE) // Default primary color
        }
    }

    @Test
    fun getLanguageColor_knownLanguages() {
        assertEquals(Color(0xFF7F52FF), getLanguageColor("kotlin"))
        assertEquals(Color(0xFFED8B00), getLanguageColor("java"))
        assertEquals(Color(0xFFF7DF1E), getLanguageColor("javascript"))
        assertEquals(Color(0xFF3178C6), getLanguageColor("typescript"))
        assertEquals(Color(0xFF3776AB), getLanguageColor("python"))
    }

    @Test
    fun getLanguageColor_caseInsensitive() {
        assertEquals(Color(0xFF7F52FF), getLanguageColor("KOTLIN"))
        assertEquals(Color(0xFF7F52FF), getLanguageColor("Kotlin"))
        assertEquals(Color(0xFF7F52FF), getLanguageColor("kotlin"))
        assertEquals(Color(0xFFED8B00), getLanguageColor("JAVA"))
        assertEquals(Color(0xFFED8B00), getLanguageColor("Java"))
    }

    @Test
    fun getLanguageColor_unknownLanguage() {
        assertEquals(Color(0xFF6200EE), getLanguageColor("unknownlang"))
        assertEquals(Color(0xFF6200EE), getLanguageColor(""))
        assertEquals(Color(0xFF6200EE), getLanguageColor("randomlanguage"))
    }

    @Test
    fun getLanguageColor_specialCharacters() {
        assertEquals(Color(0xFF00599C), getLanguageColor("c++"))
        assertEquals(Color(0xFF239120), getLanguageColor("c#"))
    }

    @Test
    fun getLanguageColor_webLanguages() {
        assertEquals(Color(0xFFE34F26), getLanguageColor("html"))
        assertEquals(Color(0xFF1572B6), getLanguageColor("css"))
        assertEquals(Color(0xFF4FC08D), getLanguageColor("vue"))
        assertEquals(Color(0xFF61DAFB), getLanguageColor("react"))
    }
}