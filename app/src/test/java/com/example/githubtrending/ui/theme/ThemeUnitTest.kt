package com.example.githubtrending.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals


/**
 * Unit tests for theme components
 * 
 * Requirements tested:
 * - 4.6: Material Design theme configuration
 * - Color definitions are correct
 * - Typography specifications are proper
 * - Language color mapping works correctly
 */
class ThemeUnitTest {

    @Test
    fun lightThemeColors_areCorrectlyDefined() {
        // Test primary colors
        assertEquals(Color(0xFF0366d6), md_theme_light_primary)
        assertEquals(Color(0xFFFFFFFF), md_theme_light_onPrimary)
        assertEquals(Color(0xFFD6E3FF), md_theme_light_primaryContainer)
        assertEquals(Color(0xFF001C3B), md_theme_light_onPrimaryContainer)
        
        // Test background colors
        assertEquals(Color(0xFFFFFBFF), md_theme_light_background)
        assertEquals(Color(0xFF1C1B1F), md_theme_light_onBackground)
        assertEquals(Color(0xFFF6F8FA), md_theme_light_surface)
        assertEquals(Color(0xFF24292e), md_theme_light_onSurface)
        
        // Test semantic colors
        assertEquals(Color(0xFF28a745), md_theme_light_tertiary) // Success color
        assertEquals(Color(0xFFd73a49), md_theme_light_error) // Error color
    }

    @Test
    fun darkThemeColors_areCorrectlyDefined() {
        // Test primary colors
        assertEquals(Color(0xFFAAC7FF), md_theme_dark_primary)
        assertEquals(Color(0xFF002E69), md_theme_dark_onPrimary)
        assertEquals(Color(0xFF004494), md_theme_dark_primaryContainer)
        assertEquals(Color(0xFFD6E3FF), md_theme_dark_onPrimaryContainer)
        
        // Test background colors
        assertEquals(Color(0xFF0d1117), md_theme_dark_background)
        assertEquals(Color(0xFFE6E1E5), md_theme_dark_onBackground)
        assertEquals(Color(0xFF161b22), md_theme_dark_surface)
        assertEquals(Color(0xFFf0f6fc), md_theme_dark_onSurface)
        
        // Test semantic colors
        assertEquals(Color(0xFF8CD49C), md_theme_dark_tertiary) // Success color
        assertEquals(Color(0xFFFFB4AB), md_theme_dark_error) // Error color
    }

    @Test
    fun lightAndDarkThemes_haveDifferentColors() {
        // Primary colors should be different
        assertNotEquals(md_theme_light_primary, md_theme_dark_primary)
        assertNotEquals(md_theme_light_onPrimary, md_theme_dark_onPrimary)
        
        // Background colors should be different
        assertNotEquals(md_theme_light_background, md_theme_dark_background)
        assertNotEquals(md_theme_light_surface, md_theme_dark_surface)
        assertNotEquals(md_theme_light_onBackground, md_theme_dark_onBackground)
        assertNotEquals(md_theme_light_onSurface, md_theme_dark_onSurface)
    }

    @Test
    fun typography_hasCorrectSpecifications() {
        // Test display styles
        assertEquals(DefaultFontFamily, Typography.displayLarge.fontFamily)
        assertEquals(FontWeight.Normal, Typography.displayLarge.fontWeight)
        assertEquals(57.sp, Typography.displayLarge.fontSize)
        assertEquals(64.sp, Typography.displayLarge.lineHeight)
        
        // Test headline styles
        assertEquals(DefaultFontFamily, Typography.headlineSmall.fontFamily)
        assertEquals(FontWeight.SemiBold, Typography.headlineSmall.fontWeight)
        assertEquals(24.sp, Typography.headlineSmall.fontSize)
        assertEquals(32.sp, Typography.headlineSmall.lineHeight)
        
        // Test body styles
        assertEquals(DefaultFontFamily, Typography.bodyLarge.fontFamily)
        assertEquals(FontWeight.Normal, Typography.bodyLarge.fontWeight)
        assertEquals(16.sp, Typography.bodyLarge.fontSize)
        assertEquals(24.sp, Typography.bodyLarge.lineHeight)
        
        // Test label styles
        assertEquals(DefaultFontFamily, Typography.labelMedium.fontFamily)
        assertEquals(FontWeight.Medium, Typography.labelMedium.fontWeight)
        assertEquals(12.sp, Typography.labelMedium.fontSize)
        assertEquals(16.sp, Typography.labelMedium.lineHeight)
    }

