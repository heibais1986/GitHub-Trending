package com.example.githubtrending.data.network

import org.junit.Assert.*
import org.junit.Test

/**
 * NetworkResult单元测试
 */
class NetworkResultTest {

    @Test
    fun `Success should create instance with data`() {
        // Given
        val data = "test data"

        // When
        val result = NetworkResult.Success(data)

        // Then
        assertEquals(data, result.data)
        assertTrue(result.isSuccess())
        assertFalse(result.isError())
        assertFalse(result.isLoading())
    }

    @Test
    fun `Error should create instance with exception and message`() {
        // Given
        val exception = RuntimeException("Test error")
        val message = "Custom error message"

        // When
        val result = NetworkResult.Error<String>(exception, message)

        // Then
        assertEquals(exception, result.exception)
        assertEquals(message, result.message)
        assertFalse(result.isSuccess())
        assertTrue(result.isError())
        assertFalse(result.isLoading())
    }

    @Test
    fun `Error should use exception message as default`() {
        // Given
        val exception = RuntimeException("Test error")

        // When
        val result = NetworkResult.Error<String>(exception)

        // Then
        assertEquals(exception, result.exception)
        assertEquals("Test error", result.message)
    }

    @Test
    fun `Error should handle exception with null message`() {
        // Given
        val exception = RuntimeException(null as String?)

        // When
        val result = NetworkResult.Error<String>(exception)

        // Then
        assertEquals(exception, result.exception)
        assertEquals("Unknown error", result.message)
    }

    @Test
    fun `Loading should create instance with loading state`() {
        // When
        val result = NetworkResult.Loading<String>()

        // Then
        assertTrue(result.loading)
        assertFalse(result.isSuccess())
        assertFalse(result.isError())
        assertTrue(result.isLoading())
    }

    @Test
    fun `Loading should accept custom loading state`() {
        // When
        val result = NetworkResult.Loading<String>(false)

        // Then
        assertFalse(result.loading)
        assertTrue(result.isLoading()) // isLoading() checks instance type, not the loading property
    }

    @Test
    fun `getDataOrNull should return data for Success`() {
        // Given
        val data = "test data"
        val result = NetworkResult.Success(data)

        // When
        val retrievedData = result.getDataOrNull()

        // Then
        assertEquals(data, retrievedData)
    }

    @Test
    fun `getDataOrNull should return null for Error`() {
        // Given
        val result = NetworkResult.Error<String>(RuntimeException())

        // When
        val retrievedData = result.getDataOrNull()

        // Then
        assertNull(retrievedData)
    }

    @Test
    fun `getDataOrNull should return null for Loading`() {
        // Given
        val result = NetworkResult.Loading<String>()

        // When
        val retrievedData = result.getDataOrNull()

        // Then
        assertNull(retrievedData)
    }

    @Test
    fun `getErrorOrNull should return error message for Error`() {
        // Given
        val errorMessage = "Test error"
        val result = NetworkResult.Error<String>(RuntimeException(), errorMessage)

        // When
        val retrievedError = result.getErrorOrNull()

        // Then
        assertEquals(errorMessage, retrievedError)
    }

    @Test
    fun `getErrorOrNull should return null for Success`() {
        // Given
        val result = NetworkResult.Success("data")

        // When
        val retrievedError = result.getErrorOrNull()

        // Then
        assertNull(retrievedError)
    }

    @Test
    fun `getErrorOrNull should return null for Loading`() {
        // Given
        val result = NetworkResult.Loading<String>()

        // When
        val retrievedError = result.getErrorOrNull()

        // Then
        assertNull(retrievedError)
    }

    @Test
    fun `NetworkResult should work with different data types`() {
        // Given
        val stringResult = NetworkResult.Success("string")
        val intResult = NetworkResult.Success(42)
        val listResult = NetworkResult.Success(listOf(1, 2, 3))

        // Then
        assertEquals("string", stringResult.data)
        assertEquals(42, intResult.data)
        assertEquals(listOf(1, 2, 3), listResult.data)
    }
}