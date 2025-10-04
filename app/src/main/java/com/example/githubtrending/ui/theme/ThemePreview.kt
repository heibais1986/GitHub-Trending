package com.example.githubtrending.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.presentation.components.LanguageChip
import com.example.githubtrending.presentation.components.RepositoryCard
import com.example.githubtrending.presentation.components.StarCount

/**
 * Preview composables to demonstrate the Material Design theme
 * with light and dark mode support
 */

@Preview(name = "Light Theme", showBackground = true)
@Composable
fun ThemeLightPreview() {
    GitHubTrendingTheme(darkTheme = false) {
        ThemeShowcase()
    }
}

@Preview(
    name = "Dark Theme", 
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun ThemeDarkPreview() {
    GitHubTrendingTheme(darkTheme = true) {
        ThemeShowcase()
    }
}

@Composable
private fun ThemeShowcase() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ThemeColorsSection()
            }
            
            item {
                ThemeTypographySection()
            }
            
            item {
                ThemeComponentsSection()
            }
            
            item {
                LanguageChipsSection()
            }
            
            item {
                RepositoryCardSection()
            }
        }
    }
}

@Composable
private fun ThemeColorsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Theme Colors",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorSwatch("Primary", MaterialTheme.colorScheme.primary)
                ColorSwatch("Secondary", MaterialTheme.colorScheme.secondary)
                ColorSwatch("Tertiary", MaterialTheme.colorScheme.tertiary)
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorSwatch("Surface", MaterialTheme.colorScheme.surface)
                ColorSwatch("Background", MaterialTheme.colorScheme.background)
                ColorSwatch("Error", MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ColorSwatch(name: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color, MaterialTheme.shapes.small)
        )
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ThemeTypographySection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Typography",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "Display Large",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "Headline Medium",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "Title Large",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "Body Large - This is the main body text style used throughout the application.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "Label Medium",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "Code Typography - fun main() { println(\"Hello World\") }",
                style = CodeTypography,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ThemeComponentsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Material Components",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { }) {
                    Text("Primary Button")
                }
                
                OutlinedButton(onClick = { }) {
                    Text("Outlined Button")
                }
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(onClick = { }) {
                    Text("Tonal Button")
                }
                
                TextButton(onClick = { }) {
                    Text("Text Button")
                }
            }
        }
    }
}

@Composable
private fun LanguageChipsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Language Colors",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LanguageChip("Kotlin")
                LanguageChip("Java")
                LanguageChip("JavaScript")
                LanguageChip("Python")
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LanguageChip("Swift")
                LanguageChip("Go")
                LanguageChip("Rust")
                LanguageChip("TypeScript")
            }
        }
    }
}

@Composable
private fun RepositoryCardSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Repository Card Example",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            RepositoryCard(
                repository = Repository(
                    id = "preview",
                    name = "awesome-android-app",
                    fullName = "developer/awesome-android-app",
                    description = "An amazing Android application built with Jetpack Compose and Material Design 3. Features include dark mode support, beautiful animations, and modern UI components.",
                    url = "https://github.com/developer/awesome-android-app",
                    stars = 1234,
                    language = "Kotlin",
                    authorName = "developer",
                    authorAvatar = "https://github.com/developer.png",
                    createdAt = "2023-01-01T00:00:00Z",
                    updatedAt = "2023-12-01T00:00:00Z"
                ),
                onItemClick = { }
            )
        }
    }
}