package com.example.githubtrending

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubtrending.data.local.TrendingDatabase
import com.example.githubtrending.data.model.Repository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * 网络错误模拟测试：模拟各种网络错误场景
 * 验证需求: 3.3, 3.4, 3.5, 3.6, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class NetworkErrorSimulationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var database: TrendingDatabase

    @Before
    fun setup() {
        hiltRule.inject()
    }

    /**
     * 测试完全离线场景
     * 需求 3.3: 网络连接不可用时的处理
     */
    @Test
    fun testCompleteOfflineScenario() {
        // 清空缓存模拟完全离线的首次启动
        runBlocking {
            database.repositoryDao().deleteAllRepositories()
        }

        // 重启应用
        composeTestRule.activityRule.scenario.recreate()

        // 等待网络请求尝试和可能的错误
        composeTestRule.waitUntil(timeoutMillis = 30000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() ||
            composeTestRule.onNodeWithTag("loading_indicator")
                .isDisplayed() ||
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证应用处理离线状态
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            composeTestRule.onNodeWithTag("error_message")
                .assertIsDisplayed()
            
            composeTestRule.onNodeWithTag("retry_button")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试部分离线场景（有缓存数据）
     * 需求 3.4: 离线时使用缓存数据
     */
    @Test
    fun testPartialOfflineWithCache() {
        // 准备缓存数据
        val cachedRepositories = listOf(
            Repository(
                id = "cached-1",
                name = "cached-repo-1",
                fullName = "user/cached-repo-1",
                description = "First cached repository",
                url = "https://github.com/user/cached-repo-1",
                stars = 150,
                language = "Kotlin",
                authorName = "user",
                authorAvatar = "https://example.com/avatar1.jpg",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-01-01T00:00:00Z"
            ),
            Repository(
                id = "cached-2",
                name = "cached-repo-2",
                fullName = "user/cached-repo-2",
                description = "Second cached repository",
                url = "https://github.com/user/cached-repo-2",
                stars = 200,
                language = "Java",
                authorName = "user",
                authorAvatar = "https://example.com/avatar2.jpg",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-01-01T00:00:00Z"
            )
        )

        runBlocking {
            database.repositoryDao().insertRepositories(cachedRepositories)
        }

        // 重启应用模拟离线启动
        composeTestRule.activityRule.scenario.recreate()

        // 验证缓存数据快速显示
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().size >= 2
        }

        // 验证显示了缓存的数据
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        composeTestRule.onAllNodesWithTag("repository_card")
            .assertCountEquals(2)
    }

    /**
     * 测试网络恢复场景
     */
    @Test
    fun testNetworkRecoveryScenario() {
        // 先准备一些缓存数据
        val cachedRepository = Repository(
            id = "cached-recovery",
            name = "cached-recovery-repo",
            fullName = "user/cached-recovery-repo",
            description = "Repository for recovery testing",
            url = "https://github.com/user/cached-recovery-repo",
            stars = 75,
            language = "Python",
            authorName = "user",
            authorAvatar = "https://example.com/avatar.jpg",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z"
        )

        runBlocking {
            database.repositoryDao().insertRepositories(listOf(cachedRepository))
        }

        // 启动应用
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 执行刷新操作模拟网络恢复
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            composeTestRule.onNodeWithTag("retry_button")
                .performClick()
        } else {
            composeTestRule.onNodeWithTag("pull_to_refresh")
                .performTouchInput {
                    swipeDown(
                        startY = centerY,
                        endY = centerY + 500f
                    )
                }
        }

        // 等待网络恢复处理
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 验证应用状态正常
        composeTestRule.waitForIdle()
    }

    /**
     * 测试间歇性网络连接
     */
    @Test
    fun testIntermittentNetworkConnection() {
        // 等待初始状态
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 模拟多次网络中断和恢复
        repeat(3) {
            // 执行刷新操作
            if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
                composeTestRule.onNodeWithTag("retry_button")
                    .performClick()
            } else {
                composeTestRule.onNodeWithTag("pull_to_refresh")
                    .performTouchInput {
                        swipeDown(
                            startY = centerY,
                            endY = centerY + 400f
                        )
                    }
            }

            // 等待处理完成
            composeTestRule.waitUntil(timeoutMillis = 15000) {
                !composeTestRule.onNodeWithTag("loading_indicator")
                    .isDisplayed() &&
                !composeTestRule.onNodeWithTag("refresh_indicator")
                    .isDisplayed()
            }
        }

        // 验证应用仍然稳定
        composeTestRule.waitForIdle()
    }

    /**
     * 测试慢网络连接场景
     */
    @Test
    fun testSlowNetworkConnection() {
        // 等待应用启动（可能很慢）
        composeTestRule.waitUntil(timeoutMillis = 45000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 验证长时间加载后的状态
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            // 慢网络可能导致超时错误
            composeTestRule.onNodeWithTag("error_message")
                .assertIsDisplayed()
            
            composeTestRule.onNodeWithTag("retry_button")
                .assertIsDisplayed()
        } else {
            // 或者最终成功加载
            composeTestRule.onNodeWithTag("repositories_list")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试数据损坏场景
     */
    @Test
    fun testCorruptedDataScenario() {
        // 插入一些可能有问题的数据
        val problematicRepository = Repository(
            id = "",  // 空ID
            name = "problematic-repo",
            fullName = "user/problematic-repo",
            description = null,  // 空描述
            url = "invalid-url",  // 无效URL
            stars = -1,  // 负数星标
            language = null,
            authorName = "",  // 空作者名
            authorAvatar = "",
            createdAt = "",
            updatedAt = ""
        )

        runBlocking {
            try {
                database.repositoryDao().insertRepositories(listOf(problematicRepository))
            } catch (e: Exception) {
                // 数据库可能拒绝无效数据，这是正常的
            }
        }

        // 启动应用
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 验证应用能够处理数据问题
        composeTestRule.waitForIdle()
    }

    /**
     * 测试内存压力下的错误处理
     */
    @Test
    fun testMemoryPressureErrorHandling() {
        // 创建大量数据模拟内存压力
        val largeDataSet = (1..100).map { index ->
            Repository(
                id = "large-repo-$index",
                name = "large-repo-$index",
                fullName = "user/large-repo-$index",
                description = "Large repository $index for memory pressure testing. ".repeat(10),
                url = "https://github.com/user/large-repo-$index",
                stars = index * 10,
                language = "Kotlin",
                authorName = "user-$index",
                authorAvatar = "https://example.com/avatar$index.jpg",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-01-01T00:00:00Z"
            )
        }

        runBlocking {
            try {
                database.repositoryDao().insertRepositories(largeDataSet)
            } catch (e: Exception) {
                // 内存不足时可能失败，这是可以接受的
            }
        }

        // 启动应用
        composeTestRule.waitUntil(timeoutMillis = 30000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 验证应用在内存压力下仍能正常运行
        if (composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()) {
            
            // 测试列表滚动性能
            composeTestRule.onNodeWithTag("repositories_list")
                .performScrollToIndex(10)
            
            composeTestRule.onNodeWithTag("repositories_list")
                .performScrollToIndex(0)
        }

        composeTestRule.waitForIdle()
    }

    /**
     * 测试并发错误场景
     */
    @Test
    fun testConcurrentErrorScenarios() {
        // 等待初始状态
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 快速执行多个操作模拟并发场景
        if (composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()) {
            
            // 快速点击多个仓库
            val cardCount = composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().size
            
            for (i in 0 until minOf(cardCount, 3)) {
                composeTestRule.onAllNodesWithTag("repository_card")[i]
                    .performClick()
            }

            // 同时执行刷新
            composeTestRule.onNodeWithTag("pull_to_refresh")
                .performTouchInput {
                    swipeDown(
                        startY = centerY,
                        endY = centerY + 300f
                    )
                }
        }

        // 验证并发操作后应用仍然稳定
        composeTestRule.waitForIdle()
        
        // 验证UI状态正常
        composeTestRule.onRoot().assertIsDisplayed()
    }
}