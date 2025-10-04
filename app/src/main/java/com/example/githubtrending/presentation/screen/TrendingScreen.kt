package com.example.githubtrending.presentation.screen


import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.presentation.components.*
import com.example.githubtrending.presentation.viewmodel.TrendingViewModel
import com.example.githubtrending.ui.theme.GitHubTrendingTheme

/**
 * Main screen displaying GitHub trending repositories
 * 
 * Requirements satisfied:
 * - 1.1: Display GitHub trending repositories list
 * - 1.2: Show repository information (name, description, stars, language, author)
 * - 4.3: Support smooth scrolling and inertial scrolling
 * - 4.5: Adaptive layout for different screen sizes
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TrendingScreen(
    viewModel: TrendingViewModel = hiltViewModel(),
    onOpenUrl: ((String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Handle browser opening events through MainActivity
    LaunchedEffect(uiState.openBrowserEvent) {
        uiState.openBrowserEvent?.let { event ->
            onOpenUrl?.invoke(event.url)
            viewModel.onBrowserEventHandled()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "GitHub 热门",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        // Main content
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                // Show loading indicator for initial load
                viewModel.shouldShowLoading() -> {
                    LoadingIndicator(
                        message = "正在获取热门仓库..."
                    )
                }
                
                // Show error message
                viewModel.hasError() -> {
                    ErrorMessage(
                        error = uiState.error ?: "未知错误",
                        onRetry = viewModel::retry
                    )
                }
                
                // Show empty state
                viewModel.isEmptyState() -> {
                    EmptyState()
                }
                
                // Show repository list
                else -> {
                    PullToRefreshLazyColumn(
                        isRefreshing = viewModel.shouldShowRefreshing(),
                        onRefresh = viewModel::onRefresh,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        // Show error message at top if there's an error during refresh
                        uiState.error?.let { errorMessage ->
                            if (uiState.repositories.isNotEmpty()) {
                                item {
                                    ErrorMessage(
                                        error = errorMessage,
                                        onRetry = viewModel::retry
                                    )
                                }
                            }
                        }
                        
                        // Repository items with optimized performance
                        items(
                            items = uiState.repositories,
                            key = { repository -> repository.id },
                            contentType = { "repository_item" } // 优化重组性能
                        ) { repository ->
                            RepositoryCard(
                                repository = repository,
                                onItemClick = viewModel::onRepositoryClick,
                                modifier = Modifier.animateItemPlacement() // 添加列表项动画
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Empty state when no repositories are available
 */
@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "暂无热门仓库",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "请稍后再试",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun TrendingScreenPreview() {
    GitHubTrendingTheme {
        // Preview with mock data would require a preview-specific ViewModel
        // For now, showing the basic structure
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "GitHub 热门",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                )
                
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(3) { index ->
                        RepositoryCard(
                            repository = Repository(
                                id = "$index",
                                name = "sample-repo-$index",
                                fullName = "user/sample-repo-$index",
                                description = "This is a sample repository for preview purposes",
                                url = "https://github.com/user/sample-repo-$index",
                                stars = (index + 1) * 100,
                                language = if (index % 2 == 0) "Kotlin" else "Java",
                                authorName = "user",
                                authorAvatar = "https://github.com/user.png",
                                createdAt = "2023-01-01T00:00:00Z",
                                updatedAt = "2023-12-01T00:00:00Z"
                            ),
                            onItemClick = {}
                        )
                    }
                }
            }
        }
    }
}