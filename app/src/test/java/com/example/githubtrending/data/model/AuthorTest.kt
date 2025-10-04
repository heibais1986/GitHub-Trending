package com.example.githubtrending.data.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Author数据模型单元测试
 */
class AuthorTest {

    @Test
    fun `Author should create instance with name and avatar`() {
        // Given
        val name = "john_doe"
        val avatar = "https://avatars.githubusercontent.com/u/123456"

        // When
        val author = Author(name = name, avatar = avatar)

        // Then
        assertEquals(name, author.name)
        assertEquals(avatar, author.avatar)
    }

    @Test
    fun `Author equality should work correctly`() {
        // Given
        val author1 = Author(name = "user1", avatar = "avatar1.png")
        val author2 = Author(name = "user1", avatar = "avatar1.png")
        val author3 = Author(name = "user2", avatar = "avatar1.png")

        // Then
        assertEquals(author1, author2)
        assertEquals(author1.hashCode(), author2.hashCode())
        assertNotEquals(author1, author3)
    }

    @Test
    fun `Author should handle empty strings`() {
        // Given
        val author = Author(name = "", avatar = "")

        // Then
        assertEquals("", author.name)
        assertEquals("", author.avatar)
    }

    @Test
    fun `Author toString should contain name and avatar`() {
        // Given
        val author = Author(name = "testuser", avatar = "test.png")

        // When
        val toString = author.toString()

        // Then
        assertTrue(toString.contains("testuser"))
        assertTrue(toString.contains("test.png"))
    }
}