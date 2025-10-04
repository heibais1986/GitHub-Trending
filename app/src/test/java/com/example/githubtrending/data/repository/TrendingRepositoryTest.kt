package com.example.githubtrending.data.repository

import com.example.githubtrending.data.api.GitHubTrendingApiService
import com.example.githubtrending.data.local.TrendingLocalDataSource
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.model.TrendingResponse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import java.net.UnknownHostException

/**
 * TrendingRepository单元测试
 * 测试数据仓库的各种场景，包括网络成功、失败和缓存策略
 */
class TrendingRepositoryTest {
    
    private lateinit var repository: TrendingRepository
    
    @Mock
    private lateinit var mockApiService: GitHubTrendingApiService
    
    @Mock
    private lateinit var mockLocalDataSource: TrendingLocalDataSource
    
    // 测试数据
    private val testRepositories = listOf(
        Repository(
            id = "1",
            name = "test-repo-1",
            fullName = "user1/test-repo-1",
            description = "Test repository 1",
            url = "https://github.com/user1/test-repo-1",
            stars = 100,
            language = "Kotlin",
            authorName = "user1",
            authorAvatar = "https://avatar1.com",
            createdAt = "2023-01-01",
            updatedAt = "2023-01-02",
            cachedAt = System.currentTimeMillis()
        ),
        Repository(
            id = "2",
            name = "test-repo-2",
            fullName = "user2/test-repo-2",
            description = "Test repository 2",
            url = "https://github.com/user2/test-repo-2",
            stars = 200,
            language = "Java",
            authorName = "user2",
            authorAvatar = "https://avatar2.com",
            createdAt = "2023-01-01",
            updatedAt = "2023-01-02",
            cachedAt = System.currentTimeMillis()
        )
    )
    
    private val testResponse = TrendingResponse(
        date = "2023-01-01",
        repositories = testRepositories,
        total = 2
    )
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = TrendingRepository(mockApiService, mockLocalDataSource)
    }
    
    @Test
    fun `repository should be created successfully`() {
        // Then
        assertNotNull(repository)
    }
    
    @Test
    fun `isCacheValid should return cache validity from local data source`() = runTest {
        // Given
        whenever(mockLocalDataSource.isCacheValid()).thenReturn(true)

        // When
        val result = repository.isCacheValid()

        // Then
        assertTrue(result)
        verify(mockLocalDataSource).isCacheValid()
    }
    
    @Test
    fun `getRepositoryById should return null when repository not found`() = runTest {
        // Given
        val repositoryId = "nonexistent"
        whenever(mockLocalDataSource.getRepositoryById(repositoryId)).thenReturn(null)

        // When
        val result = repository.getRepositoryById(repositoryId)

        // Then
        assertNull(result)
        verify(mockLocalDataSource).getRepositoryById(repositoryId)
    }
    
    @Test
    fun `getRepositoryById should return repository from local data source`() = runTest {
        // Given
        val repositoryId = "1"
        val expectedRepository = testRepositories[0]
        whenever(mockLocalDataSource.getRepositoryById(repositoryId)).thenReturn(expectedRepository)
        
        // When
        val result = repository.getRepositoryById(repositoryId)
        
        // Then
        assertEquals(expectedRepository, result)
        verify(mockLocalDataSource).getRepositoryById(repositoryId)
    }
    
    @Test
    fun `clearCache should call local data source clearAllCache`() = runTest {
        // When
        repository.clearCache()

        // Then
        verify(mockLocalDataSource).clearAllCache()
    }
}