    @Test
    fun codeTypography_hasCorrectSpecifications() {
        assertEquals(MonospaceFontFamily, CodeTypography.fontFamily)
        assertEquals(FontWeight.Normal, CodeTypography.fontWeight)
        assertEquals(14.sp, CodeTypography.fontSize)
        assertEquals(20.sp, CodeTypography.lineHeight)
        assertEquals(0.sp, CodeTypography.letterSpacing)
    }

    @Test
    fun fontFamilies_areCorrectlyDefined() {
        assertEquals(FontFamily.Default, DefaultFontFamily)
        assertEquals(FontFamily.Monospace, MonospaceFontFamily)
    }

    @Test
    fun languageColors_areCorrectlyMapped() {
        // Test specific language colors
        assertEquals(Color(0xFFb07219), JavaColor)
        assertEquals(Color(0xFFA97BFF), KotlinColor)
        assertEquals(Color(0xFFf1e05a), JavaScriptColor)
        assertEquals(Color(0xFF2b7489), TypeScriptColor)
        assertEquals(Color(0xFF3572A5), PythonColor)
        assertEquals(Color(0xFFffac45), SwiftColor)
        assertEquals(Color(0xFFf34b7d), CppColor)
        assertEquals(Color(0xFF555555), CColor)
        assertEquals(Color(0xFF00ADD8), GoColor)
        assertEquals(Color(0xFFdea584), RustColor)
        assertEquals(Color(0xFF4F5D95), PHPColor)
        assertEquals(Color(0xFF701516), RubyColor)
        assertEquals(Color(0xFF239120), CSharpColor)
        assertEquals(Color(0xFF00B4AB), DartColor)
        assertEquals(Color(0xFF586069), DefaultLanguageColor)
    }

    @Test
    fun languageColors_areDifferentFromEachOther() {
        val colors = listOf(
            JavaColor, KotlinColor, JavaScriptColor, TypeScriptColor,
            PythonColor, SwiftColor, CppColor, CColor, GoColor,
            RustColor, PHPColor, RubyColor, CSharpColor, DartColor
        )
        
        // Verify all colors are unique
        val uniqueColors = colors.toSet()
        assertEquals("All language colors should be unique", colors.size, uniqueColors.size)
        
        // Verify none of the language colors match the default
        colors.forEach { color ->
            assertNotEquals("Language color should not match default", DefaultLanguageColor, color)
        }
    }

    @Test
    fun colorContrast_colorsAreDifferent() {
        // Test that foreground and background colors are different
        assertNotEquals("Primary and onPrimary should be different", md_theme_light_primary, md_theme_light_onPrimary)
        assertNotEquals("Surface and onSurface should be different", md_theme_light_surface, md_theme_light_onSurface)
        assertNotEquals("Background and onBackground should be different", md_theme_light_background, md_theme_light_onBackground)
        
        // Test dark theme colors are different
        assertNotEquals("Dark primary and onPrimary should be different", md_theme_dark_primary, md_theme_dark_onPrimary)
        assertNotEquals("Dark surface and onSurface should be different", md_theme_dark_surface, md_theme_dark_onSurface)
        assertNotEquals("Dark background and onBackground should be different", md_theme_dark_background, md_theme_dark_onBackground)
    }
}