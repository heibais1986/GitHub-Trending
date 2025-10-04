package com.example.githubtrending.data.model

import org.junit.Assert.*
import org.junit.Test

/**
 * TrendingResponse数据模型单元测试
 */
class TrendingResponseTest {

    @Test
    fun `TrendingResponse should create instance with all fields`() {
        // Given
        val date = "2023-12-01"
        val repositories = listOf(
            Repository(
                id = "1",
                name = "repo1",
                fullName = "user/repo1",
                description = "First repo",
                url = "https://github.com/user/repo1",
                stars = 100,
                language = "Kotlin",
                authorName = "user",
                authorAvatar = "avatar1.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z"
            ),
            Repository(
                id = "2",
                name = "repo2",
                fullName = "user/repo2",
                description = "Second repo",
                url = "https://github.com/user/repo2",
                stars = 200,
                language = "Java",
                authorName = "user",
                authorAvatar = "avatar2.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z"
            )
        )
        val total = 2

        // When
        val response = TrendingResponse(
            date = date,
            repositories = repositories,
            total = total
        )

        // Then
        assertEquals(date, response.date)
        assertEquals(repositories, response.repositories)
        assertEquals(total, response.total)
        assertEquals(2, response.repositories.size)
    }

    @Test
    fun `TrendingResponse should handle empty repositories list`() {
        // Given
        val date = "2023-12-01"
        val repositories = emptyList<Repository>()
        val total = 0

        // When
        val response = TrendingResponse(
            date = date,
            repositories = repositories,
            total = total
        )

        // Then
        assertEquals(date, response.date)
        assertTrue(response.repositories.isEmpty())
        assertEquals(0, response.total)
    }

    @Test
    fun `TrendingResponse equality should work correctly`() {
        // Given
        val repositories = listOf(
            Repository(
                id = "1",
                name = "repo1",
                fullName = "user/repo1",
                description = "Test repo",
                url = "https://github.com/user/repo1",
                stars = 100,
                language = "Kotlin",
                authorName = "user",
                authorAvatar = "avatar.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z",
                cachedAt = 1000L
            )
        )

        val response1 = TrendingResponse(
            date = "2023-12-01",
            repositories = repositories,
            total = 1
        )

        val response2 = TrendingResponse(
            date = "2023-12-01",
            repositories = repositories,
            total = 1
        )

        // Then
        assertEquals(response1, response2)
        assertEquals(response1.hashCode(), response2.hashCode())
    }

    @Test
    fun `TrendingResponse should validate total matches repositories count`() {
        // Given
        val repositories = listOf(
            Repository(
                id = "1",
                name = "repo1",
                fullName = "user/repo1",
                description = "Test repo",
                url = "https://github.com/user/repo1",
                stars = 100,
                language = "Kotlin",
                authorName = "user",
                authorAvatar = "avatar.png",
                createdAt = "2023-01-01T00:00:00Z",
                updatedAt = "2023-12-01T00:00:00Z"
            )
        )

        // When
        val response = TrendingResponse(
            date = "2023-12-01",
            repositories = repositories,
            total = 1
        )

        // Then
        assertEquals(response.repositories.size, response.total)
    }
}