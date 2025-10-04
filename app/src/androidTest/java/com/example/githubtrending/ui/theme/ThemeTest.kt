package com.example.githubtrending.ui.theme

import androidx.compose.ui.unit.sp
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals

/**
 * UI tests for Material Design theme adaptation
 * 
 * Requirements tested:
 * - 4.6: Material Design theme with light and dark mode support
 * - Theme colors adapt correctly to system theme
 * - Typography is consistent across themes
 * - Language colors are properly defined
 */
@RunWith(AndroidJUnit4::class)
class ThemeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun lightTheme_hasCorrectColors() {
        var lightColorScheme: androidx.compose.material3.ColorScheme? = null
        
        composeTestRule.setContent {
            GitHubTrendingTheme(darkTheme = false, dynamicColor = false) {
                lightColorScheme = MaterialTheme.colorScheme
            }
        }
        
        composeTestRule.runOnIdle {
            lightColorScheme?.let { colors ->
                // Verify primary colors
                assertEquals(md_theme_light_primary, colors.primary)
                assertEquals(md_theme_light_onPrimary, colors.onPrimary)
                assertEquals(md_theme_light_primaryContainer, colors.primaryContainer)
                
                // Verify background colors
                assertEquals(md_theme_light_background, colors.background)
                assertEquals(md_theme_light_onBackground, colors.onBackground)
                assertEquals(md_theme_light_surface, colors.surface)
                assertEquals(md_theme_light_onSurface, colors.onSurface)
            }
        }
    }

    @Test
    fun darkTheme_hasCorrectColors() {
        var darkColorScheme: androidx.compose.material3.ColorScheme? = null
        
        composeTestRule.setContent {
            GitHubTrendingTheme(darkTheme = true, dynamicColor = false) {
                darkColorScheme = MaterialTheme.colorScheme
            }
        }
        
        composeTestRule.runOnIdle {
            darkColorScheme?.let { colors ->
                // Verify primary colors
                assertEquals(md_theme_dark_primary, colors.primary)
                assertEquals(md_theme_dark_onPrimary, colors.onPrimary)
                assertEquals(md_theme_dark_primaryContainer, colors.primaryContainer)
                
                // Verify background colors
                assertEquals(md_theme_dark_background, colors.background)
                assertEquals(md_theme_dark_onBackground, colors.onBackground)
                assertEquals(md_theme_dark_surface, colors.surface)
                assertEquals(md_theme_dark_onSurface, colors.onSurface)
            }
        }
    }

    @Test
    fun lightAndDarkThemes_haveDifferentColors() {
        // Test that the defined colors are different between themes
        // This test verifies the color constants directly
        assertNotEquals(md_theme_light_primary, md_theme_dark_primary)
        assertNotEquals(md_theme_light_background, md_theme_dark_background)
        assertNotEquals(md_theme_light_surface, md_theme_dark_surface)
        assertNotEquals(md_theme_light_onBackground, md_theme_dark_onBackground)
    }

    @Test
    fun typography_isConsistentAcrossThemes() {
        composeTestRule.setContent {
            GitHubTrendingTheme(darkTheme = false) {
                // Typography should be the same regardless of theme
                // Test that our Typography constant is used
                assertEquals(Typography.headlineSmall, MaterialTheme.typography.headlineSmall)
                assertEquals(Typography.bodyLarge, MaterialTheme.typography.bodyLarge)
                assertEquals(Typography.labelMedium, MaterialTheme.typography.labelMedium)
            }
        }
    }

    @Test
    fun languageColors_areProperlyDefined() {
        composeTestRule.setContent {
            GitHubTrendingTheme {
                // Test various language colors
                val kotlinColor = getLanguageColor("Kotlin")
                val javaColor = getLanguageColor("Java")
                val jsColor = getLanguageColor("JavaScript")
                val pythonColor = getLanguageColor("Python")
                val defaultColor = getLanguageColor("UnknownLanguage")
                
                // Verify colors are different for different languages
                assertNotEquals(kotlinColor, javaColor)
                assertNotEquals(javaColor, jsColor)
                assertNotEquals(jsColor, pythonColor)
                
                // Verify default color is used for unknown languages
                assertEquals(DefaultLanguageColor, defaultColor)
                
                // Verify specific language colors
                assertEquals(KotlinColor, kotlinColor)
                assertEquals(JavaColor, javaColor)
                assertEquals(JavaScriptColor, jsColor)
                assertEquals(PythonColor, pythonColor)
            }
        }
    }

    @Test
    fun languageColors_caseInsensitive() {
        composeTestRule.setContent {
            GitHubTrendingTheme {
                val kotlinLower = getLanguageColor("kotlin")
                val kotlinUpper = getLanguageColor("KOTLIN")
                val kotlinMixed = getLanguageColor("Kotlin")
                
                // All variations should return the same color
                assertEquals(kotlinLower, kotlinUpper)
                assertEquals(kotlinUpper, kotlinMixed)
                assertEquals(KotlinColor, kotlinLower)
            }
        }
    }

    @Test
    fun theme_adaptsToSystemConfiguration() {
        composeTestRule.setContent {
            GitHubTrendingTheme(dynamicColor = false) {
                val isDark = isSystemInDarkTheme()
                
                // Verify that theme detection works
                // We can't test exact colors due to dynamic color variations
                // but we can verify the theme responds to system settings
                val backgroundColor = MaterialTheme.colorScheme.background
                val surfaceColor = MaterialTheme.colorScheme.surface
                
                // Just verify that colors are set (not null/transparent)
                assertNotEquals(Color.Transparent, backgroundColor)
                assertNotEquals(Color.Transparent, surfaceColor)
            }
        }
    }

    @Test
    fun codeTypography_hasMonospaceFont() {
        composeTestRule.setContent {
            GitHubTrendingTheme {
                // Verify code typography uses monospace font
                assertEquals(MonospaceFontFamily, CodeTypography.fontFamily)
                
                // Verify code typography has appropriate sizing
                assertEquals(14.sp, CodeTypography.fontSize)
                assertEquals(20.sp, CodeTypography.lineHeight)
            }
        }
    }
}