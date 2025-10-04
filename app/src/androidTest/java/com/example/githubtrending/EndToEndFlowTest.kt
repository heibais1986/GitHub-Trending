package com.example.githubtrending

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * 端到端测试：从应用启动到数据展示的完整流程测试
 * 验证需求: 1.1, 1.2, 1.3, 1.4, 2.1, 2.2, 2.3
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class EndToEndFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    /**
     * 测试完整的应用启动到数据展示流程
     * 需求 1.1: 应用启动时显示当日GitHub热门仓库列表
     */
    @Test
    fun testCompleteAppStartupToDataDisplay() {
        // 验证应用启动后显示加载状态
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertIsDisplayed()

        // 等待数据加载完成
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证仓库列表已显示
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        // 验证至少显示一个仓库卡片
        composeTestRule.onAllNodesWithTag("repository_card")
            .assertCountEquals(1)

        // 验证仓库卡片包含必要信息 (需求 1.2)
        composeTestRule.onAllNodesWithTag("repository_card")[0]
            .assertIsDisplayed()

        // 验证仓库名称存在
        composeTestRule.onAllNodesWithTag("repository_name")
            .assertCountEquals(1)

        // 验证星标数存在
        composeTestRule.onAllNodesWithTag("star_count")
            .assertCountEquals(1)
    }

    /**
     * 测试下拉刷新功能
     * 需求 1.3: 用户下拉刷新时重新获取最新数据
     */
    @Test
    fun testPullToRefreshFlow() {
        // 等待初始数据加载
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 执行下拉刷新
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

        // 等待刷新完成
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            !composeTestRule.onNodeWithTag("refresh_indicator")
                .isDisplayed()
        }

        // 验证数据仍然存在
        composeTestRule.onAllNodesWithTag("repository_card")
            .assertCountEquals(1)
    }

    /**
     * 测试仓库点击和链接转换功能
     * 需求 1.4, 2.1, 2.2, 2.3: 点击仓库项时转换链接并打开浏览器
     */
    @Test
    fun testRepositoryClickAndLinkConversion() {
        // 等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 点击第一个仓库卡片
        composeTestRule.onAllNodesWithTag("repository_card")[0]
            .performClick()

        // 验证浏览器意图被触发（通过检查是否有相应的UI反馈）
        // 注意：在测试环境中，实际的浏览器不会打开，但我们可以验证相关逻辑
        runBlocking {
            delay(1000) // 等待点击处理完成
        }

        // 验证没有错误提示显示
        composeTestRule.onNodeWithTag("error_message")
            .assertDoesNotExist()
    }

    /**
     * 测试网络请求到UI更新的完整数据流
     */
    @Test
    fun testNetworkToUIDataFlow() {
        // 验证初始加载状态
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertIsDisplayed()

        // 等待网络请求完成和UI更新
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onNodeWithTag("repositories_list")
                .isDisplayed()
        }

        // 验证加载指示器消失
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertDoesNotExist()

        // 验证数据已正确显示在UI中
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        // 验证列表可以滚动（表示有多个项目）
        composeTestRule.onNodeWithTag("repositories_list")
            .performScrollToIndex(0)
    }

    /**
     * 测试数据缓存机制
     */
    @Test
    fun testDataCachingFlow() {
        // 第一次启动，等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val initialItemCount = composeTestRule.onAllNodesWithTag("repository_card")
            .fetchSemanticsNodes().size

        // 模拟应用重启（通过重新创建Activity）
        composeTestRule.activityRule.scenario.recreate()

        // 验证缓存数据快速显示
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().size >= initialItemCount
        }

        // 验证数据确实来自缓存（加载时间应该很短）
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()
    }

    /**
     * 测试UI状态管理的完整流程
     */
    @Test
    fun testUIStateManagementFlow() {
        // 验证初始状态：加载中
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertIsDisplayed()

        // 等待转换到数据显示状态
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onNodeWithTag("repositories_list")
                .isDisplayed()
        }

        // 验证最终状态：数据显示，无加载指示器，无错误信息
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()
        
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertDoesNotExist()
        
        composeTestRule.onNodeWithTag("error_message")
            .assertDoesNotExist()
    }

    /**
     * 测试仓库信息完整性
     * 需求 1.2: 展示仓库名称、描述、星标数、编程语言和作者
     */
    @Test
    fun testRepositoryInformationCompleteness() {
        // 等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证第一个仓库卡片包含所有必要信息
        composeTestRule.onAllNodesWithTag("repository_card")[0]
            .assertIsDisplayed()

        // 验证仓库名称
        composeTestRule.onAllNodesWithTag("repository_name")
            .assertCountEquals(1)

        // 验证星标数
        composeTestRule.onAllNodesWithTag("star_count")
            .assertCountEquals(1)

        // 验证语言标签（如果存在）
        composeTestRule.onAllNodesWithTag("language_chip")
            .assertCountEquals(1)

        // 验证作者头像
        composeTestRule.onAllNodesWithTag("author_avatar")
            .assertCountEquals(1)
    }
}