package com.example.githubtrending.utils

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class LinkConverterTest {
    
    private lateinit var linkConverter: LinkConverter
    
    @Before
    fun setUp() {
        linkConverter = LinkConverter()
    }
    
    // Tests for convertGitHubToZread method
    
    @Test
    fun `convertGitHubToZread should replace github domain with zread domain`() {
        // Given
        val githubUrl = "https://github.com/user/repo"
        
        // When
        val result = linkConverter.convertGitHubToZread(githubUrl)
        
        // Then
        assertEquals("https://zread.ai/user/repo", result)
    }
    
    @Test
    fun `convertGitHubToZread should handle URLs with trailing slash`() {
        // Given
        val githubUrl = "https://github.com/user/repo/"
        
        // When
        val result = linkConverter.convertGitHubToZread(githubUrl)
        
        // Then
        assertEquals("https://zread.ai/user/repo/", result)
    }
    
    @Test
    fun `convertGitHubToZread should handle complex repository names`() {
        // Given
        val githubUrl = "https://github.com/user-name/repo.name-with-dots"
        
        // When
        val result = linkConverter.convertGitHubToZread(githubUrl)
        
        // Then
        assertEquals("https://zread.ai/user-name/repo.name-with-dots", result)
    }
    
    @Test
    fun `convertGitHubToZread should return original URL if not GitHub URL`() {
        // Given
        val nonGitHubUrl = "https://example.com/user/repo"
        
        // When
        val result = linkConverter.convertGitHubToZread(nonGitHubUrl)
        
        // Then
        assertEquals(nonGitHubUrl, result)
    }
    
    @Test
    fun `convertGitHubToZread should handle empty string`() {
        // Given
        val emptyUrl = ""
        
        // When
        val result = linkConverter.convertGitHubToZread(emptyUrl)
        
        // Then
        assertEquals("", result)
    }
    
    @Test
    fun `convertGitHubToZread should handle blank string`() {
        // Given
        val blankUrl = "   "
        
        // When
        val result = linkConverter.convertGitHubToZread(blankUrl)
        
        // Then
        assertEquals("   ", result)
    }
    
    @Test
    fun `convertGitHubToZread should handle URLs with subpaths`() {
        // Given
        val githubUrl = "https://github.com/user/repo/issues/123"
        
        // When
        val result = linkConverter.convertGitHubToZread(githubUrl)
        
        // Then
        assertEquals("https://zread.ai/user/repo/issues/123", result)
    }
    
    // Tests for isValidGitHubUrl method
    
    @Test
    fun `isValidGitHubUrl should return true for valid GitHub repository URL`() {
        // Given
        val validUrl = "https://github.com/user/repo"
        
        // When
        val result = linkConverter.isValidGitHubUrl(validUrl)
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return true for valid GitHub repository URL with trailing slash`() {
        // Given
        val validUrl = "https://github.com/user/repo/"
        
        // When
        val result = linkConverter.isValidGitHubUrl(validUrl)
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return true for repository names with dots and dashes`() {
        // Given
        val validUrl = "https://github.com/user-name/repo.name-with-dots"
        
        // When
        val result = linkConverter.isValidGitHubUrl(validUrl)
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return false for URLs with subpaths`() {
        // Given
        val invalidUrl = "https://github.com/user/repo/issues/123"
        
        // When
        val result = linkConverter.isValidGitHubUrl(invalidUrl)
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return false for non-GitHub URLs`() {
        // Given
        val invalidUrl = "https://example.com/user/repo"
        
        // When
        val result = linkConverter.isValidGitHubUrl(invalidUrl)
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return false for HTTP URLs`() {
        // Given
        val invalidUrl = "http://github.com/user/repo"
        
        // When
        val result = linkConverter.isValidGitHubUrl(invalidUrl)
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return false for empty string`() {
        // Given
        val emptyUrl = ""
        
        // When
        val result = linkConverter.isValidGitHubUrl(emptyUrl)
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `isValidGitHubUrl should return false for malformed URLs`() {
        // Given
        val malformedUrls = listOf(
            "https://github.com/",
            "https://github.com/user",
            "https://github.com/user/",
            "github.com/user/repo",
            "https://github.com/user/repo/extra/path"
        )
        
        // When & Then
        malformedUrls.forEach { url ->
            assertFalse("URL should be invalid: $url", linkConverter.isValidGitHubUrl(url))
        }
    }
    
    // Tests for extractRepositoryPath method
    
    @Test
    fun `extractRepositoryPath should return correct path for valid GitHub URL`() {
        // Given
        val githubUrl = "https://github.com/user/repo"
        
        // When
        val result = linkConverter.extractRepositoryPath(githubUrl)
        
        // Then
        assertEquals("user/repo", result)
    }
    
    @Test
    fun `extractRepositoryPath should return correct path for URL with trailing slash`() {
        // Given
        val githubUrl = "https://github.com/user/repo/"
        
        // When
        val result = linkConverter.extractRepositoryPath(githubUrl)
        
        // Then
        assertEquals("user/repo", result)
    }
    
    @Test
    fun `extractRepositoryPath should return correct path for URL with subpaths`() {
        // Given
        val githubUrl = "https://github.com/user/repo/issues/123"
        
        // When
        val result = linkConverter.extractRepositoryPath(githubUrl)
        
        // Then
        assertEquals("user/repo", result)
    }
    
    @Test
    fun `extractRepositoryPath should return null for non-GitHub URL`() {
        // Given
        val nonGitHubUrl = "https://example.com/user/repo"
        
        // When
        val result = linkConverter.extractRepositoryPath(nonGitHubUrl)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun `extractRepositoryPath should return null for incomplete GitHub URL`() {
        // Given
        val incompleteUrl = "https://github.com/user"
        
        // When
        val result = linkConverter.extractRepositoryPath(incompleteUrl)
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun `extractRepositoryPath should return null for empty string`() {
        // Given
        val emptyUrl = ""
        
        // When
        val result = linkConverter.extractRepositoryPath(emptyUrl)
        
        // Then
        assertNull(result)
    }
    
    // Tests for validateAndConvert method
    
    @Test
    fun `validateAndConvert should return success for valid GitHub URL`() {
        // Given
        val validUrl = "https://github.com/user/repo"
        
        // When
        val result = linkConverter.validateAndConvert(validUrl)
        
        // Then
        assertTrue(result is ConversionResult.Success)
        assertEquals("https://zread.ai/user/repo", (result as ConversionResult.Success).convertedUrl)
    }
    
    @Test
    fun `validateAndConvert should return error for empty URL`() {
        // Given
        val emptyUrl = ""
        
        // When
        val result = linkConverter.validateAndConvert(emptyUrl)
        
        // Then
        assertTrue(result is ConversionResult.Error)
        assertEquals("URL cannot be empty", (result as ConversionResult.Error).message)
    }
    
    @Test
    fun `validateAndConvert should return error for non-HTTPS URL`() {
        // Given
        val httpUrl = "http://github.com/user/repo"
        
        // When
        val result = linkConverter.validateAndConvert(httpUrl)
        
        // Then
        assertTrue(result is ConversionResult.Error)
        assertEquals("URL must use HTTPS", (result as ConversionResult.Error).message)
    }
    
    @Test
    fun `validateAndConvert should return error for non-GitHub URL`() {
        // Given
        val nonGitHubUrl = "https://example.com/user/repo"
        
        // When
        val result = linkConverter.validateAndConvert(nonGitHubUrl)
        
        // Then
        assertTrue(result is ConversionResult.Error)
        assertEquals("URL must be a GitHub URL", (result as ConversionResult.Error).message)
    }
    
    @Test
    fun `validateAndConvert should return error for invalid GitHub URL format`() {
        // Given
        val invalidUrl = "https://github.com/user"
        
        // When
        val result = linkConverter.validateAndConvert(invalidUrl)
        
        // Then
        assertTrue(result is ConversionResult.Error)
        assertEquals("Invalid GitHub repository URL format", (result as ConversionResult.Error).message)
    }
    
    // Edge case tests
    
    @Test
    fun `convertGitHubToZread should handle special characters in repository names`() {
        // Given
        val specialCharUrl = "https://github.com/user_name/repo-name.test"
        
        // When
        val result = linkConverter.convertGitHubToZread(specialCharUrl)
        
        // Then
        assertEquals("https://zread.ai/user_name/repo-name.test", result)
    }
    
    @Test
    fun `isValidGitHubUrl should handle URLs with query parameters correctly`() {
        // Given
        val urlWithQuery = "https://github.com/user/repo?tab=readme"
        
        // When
        val result = linkConverter.isValidGitHubUrl(urlWithQuery)
        
        // Then
        assertFalse("URLs with query parameters should be invalid", result)
    }
    
    @Test
    fun `convertGitHubToZread should preserve query parameters and fragments`() {
        // Given
        val urlWithExtras = "https://github.com/user/repo?tab=readme#installation"
        
        // When
        val result = linkConverter.convertGitHubToZread(urlWithExtras)
        
        // Then
        assertEquals("https://zread.ai/user/repo?tab=readme#installation", result)
    }
}