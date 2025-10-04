package com.example.githubtrending

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import com.example.githubtrending.presentation.screen.TrendingScreen
import com.example.githubtrending.ui.theme.GitHubTrendingTheme
import com.example.githubtrending.utils.LinkConverter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Main Activity for GitHub Trending App
 * 
 * Requirements satisfied:
 * - 4.6: Material Design theme and system UI configuration
 * - 1.4: Handle repository click and browser opening
 * - 2.3: Integrate LinkConverter for URL conversion
 * - 5.5: Handle browser opening errors gracefully
 * - Support for light and dark themes
 * - Edge-to-edge display with proper system UI handling
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var linkConverter: LinkConverter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        // Configure system UI for immersive experience
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            GitHubTrendingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TrendingScreen(
                        onOpenUrl = ::handleOpenUrl
                    )
                }
            }
        }
    }
    
    /**
     * Handle opening URL in browser with LinkConverter integration
     * 
     * Requirements:
     * - 1.4: Open browser when repository is clicked
     * - 2.3: Convert GitHub URLs to zread.ai URLs
     * - 5.5: Handle browser opening errors gracefully
     */
    private fun handleOpenUrl(url: String) {
        try {
            // Convert GitHub URL to zread.ai URL using LinkConverter
            val convertedUrl = linkConverter.convertGitHubToZread(url)
            
            // Create intent to open URL in browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(convertedUrl)).apply {
                // Add flags to ensure proper browser behavior
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
            
            // Check if there's an app that can handle this intent
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                // Fallback: try with original URL if no browser available
                handleBrowserFallback(url)
            }
            
        } catch (exception: Exception) {
            // Handle any errors during URL conversion or intent creation
            handleBrowserError(url, exception)
        }
    }
    
    /**
     * Fallback method when primary browser opening fails
     */
    private fun handleBrowserFallback(originalUrl: String) {
        try {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(originalUrl))
            startActivity(fallbackIntent)
        } catch (exception: Exception) {
            // Show user-friendly error message
            showBrowserError("无法打开链接")
        }
    }
    
    /**
     * Handle browser opening errors
     * Requirement 5.5: Handle link opening errors gracefully
     */
    private fun handleBrowserError(url: String, exception: Exception) {
        // Log error for debugging (in production, use proper logging)
        android.util.Log.e("MainActivity", "Failed to open URL: $url", exception)
        
        // Try fallback with original URL
        try {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(fallbackIntent)
        } catch (fallbackException: Exception) {
            // Show user-friendly error message
            showBrowserError("无法打开链接，请检查是否安装了浏览器应用")
        }
    }
    
    /**
     * Show error message to user when browser opening fails
     */
    private fun showBrowserError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    GitHubTrendingTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TrendingScreen()
        }
    }
}