package com.example.githubtrending.utils

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for converting GitHub URLs to zread.ai URLs
 * 
 * This class handles the conversion of GitHub repository URLs to zread.ai URLs
 * to provide enhanced reading experience for users.
 */
@Singleton
class LinkConverter @Inject constructor() {
    
    companion object {
        private const val GITHUB_BASE_URL = "https://github.com/"
        private const val ZREAD_BASE_URL = "https://zread.ai/"
        
        // Regex pattern for validating GitHub repository URLs
        private val GITHUB_REPO_PATTERN = Regex(
            "^https://github\\.com/[\\w.-]+/[\\w.-]+/?$"
        )
    }
    
    /**
     * Converts a GitHub URL to a zread.ai URL
     * 
     * @param githubUrl The original GitHub URL
     * @return The converted zread.ai URL, or the original URL if conversion fails
     */
    fun convertGitHubToZread(githubUrl: String): String {
        return try {
            when {
                githubUrl.isBlank() -> githubUrl
                githubUrl.startsWith(GITHUB_BASE_URL) -> {
                    githubUrl.replace(GITHUB_BASE_URL, ZREAD_BASE_URL)
                }
                else -> {
                    // If not a GitHub URL, return original URL
                    githubUrl
                }
            }
        } catch (exception: Exception) {
            // If conversion fails for any reason, return original URL
            githubUrl
        }
    }
    
    /**
     * Validates if a URL is a valid GitHub repository URL
     * 
     * @param url The URL to validate
     * @return true if the URL is a valid GitHub repository URL, false otherwise
     */
    fun isValidGitHubUrl(url: String): Boolean {
        return try {
            url.matches(GITHUB_REPO_PATTERN)
        } catch (exception: Exception) {
            false
        }
    }
    
    /**
     * Extracts the repository path from a GitHub URL
     * 
     * @param githubUrl The GitHub URL
     * @return The repository path (owner/repo) or null if extraction fails
     */
    fun extractRepositoryPath(githubUrl: String): String? {
        return try {
            if (githubUrl.startsWith(GITHUB_BASE_URL)) {
                val path = githubUrl.removePrefix(GITHUB_BASE_URL).removeSuffix("/")
                if (path.contains("/") && path.split("/").size >= 2) {
                    val parts = path.split("/")
                    "${parts[0]}/${parts[1]}"
                } else {
                    null
                }
            } else {
                null
            }
        } catch (exception: Exception) {
            null
        }
    }
    
    /**
     * Validates and converts a GitHub URL to zread.ai URL
     * 
     * @param githubUrl The GitHub URL to validate and convert
     * @return ConversionResult containing the result of the operation
     */
    fun validateAndConvert(githubUrl: String): ConversionResult {
        return try {
            when {
                githubUrl.isBlank() -> ConversionResult.Error("URL cannot be empty")
                !githubUrl.startsWith("https://") -> ConversionResult.Error("URL must use HTTPS")
                !githubUrl.startsWith(GITHUB_BASE_URL) -> ConversionResult.Error("URL must be a GitHub URL")
                !isValidGitHubUrl(githubUrl) -> ConversionResult.Error("Invalid GitHub repository URL format")
                else -> {
                    val convertedUrl = convertGitHubToZread(githubUrl)
                    ConversionResult.Success(convertedUrl)
                }
            }
        } catch (exception: Exception) {
            ConversionResult.Error("Conversion failed: ${exception.message}")
        }
    }
}

/**
 * Sealed class representing the result of URL conversion
 */
sealed class ConversionResult {
    data class Success(val convertedUrl: String) : ConversionResult()
    data class Error(val message: String) : ConversionResult()
}