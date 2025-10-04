package com.example.githubtrending.performance

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.githubtrending.presentation.components.AvatarImage
import com.example.githubtrending.ui.theme.GitHubTrendingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 图片加载集成测试
 * 测试AvatarImage组件在真实Android环境中的表现
 */
@RunWith(AndroidJUnit4::class)
class ImageLoadingIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testAvatarImageRendering() {
        val testAvatarUrl = "https://github.com/octocat.png"
        val contentDescription = "Test avatar"

        composeTestRule.setContent {
            GitHubTrendingTheme {
                AvatarImage(
                    avatarUrl = testAvatarUrl,
                    contentDescription = contentDescription
                )
            }
        }

        // 验证头像组件能够正确渲染
        composeTestRule
            .onNodeWithContentDescription(contentDescription)
            .assertExists()
    }

    @Test
    fun testAvatarImageWithNullUrl() {
        val contentDescription = "Default avatar"

        composeTestRule.setContent {
            GitHubTrendingTheme {
                AvatarImage(
                    avatarUrl = null,
                    contentDescription = contentDescription
                )
            }
        }

        // 验证空URL时显示默认头像
        composeTestRule
            .onNodeWithContentDescription(contentDescription)
            .assertExists()
    }

    @Test
    fun testAvatarImageWithEmptyUrl() {
        val contentDescription = "Empty avatar"

        composeTestRule.setContent {
            GitHubTrendingTheme {
                AvatarImage(
                    avatarUrl = "",
                    contentDescription = contentDescription
                )
            }
        }

        // 验证空字符串URL时显示默认头像
        composeTestRule
            .onNodeWithContentDescription(contentDescription)
            .assertExists()
    }

    @Test
    fun testMultipleAvatarImagesRendering() {
        val avatars = listOf(
            "https://github.com/user1.png" to "Avatar 1",
            "https://github.com/user2.png" to "Avatar 2",
            "https://github.com/user3.png" to "Avatar 3"
        )

        composeTestRule.setContent {
            GitHubTrendingTheme {
                avatars.forEach { (url, description) ->
                    AvatarImage(
                        avatarUrl = url,
                        contentDescription = description
                    )
                }
            }
        }

        // 验证多个头像都能正确渲染
        avatars.forEach { (_, description) ->
            composeTestRule
                .onNodeWithContentDescription(description)
                .assertExists()
        }
    }
}