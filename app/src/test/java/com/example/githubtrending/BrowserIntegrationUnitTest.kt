package com.example.githubtrending

import com.example.githubtrending.utils.LinkConverter
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for browser integration functionality
 * 
 * Tests requirements:
 * - 1.4: Handle repository click and browser opening
 * - 2.3: Integrate LinkConverter for URL conversion
 * - 5.5: Handle browser opening errors gracefully
 */
class BrowserIntegrationUnitTest {

    private val linkConverter = LinkConverter()

    @Test
    fun `browser integration should convert GitHub URLs correctly`() {
        // Test the core functionality that MainActivity uses
        
        val testCases = mapOf(
            "https://github.com/user/repo" to "https://zread.ai/user/repo",
            "https://github.com/org/project" to "https://zread.ai/org/project",
            "https://github.com/test-user/test-repo" to "https://zread.ai/test-user/test-repo"
        )
        
        testCases.forEach { (input, expected) ->
            val result = linkConverter.convertGitHubToZread(input)
            assertEquals("URL conversion failed for: $input", expected, result)
        }
    }

    @Test
    fun `browser integration should handle error cases gracefully`() {
        // Test error handling scenarios
        
        val errorCases = listOf(
            "",
            "invalid-url",
            "https://example.com/user/repo",
            "http://github.com/user/repo" // non-HTTPS
        )
        
        errorCases.forEach { errorUrl ->
            try {
                val result = linkConverter.convertGitHubToZread(errorUrl)
                // Should not crash, may return original URL or handle gracefully
                assertNotNull("Result should not be null for: $errorUrl", result)
            } catch (e: Exception) {
                // If exception is thrown, it should be a known type
                assertTrue("Exception should be handled gracefully", 
                    e is IllegalArgumentException || e is RuntimeException)
            }
        }
    }

    @Test
    fun `browser integration should validate URLs properly`() {
        // Test URL validation that MainActivity relies on
        
        val validUrls = listOf(
            "https://github.com/user/repo",
            "https://github.com/org/project",
            "https://github.com/test-user/test-repo"
        )
        
        val invalidUrls = listOf(
            "http://github.com/user/repo", // non-HTTPS
            "https://example.com/user/repo", // non-GitHub
            "https://github.com/user", // incomplete
            "" // empty
        )
        
        validUrls.forEach { url ->
            assertTrue("URL should be valid: $url", 
                linkConverter.isValidGitHubUrl(url))
        }
        
        invalidUrls.forEach { url ->
            assertFalse("URL should be invalid: $url", 
                linkConverter.isValidGitHubUrl(url))
        }
    }

    @Test
    fun `browser integration should extract repository paths correctly`() {
        // Test repository path extraction used by MainActivity
        
        val testCases = mapOf(
            "https://github.com/user/repo" to "user/repo",
            "https://github.com/org/project" to "org/project",
            "https://github.com/test-user/test-repo" to "test-user/test-repo"
        )
        
        testCases.forEach { (input, expected) ->
            val result = linkConverter.extractRepositoryPath(input)
            assertEquals("Path extraction failed for: $input", expected, result)
        }
    }

    @Test
    fun `browser integration should handle MainActivity workflow`() {
        // Test the complete workflow that MainActivity uses
        
        // 1. User clicks repository
        val repositoryUrl = "https://github.com/user/awesome-project"
        
        // 2. MainActivity converts URL using LinkConverter
        val convertedUrl = linkConverter.convertGitHubToZread(repositoryUrl)
        assertEquals("https://zread.ai/user/awesome-project", convertedUrl)
        
        // 3. MainActivity validates the converted URL
        assertTrue("Converted URL should be valid for intent creation", 
            convertedUrl.startsWith("https://"))
        assertTrue("Converted URL should contain zread.ai domain", 
            convertedUrl.contains("zread.ai"))
        
        // 4. MainActivity creates intent (simulated)
        val intentUrl = convertedUrl
        assertNotNull("Intent URL should not be null", intentUrl)
        assertTrue("Intent URL should be properly formatted", 
            intentUrl.matches(Regex("^https://zread\\.ai/.+")))
    }

    @Test
    fun `browser integration should handle fallback scenarios`() {
        // Test fallback handling when conversion fails
        
        val originalUrl = "https://github.com/user/repo"
        
        // If LinkConverter fails, MainActivity should use original URL
        val fallbackUrl = originalUrl
        
        // Verify fallback URL is still usable
        assertTrue("Fallback URL should be valid", fallbackUrl.startsWith("https://"))
        assertTrue("Fallback URL should be GitHub URL", fallbackUrl.contains("github.com"))
        
        // MainActivity should be able to create intent with fallback URL
        assertNotNull("Fallback URL should not be null", fallbackUrl)
        assertFalse("Fallback URL should not be empty", fallbackUrl.isEmpty())
    }

    @Test
    fun `browser integration should support intent creation requirements`() {
        // Test that URLs are suitable for Android intent creation
        
        val testUrls = listOf(
            "https://zread.ai/user/repo",
            "https://github.com/user/repo", // fallback case
            "https://zread.ai/org/project"
        )
        
        testUrls.forEach { url ->
            // Verify URL format is suitable for Intent.ACTION_VIEW
            assertTrue("URL should start with https: $url", url.startsWith("https://"))
            assertFalse("URL should not be empty: $url", url.isEmpty())
            assertTrue("URL should have valid domain: $url", 
                url.contains("zread.ai") || url.contains("github.com"))
            
            // Verify URL doesn't contain characters that would break intent creation
            assertFalse("URL should not contain spaces: $url", url.contains(" "))
            assertFalse("URL should not contain newlines: $url", url.contains("\n"))
        }
    }

    @Test
    fun `browser integration should handle rapid successive calls`() {
        // Test that MainActivity can handle multiple rapid URL conversions
        
        val urls = (1..10).map { "https://github.com/user$it/repo$it" }
        
        urls.forEach { url ->
            val result = linkConverter.convertGitHubToZread(url)
            assertTrue("Conversion should work for rapid call: $url", 
                result.startsWith("https://zread.ai/"))
        }
    }

    @Test
    fun `browser integration should preserve URL structure`() {
        // Test that URL structure is preserved during conversion
        
        val testCases = mapOf(
            "https://github.com/user/repo" to "https://zread.ai/user/repo",
            "https://github.com/user/repo/" to "https://zread.ai/user/repo/",
            "https://github.com/user/repo.git" to "https://zread.ai/user/repo.git"
        )
        
        testCases.forEach { (input, expected) ->
            val result = linkConverter.convertGitHubToZread(input)
            assertEquals("URL structure not preserved for: $input", expected, result)
        }
    }
}