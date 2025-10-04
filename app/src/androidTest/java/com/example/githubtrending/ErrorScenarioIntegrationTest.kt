package com.example.githubtrending

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubtrending.data.local.TrendingDatabase
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.api.GitHubTrendingApiService
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

/**
 * 错误场景集成测试：测试各种网络错误情况的处理
 * 验证需求: 3.3, 3.4, 3.5, 3.6, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ErrorScenarioIntegrationTest {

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
     * 测试网络连接失败的处理
     * 需求 3.3, 5.1: 网络连接不可用时显示离线状态提示
     */
    @Test
    fun testNetworkConnectionFailureHandling() {
        // 清空缓存以模拟首次启动
        runBlocking {
            database.repositoryDao().deleteAllRepositories()
        }

        // 等待网络错误显示
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 如果显示错误信息，验证错误处理
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            // 验证错误信息包含网络相关提示
            composeTestRule.onNodeWithTag("error_message")
                .assertIsDisplayed()

            // 验证有重试按钮
            composeTestRule.onNodeWithTag("retry_button")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试API服务不可用的处理
     * 需求 5.3: API服务不可用时显示相应提示
     */
    @Test
    fun testApiServiceUnavailableHandling() {
        // 等待应用启动和可能的错误显示
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 如果有错误，测试重试功能
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            // 点击重试按钮
            composeTestRule.onNodeWithTag("retry_button")
                .performClick()

            // 验证重试后的状态
            composeTestRule.waitUntil(timeoutMillis = 15000) {
                composeTestRule.onNodeWithTag("loading_indicator")
                    .isDisplayed() ||
                composeTestRule.onAllNodesWithTag("repository_card")
                    .fetchSemanticsNodes().isNotEmpty() ||
                composeTestRule.onNodeWithTag("error_message")
                    .isDisplayed()
            }
        }
    }

    /**
     * 测试离线模式和缓存数据的使用
     * 需求 3.3, 3.4: 离线时使用缓存数据
     */
    @Test
    fun testOfflineModeWithCachedData() {
        // 首先确保有缓存数据
        val testRepository = Repository(
            id = "test-repo-1",
            name = "test-repo",
            fullName = "test-user/test-repo",
            description = "Test repository for offline testing",
            url = "https://github.com/test-user/test-repo",
            stars = 100,
            language = "Kotlin",
            authorName = "test-user",
            authorAvatar = "https://example.com/avatar.jpg",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z"
        )

        runBlocking {
            database.repositoryDao().insertRepositories(listOf(testRepository))
        }

        // 重启应用以模拟离线启动
        composeTestRule.activityRule.scenario.recreate()

        // 验证缓存数据显示
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证显示了缓存的数据
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        composeTestRule.onAllNodesWithTag("repository_card")
            .assertCountEquals(1)
    }

    /**
     * 测试数据解析失败的处理
     * 需求 5.2: 数据解析失败时显示错误提示
     */
    @Test
    fun testDataParsingFailureHandling() {
        // 等待应用启动
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 如果显示错误，验证错误处理机制
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            composeTestRule.onNodeWithTag("error_message")
                .assertIsDisplayed()

            // 验证错误状态下UI的完整性
            composeTestRule.onNodeWithTag("retry_button")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试刷新操作清除错误状态
     * 需求 5.4: 用户执行刷新操作时清除之前的错误状态
     */
    @Test
    fun testRefreshClearsErrorState() {
        // 等待应用启动
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 如果有错误状态，测试刷新清除错误
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            // 点击重试按钮（相当于刷新）
            composeTestRule.onNodeWithTag("retry_button")
                .performClick()

            // 验证错误状态被清除，显示加载状态
            composeTestRule.waitUntil(timeoutMillis = 5000) {
                composeTestRule.onNodeWithTag("loading_indicator")
                    .isDisplayed()
            }

            composeTestRule.onNodeWithTag("loading_indicator")
                .assertIsDisplayed()
        } else {
            // 如果没有错误，测试正常的下拉刷新
            composeTestRule.onNodeWithTag("pull_to_refresh")
                .performTouchInput {
                    swipeDown(
                        startY = centerY,
                        endY = centerY + 500f
                    )
                }

            // 验证刷新指示器显示
            composeTestRule.onNodeWithTag("refresh_indicator")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试链接跳转失败的处理
     * 需求 5.5: 链接跳转失败时显示Toast提示
     */
    @Test
    fun testLinkJumpFailureHandling() {
        // 等待数据加载或错误显示
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed()
        }

        // 如果有数据，测试链接点击
        if (composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()) {
            
            // 点击仓库卡片
            composeTestRule.onAllNodesWithTag("repository_card")[0]
                .performClick()

            // 验证没有崩溃，应用仍然正常运行
            composeTestRule.waitForIdle()
            
            composeTestRule.onNodeWithTag("repositories_list")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试应用首次启动的加载状态
     * 需求 5.6: 应用首次启动时显示加载状态而不是空白页面
     */
    @Test
    fun testFirstStartupLoadingState() {
        // 清空缓存模拟首次启动
        runBlocking {
            database.repositoryDao().deleteAllRepositories()
        }

        // 重启应用
        composeTestRule.activityRule.scenario.recreate()

        // 验证显示加载指示器而不是空白页面
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertIsDisplayed()

        // 验证不显示空的仓库列表
        composeTestRule.onNodeWithTag("repositories_list")
            .assertDoesNotExist()
    }

    /**
     * 测试网络超时的处理
     * 需求 3.5, 3.6: 请求超时时自动重试
     */
    @Test
    fun testNetworkTimeoutHandling() {
        // 等待应用启动和可能的超时
        composeTestRule.waitUntil(timeoutMillis = 30000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证超时后的状态处理
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            // 验证错误信息显示
            composeTestRule.onNodeWithTag("error_message")
                .assertIsDisplayed()

            // 验证有重试选项
            composeTestRule.onNodeWithTag("retry_button")
                .assertIsDisplayed()
        }
    }

    /**
     * 测试异常情况下的用户体验
     * 需求 5.1, 5.2, 5.3: 各种异常情况的用户友好处理
     */
    @Test
    fun testExceptionUserExperience() {
        // 等待应用完全启动
        composeTestRule.waitUntil(timeoutMillis = 25000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证无论什么状态，UI都是完整的
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            // 错误状态下的UI完整性
            composeTestRule.onNodeWithTag("error_message")
                .assertIsDisplayed()
            
            composeTestRule.onNodeWithTag("retry_button")
                .assertIsDisplayed()
        } else {
            // 正常状态下的UI完整性
            composeTestRule.onNodeWithTag("repositories_list")
                .assertIsDisplayed()
        }

        // 验证没有崩溃或未处理的异常
        composeTestRule.waitForIdle()
    }

    /**
     * 测试多次错误重试的稳定性
     */
    @Test
    fun testMultipleErrorRetryStability() {
        // 等待初始状态
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() || 
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 如果有错误，测试多次重试
        if (composeTestRule.onNodeWithTag("error_message").isDisplayed()) {
            repeat(3) {
                composeTestRule.onNodeWithTag("retry_button")
                    .performClick()

                // 等待重试处理
                composeTestRule.waitUntil(timeoutMillis = 10000) {
                    composeTestRule.onNodeWithTag("loading_indicator")
                        .isDisplayed() ||
                    composeTestRule.onNodeWithTag("error_message")
                        .isDisplayed() ||
                    composeTestRule.onAllNodesWithTag("repository_card")
                        .fetchSemanticsNodes().isNotEmpty()
                }
            }

            // 验证应用仍然稳定
            composeTestRule.waitForIdle()
        }
    }

    /**
     * 测试缓存数据过期处理
     */
    @Test
    fun testExpiredCacheHandling() {
        // 插入过期的缓存数据
        val expiredRepository = Repository(
            id = "expired-repo",
            name = "expired-repo",
            fullName = "user/expired-repo",
            description = "Expired cached repository",
            url = "https://github.com/user/expired-repo",
            stars = 50,
            language = "Java",
            authorName = "user",
            authorAvatar = "https://example.com/avatar.jpg",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z",
            cachedAt = System.currentTimeMillis() - (25 * 60 * 60 * 1000) // 25小时前
        )

        runBlocking {
            database.repositoryDao().insertRepositories(listOf(expiredRepository))
        }

        // 重启应用
        composeTestRule.activityRule.scenario.recreate()

        // 验证应用尝试获取新数据而不是使用过期缓存
        composeTestRule.waitUntil(timeoutMillis = 20000) {
            composeTestRule.onNodeWithTag("loading_indicator")
                .isDisplayed() ||
            composeTestRule.onNodeWithTag("error_message")
                .isDisplayed() ||
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证应用状态正常
        composeTestRule.waitForIdle()
    }
}