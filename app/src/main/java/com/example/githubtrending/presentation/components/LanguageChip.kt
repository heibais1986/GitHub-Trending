package com.example.githubtrending.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.githubtrending.ui.theme.getLanguageColor
import com.example.githubtrending.ui.theme.GitHubTrendingTheme

@Composable
fun LanguageChip(
    language: String,
    modifier: Modifier = Modifier
) {
    val backgroundColor = getLanguageColor(language)
    val textColor = if (isLightColor(backgroundColor)) Color.Black else Color.White
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Text(
            text = language,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = textColor
        )
    }
}

private fun isLightColor(color: Color): Boolean {
    val red = color.red
    val green = color.green
    val blue = color.blue
    val brightness = (red * 299 + green * 587 + blue * 114) / 1000
    return brightness > 0.5
}

@Preview(showBackground = true)
@Composable
fun LanguageChipPreview() {
    GitHubTrendingTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageChip(language = "Kotlin")
            LanguageChip(language = "Java")
            LanguageChip(language = "JavaScript")
            LanguageChip(language = "Python")
            LanguageChip(language = "Swift")
        }
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LanguageChipDarkPreview() {
    GitHubTrendingTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageChip(language = "Kotlin")
            LanguageChip(language = "Java")
            LanguageChip(language = "JavaScript")
            LanguageChip(language = "Python")
            LanguageChip(language = "Swift")
        }
    }
}