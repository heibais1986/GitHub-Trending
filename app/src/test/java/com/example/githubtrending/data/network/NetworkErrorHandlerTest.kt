package com.example.githubtrending.data.network

import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * NetworkErrorHandler单元测试
 */
class NetworkErrorHandlerTest {

    private lateinit var errorHandler: NetworkErrorHandler

    @Before
    fun setUp() {
        errorHandler = NetworkErrorHandler()
    }

    @Test
    fun `handleError should return network connection message for UnknownHostException`() {
        // Given
        val exception = UnknownHostException("Unable to resolve host")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("网络连接失败，请检查网络设置", result)
    }

    @Test
    fun `handleError should return timeout message for SocketTimeoutException`() {
        // Given
        val exception = SocketTimeoutException("timeout")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("请求超时，请稍后重试", result)
    }

    @Test
    fun `handleError should return specific message for 400 HttpException`() {
        // Given
        val response = Response.error<String>(400, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("请求参数错误", result)
    }

    @Test
    fun `handleError should return specific message for 401 HttpException`() {
        // Given
        val response = Response.error<String>(401, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("未授权访问", result)
    }

    @Test
    fun `handleError should return specific message for 404 HttpException`() {
        // Given
        val response = Response.error<String>(404, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("请求的数据不存在", result)
    }

    @Test
    fun `handleError should return specific message for 500 HttpException`() {
        // Given
        val response = Response.error<String>(500, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("服务器内部错误", result)
    }

    @Test
    fun `handleError should return generic message for unknown HttpException code`() {
        // Given
        val response = Response.error<String>(418, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("网络请求失败 (418)", result)
    }

    @Test
    fun `handleError should return generic message for unknown exception`() {
        // Given
        val exception = RuntimeException("Something went wrong")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("未知错误：Something went wrong", result)
    }

    @Test
    fun `handleError should handle exception with null message`() {
        // Given
        val exception = RuntimeException(null as String?)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("未知错误：请稍后重试", result)
    }

    @Test
    fun `isNetworkError should return true for UnknownHostException`() {
        // Given
        val exception = UnknownHostException()

        // When
        val result = errorHandler.isNetworkError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isNetworkError should return true for SocketTimeoutException`() {
        // Given
        val exception = SocketTimeoutException()

        // When
        val result = errorHandler.isNetworkError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isNetworkError should return true for 500+ HttpException`() {
        // Given
        val response = Response.error<String>(500, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isNetworkError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isNetworkError should return false for 400 HttpException`() {
        // Given
        val response = Response.error<String>(400, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isNetworkError(exception)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isClientError should return true for 4xx HttpException`() {
        // Given
        val response = Response.error<String>(404, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isClientError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isClientError should return false for 500 HttpException`() {
        // Given
        val response = Response.error<String>(500, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isClientError(exception)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isServerError should return true for 5xx HttpException`() {
        // Given
        val response = Response.error<String>(503, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isServerError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isServerError should return false for 4xx HttpException`() {
        // Given
        val response = Response.error<String>(404, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isServerError(exception)

        // Then
        assertFalse(result)
    }

    // 测试新增的网络连接错误处理 (需求 5.1)
    @Test
    fun `handleError should return network connection message for ConnectException`() {
        // Given
        val exception = ConnectException("Connection refused")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("网络连接失败，请检查网络设置", result)
    }

    @Test
    fun `handleError should return network exception message for IOException`() {
        // Given
        val exception = IOException("Network error")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("网络连接异常，请稍后重试", result)
    }

    // 测试数据解析错误处理 (需求 5.2)
    @Test
    fun `handleError should return parsing error message for JsonParseException`() {
        // Given
        val exception = JsonParseException("Invalid JSON")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("数据格式错误", result)
    }

    @Test
    fun `handleError should return parsing error message for JsonSyntaxException`() {
        // Given
        val exception = JsonSyntaxException("JSON syntax error")

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("数据格式错误", result)
    }

    // 测试服务不可用错误处理 (需求 5.3)
    @Test
    fun `handleError should return service unavailable message for 503 HttpException`() {
        // Given
        val response = Response.error<String>(503, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("服务暂时不可用，请稍后重试", result)
    }

    // 测试新增的辅助方法
    @Test
    fun `isParsingError should return true for JsonParseException`() {
        // Given
        val exception = JsonParseException("Invalid JSON")

        // When
        val result = errorHandler.isParsingError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isParsingError should return true for JsonSyntaxException`() {
        // Given
        val exception = JsonSyntaxException("JSON syntax error")

        // When
        val result = errorHandler.isParsingError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isParsingError should return false for other exceptions`() {
        // Given
        val exception = UnknownHostException()

        // When
        val result = errorHandler.isParsingError(exception)

        // Then
        assertFalse(result)
    }

    // 测试可重试错误判断 (需求 3.5)
    @Test
    fun `isRetryableError should return true for SocketTimeoutException`() {
        // Given
        val exception = SocketTimeoutException()

        // When
        val result = errorHandler.isRetryableError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isRetryableError should return true for ConnectException`() {
        // Given
        val exception = ConnectException()

        // When
        val result = errorHandler.isRetryableError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isRetryableError should return true for IOException`() {
        // Given
        val exception = IOException()

        // When
        val result = errorHandler.isRetryableError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isRetryableError should return true for 5xx HttpException`() {
        // Given
        val response = Response.error<String>(500, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isRetryableError(exception)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isRetryableError should return false for 4xx HttpException`() {
        // Given
        val response = Response.error<String>(404, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.isRetryableError(exception)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isRetryableError should return false for JsonParseException`() {
        // Given
        val exception = JsonParseException("Invalid JSON")

        // When
        val result = errorHandler.isRetryableError(exception)

        // Then
        assertFalse(result)
    }

    // 测试错误严重程度
    @Test
    fun `getErrorSeverity should return CRITICAL for UnknownHostException`() {
        // Given
        val exception = UnknownHostException()

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.CRITICAL, result)
    }

    @Test
    fun `getErrorSeverity should return CRITICAL for ConnectException`() {
        // Given
        val exception = ConnectException()

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.CRITICAL, result)
    }

    @Test
    fun `getErrorSeverity should return WARNING for SocketTimeoutException`() {
        // Given
        val exception = SocketTimeoutException()

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.WARNING, result)
    }

    @Test
    fun `getErrorSeverity should return ERROR for JsonParseException`() {
        // Given
        val exception = JsonParseException("Invalid JSON")

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.ERROR, result)
    }

    @Test
    fun `getErrorSeverity should return ERROR for 4xx HttpException`() {
        // Given
        val response = Response.error<String>(404, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.ERROR, result)
    }

    @Test
    fun `getErrorSeverity should return CRITICAL for 5xx HttpException`() {
        // Given
        val response = Response.error<String>(500, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.CRITICAL, result)
    }

    @Test
    fun `getErrorSeverity should return ERROR for unknown exception`() {
        // Given
        val exception = RuntimeException("Unknown error")

        // When
        val result = errorHandler.getErrorSeverity(exception)

        // Then
        assertEquals(NetworkErrorHandler.ErrorSeverity.ERROR, result)
    }

    // 测试其他HTTP状态码的错误处理
    @Test
    fun `handleError should return specific message for 403 HttpException`() {
        // Given
        val response = Response.error<String>(403, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("访问被禁止", result)
    }

    @Test
    fun `handleError should return specific message for 502 HttpException`() {
        // Given
        val response = Response.error<String>(502, "".toResponseBody("text/plain".toMediaType()))
        val exception = HttpException(response)

        // When
        val result = errorHandler.handleError(exception)

        // Then
        assertEquals("网关错误", result)
    }
}