package com.example.githubtrending.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Get the color associated with a programming language
 */
@Composable
fun getLanguageColor(language: String?): Color {
    return when (language?.lowercase()) {
        "java" -> JavaColor
        "kotlin" -> KotlinColor
        "javascript" -> JavaScriptColor
        "typescript" -> TypeScriptColor
        "python" -> PythonColor
        "swift" -> SwiftColor
        "c++" -> CppColor
        "c" -> CColor
        "go" -> GoColor
        "rust" -> RustColor
        "php" -> PHPColor
        "ruby" -> RubyColor
        "c#" -> CSharpColor
        "dart" -> DartColor
        else -> DefaultLanguageColor
    }
}

/**
 * Check if the current theme is dark
 */
@Composable
fun isDarkTheme(): Boolean {
    return androidx.compose.foundation.isSystemInDarkTheme()
}