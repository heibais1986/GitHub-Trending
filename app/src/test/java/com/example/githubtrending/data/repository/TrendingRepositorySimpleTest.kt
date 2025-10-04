package com.example.githubtrending.data.repository

import com.example.githubtrending.data.api.GitHubTrendingApiService
import com.example.githubtrending.data.local.TrendingLocalDataSource
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.model.TrendingResponse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify

/**
 * TrendingRepository简单单元测试
 * 测试基本功能是否正常工作
 */
class TrendingRepositorySimpleTest {
    
    private lateinit var repository: TrendingRepository
    
    @Mock
    private lateinit var mockApiService: GitHubTrendingApiService
    
    @Mock
    private lateinit var mockLocalDataSource: TrendingLocalDataSource
    
    // 测试数据
    private val testRepository = Repository(
        id = "1",
        name = "test-repo",
        fullName = "user/test-repo",
        description = "Test repository",
        url = "https://github.com/user/test-repo",
        stars = 100,
        language = "Kotlin",
        authorName = "user",
        authorAvatar = "https://avatar.com",
        createdAt = "2023-01-01",
        updatedAt = "2023-01-02",
        cachedAt = System.currentTimeMillis()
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
    fun `getRepositoryById should delegate to local data source`() = runTest {
        // Given
        val repositoryId = "1"
        whenever(mockLocalDataSource.getRepositoryById(repositoryId)).thenReturn(testRepository)
        
        // When
        val result = repository.getRepositoryById(repositoryId)
        
        // Then
        assertEquals(testRepository, result)
        verify(mockLocalDataSource).getRepositoryById(repositoryId)
    }
    
    @Test
    fun `getRepositoryById should return null when not found`() = runTest {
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
    fun `isCacheValid should delegate to local data source`() = runTest {
        // Given
        whenever(mockLocalDataSource.isCacheValid()).thenReturn(true)
        
        // When
        val result = repository.isCacheValid()
        
        // Then
        assertTrue(result)
        verify(mockLocalDataSource).isCacheValid()
    }
    
    @Test
    fun `isCacheValid should return false when cache is invalid`() = runTest {
        // Given
        whenever(mockLocalDataSource.isCacheValid()).thenReturn(false)
        
        // When
        val result = repository.isCacheValid()
        
        // Then
        assertFalse(result)
        verify(mockLocalDataSource).isCacheValid()
    }
    
    @Test
    fun `clearCache should delegate to local data source`() = runTest {
        // When
        repository.clearCache()
        
        // Then
        verify(mockLocalDataSource).clearAllCache()
    }
    
    @Test
    fun `getCacheStats should delegate to local data source`() = runTest {
        // Given
        val expectedStats = com.example.githubtrending.data.local.CacheStats(
            totalCount = 5,
            validCount = 3,
            expiredCount = 2,
            isValid = true
        )
        whenever(mockLocalDataSource.getCacheStats()).thenReturn(expectedStats)
        
        // When
        val result = repository.getCacheStats()
        
        // Then
        assertEquals(expectedStats, result)
        verify(mockLocalDataSource).getCacheStats()
    }
}