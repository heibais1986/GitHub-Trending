package com.example.githubtrending

import com.example.githubtrending.data.network.NetworkErrorHandler
import com.example.githubtrending.utils.LinkConverter
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Assert.*

/**
 * 错误处理单元测试：测试各种错误场景的处理逻辑
 * 验证需求: 3.3, 3.4, 3.5, 3.6, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
 */
class ErrorHandlingUnitTest {

    private lateinit var networkErrorHandler: NetworkErrorHandler
    private lateinit var linkConverter: LinkConverter

    @Before
    fun setup() {
        networkErrorHandler = NetworkErrorHandler()
        linkConverter = LinkConverter()
    }

    /**
     * 测试网络连接失败的处理
     * 需求 3.3, 5.1: 网络连接失败时的错误处理
     */
    @Test
    fun `test network connection failure handling`() {
        // When & Then
        val errorMessage = networkErrorHandler.handleError(UnknownHostException("Network error"))
        assertTrue("Error message should contain network connection info",
            errorMessage.contains("网络连接失败") || errorMessage.contains("网络"))
    }

    /**
     * 测试API服务不可用的处理
     * 需求 5.3: API服务不可用时的处理
     */
    @Test
    fun `test API service unavailable handling`() {
        // When & Then
        val httpException = HttpException(Response.error<Any>(500, okhttp3.ResponseBody.create(null, "")))
        val errorMessage = networkErrorHandler.handleError(httpException)
        assertTrue("Error message should contain server error info",
            errorMessage.contains("服务器") || errorMessage.contains("内部错误"))
    }

    /**
     * 测试请求超时的处理
     * 需求 3.5, 3.6: 请求超时时的处理
     */
    @Test
    fun `test request timeout handling`() {
        // When & Then
        val errorMessage = networkErrorHandler.handleError(SocketTimeoutException("Timeout"))
        assertTrue("Error message should contain timeout info",
            errorMessage.contains("请求超时") || errorMessage.contains("超时"))
    }

    /**
     * 测试链接转换功能
     * 需求 2.4, 2.5: 链接转换功能
     */
    @Test
    fun `test link conversion functionality`() {
        // Given
        val testGitHubUrl = "https://github.com/user/repo"

        // When
        val result = linkConverter.convertGitHubToZread(testGitHubUrl)

        // Then
        assertEquals("https://zread.ai/user/repo", result)
    }

    /**
     * 测试链接转换功能 - 带子路径的GitHub URL
     */
    @Test
    fun `test link conversion with subpath`() {
        // Given
        val testGitHubUrl = "https://github.com/user/repo/tree/main/docs"

        // When
        val result = linkConverter.convertGitHubToZread(testGitHubUrl)

        // Then
        assertEquals("https://zread.ai/user/repo/tree/main/docs", result)
    }

    /**
     * 测试链接转换错误的处理
     * 需求 2.4, 2.5: 链接转换失败时的处理
     */
    @Test
    fun `test link conversion error handling`() {
        // Given
        val invalidUrls = listOf(
            "",
            "not-a-url",
            "https://example.com",
            "http://github.com/user/repo"
        )

        // When & Then
        invalidUrls.forEach { url ->
            val result = linkConverter.convertGitHubToZread(url)
            // 应该返回原URL或安全的默认值
            assertTrue("Result should not be empty for URL: $url", result.isNotEmpty())
        }
    }

    /**
     * 测试HTTP错误码的处理
     * 需求 5.1, 5.2, 5.3: 不同HTTP错误的处理
     */
    @Test
    fun `test HTTP error codes handling`() {
        // Test 404 error
        val notFoundException = HttpException(Response.error<Any>(404, okhttp3.ResponseBody.create(null, "")))
        val notFoundMessage = networkErrorHandler.handleError(notFoundException)
        assertTrue("404 error should be handled", notFoundMessage.contains("不存在") || notFoundMessage.contains("404"))

        // Test 500 error
        val serverErrorException = HttpException(Response.error<Any>(500, okhttp3.ResponseBody.create(null, "")))
        val serverErrorMessage = networkErrorHandler.handleError(serverErrorException)
        assertTrue("500 error should be handled", serverErrorMessage.contains("服务器") || serverErrorMessage.contains("内部错误"))

        // Test 503 error
        val serviceUnavailableException = HttpException(Response.error<Any>(503, okhttp3.ResponseBody.create(null, "")))
        val serviceUnavailableMessage = networkErrorHandler.handleError(serviceUnavailableException)
        assertTrue("503 error should be handled", serviceUnavailableMessage.contains("服务") || serviceUnavailableMessage.contains("不可用"))
    }

    /**
     * 测试错误消息的本地化
     */
    @Test
    fun `test error message localization`() {
        val exceptions = listOf(
            UnknownHostException("Network error"),
            SocketTimeoutException("Timeout"),
            RuntimeException("Unknown error")
        )

        exceptions.forEach { exception ->
            val errorMessage = networkErrorHandler.handleError(exception)

            // 验证错误消息是中文的且不为空
            assertTrue("Error message should not be empty", errorMessage.isNotEmpty())
            assertTrue("Error message should be in Chinese", errorMessage.any { it.code > 127 })
        }
    }
}