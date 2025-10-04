package com.example.githubtrending.presentation.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.githubtrending.data.model.Repository

/**
 * 性能优化的LazyColumn组件
 * 包含以下优化：
 * - 使用稳定的key避免不必要的重组
 * - 添加contentType优化内存使用
 * - 支持列表项动画效果
 * - 优化滚动性能
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OptimizedRepositoryList(
    repositories: List<Repository>,
    onItemClick: (Repository) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    enableAnimations: Boolean = true
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement
    ) {
        optimizedRepositoryItems(
            repositories = repositories,
            onItemClick = onItemClick,
            enableAnimations = enableAnimations
        )
    }
}

/**
 * 优化的LazyListScope扩展函数，用于添加仓库列表项
 */
@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.optimizedRepositoryItems(
    repositories: List<Repository>,
    onItemClick: (Repository) -> Unit,
    enableAnimations: Boolean = true
) {
    items(
        items = repositories,
        key = { repository -> repository.id }, // 使用稳定的key
        contentType = { "repository_item" } // 优化重组性能
    ) { repository ->
        val itemModifier = if (enableAnimations) {
            Modifier.animateItemPlacement(
                animationSpec = tween(durationMillis = 300) // 300ms动画时长
            )
        } else {
            Modifier
        }
        
        RepositoryCard(
            repository = repository,
            onItemClick = onItemClick,
            modifier = itemModifier
        )
    }
}

/**
 * 带下拉刷新的优化LazyColumn
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OptimizedPullToRefreshRepositoryList(
    repositories: List<Repository>,
    onItemClick: (Repository) -> Unit,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    enableAnimations: Boolean = true,
    content: LazyListScope.() -> Unit = {}
) {
    PullToRefreshLazyColumn(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding
    ) {
        // 自定义内容（如错误消息等）
        content()
        
        // 优化的仓库列表项
        optimizedRepositoryItems(
            repositories = repositories,
            onItemClick = onItemClick,
            enableAnimations = enableAnimations
        )
    }
}

/**
 * 列表性能监控组件
 * 用于测试和调试列表滚动性能
 */
@Composable
fun PerformanceMonitoredRepositoryList(
    repositories: List<Repository>,
    onItemClick: (Repository) -> Unit,
    modifier: Modifier = Modifier,
    onScrollPerformanceUpdate: ((Float) -> Unit)? = null
) {
    val listState = rememberLazyListState()
    
    // 监控滚动性能（可选）
    onScrollPerformanceUpdate?.let { callback ->
        // 这里可以添加滚动性能监控逻辑
        // 例如测量滚动帧率、延迟等
    }
    
    OptimizedRepositoryList(
        repositories = repositories,
        onItemClick = onItemClick,
        modifier = modifier,
        listState = listState
    )
}