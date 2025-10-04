package com.example.githubtrending

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubtrending.data.local.TrendingDatabase
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.repository.TrendingRepository
import com.example.githubtrending.utils.LinkConverter
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * 数据流集成测试：测试网络请求、数据缓存和UI更新的完整流程
 * 验证需求: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DataFlowIntegrationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var repository: TrendingRepository

    @Inject
    lateinit var database: TrendingDatabase

    @Inject
    lateinit var linkConverter: LinkConverter

    @Before
    fun setup() {
        hiltRule.inject()
        
        // 清理数据库以确保测试的独立性
        runBlocking {
            database.repositoryDao().deleteAllRepositories()
        }
    }

    /**
     * 测试完整的数据获取和显示流程
     */
    @Test
    fun testCompleteDataFetchAndDisplayFlow() {
        // 启动应用并等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 验证数据已保存到本地数据库
        runBlocking {
            val cachedRepositories = database.repositoryDao().getAllRepositories()
            assert(cachedRepositories.isNotEmpty()) {
                "数据应该已缓存到本地数据库"
            }
        }

        // 验证UI显示了正确的数据
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        // 验证至少有一个仓库卡片
        composeTestRule.onAllNodesWithTag("repository_card")
            .assertCountEquals(1)
    }

    /**
     * 测试缓存优先的数据获取策略
     */
    @Test
    fun testCacheFirstDataStrategy() {
        // 第一次加载数据
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val initialCount = composeTestRule.onAllNodesWithTag("repository_card")
            .fetchSemanticsNodes().size

        // 重启应用以测试缓存
        composeTestRule.activityRule.scenario.recreate()

        // 验证缓存数据快速显示
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().size >= initialCount
        }

        // 验证数据来自缓存（应该很快显示）
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()
    }

    /**
     * 测试Repository层的数据流
     */
    @Test
    fun testRepositoryDataFlow() = runBlocking {
        // 直接测试Repository层
        val repositories = repository.getTrendingRepositories().first()
        
        assert(repositories.isNotEmpty()) {
            "Repository应该返回非空的仓库列表"
        }

        // 验证数据结构完整性
        repositories.forEach { repo ->
            assert(repo.id.isNotEmpty()) { "仓库ID不能为空" }
            assert(repo.name.isNotEmpty()) { "仓库名称不能为空" }
            assert(repo.fullName.isNotEmpty()) { "完整仓库名不能为空" }
            assert(repo.url.isNotEmpty()) { "仓库URL不能为空" }
            assert(repo.authorName.isNotEmpty()) { "作者名称不能为空" }
        }
    }

    /**
     * 测试链接转换功能的集成
     */
    @Test
    fun testLinkConversionIntegration() {
        // 等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 测试链接转换逻辑
        val testGitHubUrl = "https://github.com/user/repo"
        val convertedUrl = linkConverter.convertGitHubToZread(testGitHubUrl)
        
        assert(convertedUrl == "https://zread.ai/user/repo") {
            "链接转换应该正确：期望 https://zread.ai/user/repo，实际 $convertedUrl"
        }

        // 点击仓库卡片测试实际转换
        composeTestRule.onAllNodesWithTag("repository_card")[0]
            .performClick()

        // 验证没有错误发生
        composeTestRule.onNodeWithTag("error_message")
            .assertDoesNotExist()
    }

    /**
     * 测试UI状态与数据同步
     */
    @Test
    fun testUIDataSynchronization() {
        // 验证初始加载状态
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertIsDisplayed()

        // 等待数据加载完成
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onNodeWithTag("repositories_list")
                .isDisplayed()
        }

        // 验证UI状态正确更新
        composeTestRule.onNodeWithTag("loading_indicator")
            .assertDoesNotExist()

        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        // 验证数据与UI同步
        val uiItemCount = composeTestRule.onAllNodesWithTag("repository_card")
            .fetchSemanticsNodes().size

        runBlocking {
            val dbItemCount = database.repositoryDao().getAllRepositories().size
            assert(uiItemCount > 0 && dbItemCount > 0) {
                "UI和数据库都应该有数据：UI=$uiItemCount, DB=$dbItemCount"
            }
        }
    }

    /**
     * 测试刷新操作的完整流程
     */
    @Test
    fun testRefreshCompleteFlow() {
        // 等待初始数据
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val initialCount = composeTestRule.onAllNodesWithTag("repository_card")
            .fetchSemanticsNodes().size

        // 执行下拉刷新
        composeTestRule.onNodeWithTag("pull_to_refresh")
            .performTouchInput {
                swipeDown(
                    startY = centerY,
                    endY = centerY + 600f
                )
            }

        // 等待刷新完成
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            !composeTestRule.onNodeWithTag("refresh_indicator")
                .isDisplayed()
        }

        // 验证数据仍然存在且可能更新
        val finalCount = composeTestRule.onAllNodesWithTag("repository_card")
            .fetchSemanticsNodes().size

        assert(finalCount >= initialCount) {
            "刷新后应该至少保持原有数据量：初始=$initialCount, 最终=$finalCount"
        }
    }

    /**
     * 测试多次数据操作的稳定性
     */
    @Test
    fun testMultipleDataOperationsStability() {
        // 第一次加载
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 执行多次刷新操作
        repeat(3) {
            composeTestRule.onNodeWithTag("pull_to_refresh")
                .performTouchInput {
                    swipeDown(
                        startY = centerY,
                        endY = centerY + 400f
                    )
                }

            // 等待刷新完成
            composeTestRule.waitUntil(timeoutMillis = 10000) {
                !composeTestRule.onNodeWithTag("refresh_indicator")
                    .isDisplayed()
            }
        }

        // 验证应用仍然稳定运行
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        composeTestRule.onAllNodesWithTag("repository_card")
            .assertCountEquals(1)

        // 验证没有错误状态
        composeTestRule.onNodeWithTag("error_message")
            .assertDoesNotExist()
    }
}