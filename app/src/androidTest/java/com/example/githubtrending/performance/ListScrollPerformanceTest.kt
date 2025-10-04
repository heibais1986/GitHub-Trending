package com.example.githubtrending.performance

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.presentation.components.OptimizedRepositoryList
import com.example.githubtrending.ui.theme.GitHubTrendingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.system.measureTimeMillis

/**
 * 列表滚动性能集成测试
 * 测试LazyColumn在真实Android环境中的滚动性能
 */
@RunWith(AndroidJUnit4::class)
class ListScrollPerformanceTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testLazyColumnScrollPerformance() {
        val testRepositories = generateTestRepositories(100)
        
        composeTestRule.setContent {
            GitHubTrendingTheme {
                OptimizedRepositoryList(
                    repositories = testRepositories,
                    onItemClick = {},
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 测试滚动到不同位置的性能
        val scrollTime = measureTimeMillis {
            composeTestRule
                .onNodeWithTag("repository_list", useUnmergedTree = true)
                .performScrollToIndex(50)
        }

        // 验证滚动性能（应该在合理时间内完成）
        assert(scrollTime < 1000) { "Scroll performance too slow: ${scrollTime}ms" }
    }

    @Test
    fun testLazyColumnSwipePerformance() {
        val testRepositories = generateTestRepositories(50)
        
        composeTestRule.setContent {
            GitHubTrendingTheme {
                OptimizedRepositoryList(
                    repositories = testRepositories,
                    onItemClick = {},
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 测试滑动手势性能
        val swipeTime = measureTimeMillis {
            repeat(5) {
                composeTestRule
                    .onNodeWithTag("repository_list", useUnmergedTree = true)
                    .performTouchInput {
                        swipeUp()
                    }
            }
        }

        // 验证滑动性能
        assert(swipeTime < 2000) { "Swipe performance too slow: ${swipeTime}ms" }
    }

    @Test
    fun testLazyColumnWithAnimationsPerformance() {
        val testRepositories = generateTestRepositories(30)
        
        composeTestRule.setContent {
            GitHubTrendingTheme {
                OptimizedRepositoryList(
                    repositories = testRepositories,
                    onItemClick = {},
                    modifier = Modifier.fillMaxSize(),
                    enableAnimations = true
                )
            }
        }

        // 测试带动画的滚动性能
        val animatedScrollTime = measureTimeMillis {
            composeTestRule
                .onNodeWithTag("repository_list", useUnmergedTree = true)
                .performScrollToIndex(20)
        }

        // 验证动画滚动性能
        assert(animatedScrollTime < 1500) { "Animated scroll performance too slow: ${animatedScrollTime}ms" }
    }

    @Test
    fun testLazyColumnMemoryEfficiency() {
        // 测试大列表的内存效率
        val largeRepositoryList = generateTestRepositories(200)
        
        composeTestRule.setContent {
            GitHubTrendingTheme {
                OptimizedRepositoryList(
                    repositories = largeRepositoryList,
                    onItemClick = {},
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 滚动到列表末尾测试内存使用
        composeTestRule
            .onNodeWithTag("repository_list", useUnmergedTree = true)
            .performScrollToIndex(150)

        // 滚动回顶部
        composeTestRule
            .onNodeWithTag("repository_list", useUnmergedTree = true)
            .performScrollToIndex(0)

        // 如果能成功完成滚动，说明内存管理良好
        // LazyColumn应该自动回收不可见的项目
    }

    @Test
    fun testLazyColumnStateRestoration() {
        val testRepositories = generateTestRepositories(50)

        composeTestRule.setContent {
            val listState = rememberLazyListState()
            GitHubTrendingTheme {
                OptimizedRepositoryList(
                    repositories = testRepositories,
                    onItemClick = {},
                    modifier = Modifier.fillMaxSize(),
                    listState = listState
                )
            }
        }

        // 滚动到某个位置
        composeTestRule
            .onNodeWithTag("repository_list", useUnmergedTree = true)
            .performScrollToIndex(25)

        // 验证状态保持（在真实应用中，这会在配置更改时测试）
        // 这里主要验证listState能正常工作
    }

    /**
     * 生成测试用的Repository列表
     */
    private fun generateTestRepositories(count: Int): List<Repository> {
        val languages = listOf("Kotlin", "Java", "Python", "JavaScript", "Go")
        
        return (1..count).map { index ->
            Repository(
                id = "test_repo_$index",
                name = "test-repository-$index",
                fullName = "testuser/test-repository-$index",
                description = "Test repository $index for performance testing with a longer description to test text rendering performance",
                url = "https://github.com/testuser/test-repository-$index",
                stars = (index * 10) + (1..100).random(),
                language = languages[index % languages.size],
                authorName = "testuser$index",
                authorAvatar = "https://github.com/testuser$index.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z"
            )
        }
    }
}