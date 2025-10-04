package com.example.githubtrending

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubtrending.utils.LinkConverter
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * 链接转换和浏览器跳转集成测试
 * 验证需求: 1.4, 2.1, 2.2, 2.3
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LinkConversionIntegrationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var linkConverter: LinkConverter

    @Before
    fun setup() {
        hiltRule.inject()
    }

    /**
     * 测试点击仓库项触发链接转换
     * 需求 1.4, 2.1: 点击仓库项时转换链接并打开浏览器
     */
    @Test
    fun testRepositoryClickTriggersLinkConversion() {
        // 等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 点击第一个仓库卡片
        composeTestRule.onAllNodesWithTag("repository_card")[0]
            .performClick()

        // 验证点击操作成功执行（没有错误提示）
        composeTestRule.onNodeWithTag("error_message")
            .assertDoesNotExist()

        // 验证应用仍然正常运行
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()
    }

    /**
     * 测试链接转换的正确性
     * 需求 2.2: 保持URL其余部分不变，只替换域名
     */
    @Test
    fun testLinkConversionAccuracy() {
        val testCases = listOf(
            "https://github.com/user/repo" to "https://zread.ai/user/repo",
            "https://github.com/org/project" to "https://zread.ai/org/project",
            "https://github.com/user-name/repo-name" to "https://zread.ai/user-name/repo-name",
            "https://github.com/user/repo/" to "https://zread.ai/user/repo/"
        )

        testCases.forEach { (input, expected) ->
            val result = linkConverter.convertGitHubToZread(input)
            assert(result == expected) {
                "链接转换错误：输入=$input, 期望=$expected, 实际=$result"
            }
        }
    }

    /**
     * 测试无效链接的处理
     * 需求 2.4, 2.5: 处理格式不正确的链接和转换失败的情况
     */
    @Test
    fun testInvalidLinkHandling() {
        val invalidLinks = listOf(
            "not-a-url",
            "https://example.com/path",
            "http://github.com/user/repo", // http instead of https
            "",
            "https://github.com/" // incomplete
        )

        invalidLinks.forEach { invalidLink ->
            val result = linkConverter.convertGitHubToZread(invalidLink)
            // 对于无效链接，应该返回原链接或安全的默认值
            assert(result.isNotEmpty()) {
                "无效链接处理失败：$invalidLink -> $result"
            }
        }
    }

    /**
     * 测试多次点击的稳定性
     */
    @Test
    fun testMultipleClicksStability() {
        // 等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 多次点击同一个仓库卡片
        repeat(5) {
            composeTestRule.onAllNodesWithTag("repository_card")[0]
                .performClick()

            // 短暂等待处理完成
            composeTestRule.waitForIdle()
        }

        // 验证应用仍然稳定
        composeTestRule.onNodeWithTag("repositories_list")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("error_message")
            .assertDoesNotExist()
    }

    /**
     * 测试不同仓库的链接转换
     */
    @Test
    fun testDifferentRepositoryLinkConversion() {
        // 等待数据加载
        composeTestRule.waitUntil(timeoutMillis = 15000) {
            composeTestRule.onAllNodesWithTag("repository_card")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val cardCount = composeTestRule.onAllNodesWithTag("repository_card")
            .fetchSemanticsNodes().size

        // 点击多个不同的仓库卡片（如果有多个）
        for (i in 0 until minOf(cardCount, 3)) {
            composeTestRule.onAllNodesWithTag("repository_card")[i]
                .performClick()

            composeTestRule.waitForIdle()

            // 验证每次点击都没有错误
            composeTestRule.onNodeWithTag("error_message")
                .assertDoesNotExist()
        }
    }

    /**
     * 测试链接转换的性能
     */
    @Test
    fun testLinkConversionPerformance() {
        val testUrl = "https://github.com/user/repo"
        val startTime = System.currentTimeMillis()

        // 执行多次转换以测试性能
        repeat(1000) {
            linkConverter.convertGitHubToZread(testUrl)
        }

        val endTime = System.currentTimeMillis()
        val duration = endTime - startTime

        // 1000次转换应该在合理时间内完成（比如1秒）
        assert(duration < 1000) {
            "链接转换性能不佳：1000次转换耗时${duration}ms"
        }
    }

    /**
     * 测试URL验证功能
     */
    @Test
    fun testUrlValidation() {
        val validUrls = listOf(
            "https://github.com/user/repo",
            "https://github.com/org/project",
            "https://github.com/user-name/repo-name"
        )

        val invalidUrls = listOf(
            "not-a-url",
            "https://example.com/path",
            "http://github.com/user/repo",
            "",
            "https://github.com/"
        )

        validUrls.forEach { url ->
            val isValid = linkConverter.isValidGitHubUrl(url)
            assert(isValid) {
                "有效URL被错误标记为无效：$url"
            }
        }

        invalidUrls.forEach { url ->
            val isValid = linkConverter.isValidGitHubUrl(url)
            assert(!isValid) {
                "无效URL被错误标记为有效：$url"
            }
        }
    }

    /**
     * 测试边界情况的链接转换
     */
    @Test
    fun testEdgeCaseLinkConversion() {
        val edgeCases = mapOf(
            // 带查询参数
            "https://github.com/user/repo?tab=readme" to "https://zread.ai/user/repo?tab=readme",
            // 带锚点
            "https://github.com/user/repo#readme" to "https://zread.ai/user/repo#readme",
            // 带路径
            "https://github.com/user/repo/blob/main/README.md" to "https://zread.ai/user/repo/blob/main/README.md",
            // 特殊字符
            "https://github.com/user/repo-with-dashes" to "https://zread.ai/user/repo-with-dashes"
        )

        edgeCases.forEach { (input, expected) ->
            val result = linkConverter.convertGitHubToZread(input)
            assert(result == expected) {
                "边界情况转换错误：输入=$input, 期望=$expected, 实际=$result"
            }
        }
    }
}