package com.example.githubtrending.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*

@Composable
fun StarCount(
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Stars",
            modifier = Modifier.size(16.dp),
            tint = Color(0xFFFFD700) // Gold color for star
        )
        
        Text(
            text = formatStarCount(count),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatStarCount(count: Int): String {
    return when {
        count >= 1000000 -> {
            val millions = count / 1000000.0
            String.format(Locale.US, "%.1fM", millions)
        }
        count >= 1000 -> {
            val thousands = count / 1000.0
            String.format(Locale.US, "%.1fK", thousands)
        }
        else -> NumberFormat.getNumberInstance(Locale.US).format(count)
    }
}

@Preview(showBackground = true)
@Composable
fun StarCountPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StarCount(count = 42)
            StarCount(count = 1234)
            StarCount(count = 12345)
            StarCount(count = 123456)
            StarCount(count = 1234567)
        }
    }
}