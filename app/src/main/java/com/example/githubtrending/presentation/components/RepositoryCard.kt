package com.example.githubtrending.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.githubtrending.data.model.Author
import com.example.githubtrending.data.model.Repository

@Composable
fun RepositoryCard(
    repository: Repository,
    onItemClick: (Repository) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onItemClick(repository) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Repository name and author row with avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Repository name
                    Text(
                        text = repository.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Author name
                    Text(
                        text = "by ${repository.authorName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Author avatar
                AvatarImage(
                    avatarUrl = repository.authorAvatar,
                    contentDescription = "Avatar of ${repository.authorName}",
                    size = 48.dp,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            
            // Description
            repository.description?.let { description ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Language and stars row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language chip
                    repository.language?.let { language ->
                        LanguageChip(language = language)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    // Star count
                    StarCount(count = repository.stars)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RepositoryCardPreview() {
    MaterialTheme {
        RepositoryCard(
            repository = Repository(
                id = "1",
                name = "awesome-project",
                fullName = "user/awesome-project",
                description = "This is an awesome project that does amazing things for developers around the world",
                url = "https://github.com/user/awesome-project",
                stars = 1234,
                language = "Kotlin",
                authorName = "user",
                authorAvatar = "https://github.com/user.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z"
            ),
            onItemClick = {}
        )
    }
}