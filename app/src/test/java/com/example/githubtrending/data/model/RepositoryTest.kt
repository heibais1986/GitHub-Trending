package com.example.githubtrending.data.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Repository数据模型单元测试
 */
class RepositoryTest {

    @Test
    fun `Repository should create instance with all required fields`() {
        // Given
        val id = "123456"
        val name = "awesome-project"
        val fullName = "user/awesome-project"
        val description = "An awesome project"
        val url = "https://github.com/user/awesome-project"
        val stars = 1000
        val language = "Kotlin"
        val authorName = "user"
        val authorAvatar = "https://avatars.githubusercontent.com/u/123456"
        val createdAt = "2023-01-01T00:00:00Z"
        val updatedAt = "2023-12-01T00:00:00Z"
        val cachedAt = System.currentTimeMillis()

        // When
        val repository = Repository(
            id = id,
            name = name,
            fullName = fullName,
            description = description,
            url = url,
            stars = stars,
            language = language,
            authorName = authorName,
            authorAvatar = authorAvatar,
            createdAt = createdAt,
            updatedAt = updatedAt,
            cachedAt = cachedAt
        )

        // Then
        assertEquals(id, repository.id)
        assertEquals(name, repository.name)
        assertEquals(fullName, repository.fullName)
        assertEquals(description, repository.description)
        assertEquals(url, repository.url)
        assertEquals(stars, repository.stars)
        assertEquals(language, repository.language)
        assertEquals(authorName, repository.authorName)
        assertEquals(authorAvatar, repository.authorAvatar)
        assertEquals(createdAt, repository.createdAt)
        assertEquals(updatedAt, repository.updatedAt)
        assertEquals(cachedAt, repository.cachedAt)
    }

    @Test
    fun `Repository should handle null description and language`() {
        // Given
        val repository = Repository(
            id = "123",
            name = "test",
            fullName = "user/test",
            description = null,
            url = "https://github.com/user/test",
            stars = 0,
            language = null,
            authorName = "user",
            authorAvatar = "avatar.png",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z"
        )

        // Then
        assertNull(repository.description)
        assertNull(repository.language)
    }

    @Test
    fun `Repository should use current time as default cachedAt`() {
        // Given
        val beforeCreation = System.currentTimeMillis()
        
        // When
        val repository = Repository(
            id = "123",
            name = "test",
            fullName = "user/test",
            description = "test",
            url = "https://github.com/user/test",
            stars = 0,
            language = "Kotlin",
            authorName = "user",
            authorAvatar = "avatar.png",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z"
        )
        
        val afterCreation = System.currentTimeMillis()

        // Then
        assertTrue(repository.cachedAt >= beforeCreation)
        assertTrue(repository.cachedAt <= afterCreation)
    }

    @Test
    fun `Repository equality should work correctly`() {
        // Given
        val repository1 = Repository(
            id = "123",
            name = "test",
            fullName = "user/test",
            description = "test",
            url = "https://github.com/user/test",
            stars = 100,
            language = "Kotlin",
            authorName = "user",
            authorAvatar = "avatar.png",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z",
            cachedAt = 1000L
        )

        val repository2 = Repository(
            id = "123",
            name = "test",
            fullName = "user/test",
            description = "test",
            url = "https://github.com/user/test",
            stars = 100,
            language = "Kotlin",
            authorName = "user",
            authorAvatar = "avatar.png",
            createdAt = "2023-01-01T00:00:00Z",
            updatedAt = "2023-01-01T00:00:00Z",
            cachedAt = 1000L
        )

        // Then
        assertEquals(repository1, repository2)
        assertEquals(repository1.hashCode(), repository2.hashCode())
    }
}