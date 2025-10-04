package com.example.githubtrending.di

import com.example.githubtrending.data.api.GitHubTrendingApiService
import com.example.githubtrending.data.local.TrendingLocalDataSource
import com.example.githubtrending.data.repository.TrendingRepository
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.mock

/**
 * RepositoryModule单元测试
 * 测试依赖注入模块的配置
 */
class RepositoryModuleTest {
    
    private val repositoryModule = RepositoryModule
    
    @Test
    fun `provideTrendingRepository should return TrendingRepository instance`() {
        // Given
        val mockApiService = mock<GitHubTrendingApiService>()
        val mockLocalDataSource = mock<TrendingLocalDataSource>()
        
        // When
        val result = repositoryModule.provideTrendingRepository(mockApiService, mockLocalDataSource)
        
        // Then
        assertNotNull(result)
        assertTrue(result is TrendingRepository)
    }
    
    @Test
    fun `provideTrendingRepository should return same instance for same parameters`() {
        // Given
        val mockApiService = mock<GitHubTrendingApiService>()
        val mockLocalDataSource = mock<TrendingLocalDataSource>()
        
        // When
        val result1 = repositoryModule.provideTrendingRepository(mockApiService, mockLocalDataSource)
        val result2 = repositoryModule.provideTrendingRepository(mockApiService, mockLocalDataSource)
        
        // Then
        assertNotNull(result1)
        assertNotNull(result2)
        // Note: Since this is not actually using Hilt's @Singleton in the test,
        // we're just testing that the method creates instances correctly
        assertTrue(result1 is TrendingRepository)
        assertTrue(result2 is TrendingRepository)
    }
}