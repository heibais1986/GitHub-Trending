package com.example.githubtrending.di

import com.example.githubtrending.data.api.GitHubTrendingApiService
import com.example.githubtrending.data.local.TrendingLocalDataSource
import com.example.githubtrending.data.repository.TrendingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository模块
 * 提供Repository层的依赖注入配置
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    /**
     * 提供TrendingRepository实例
     * 
     * @param apiService API服务
     * @param localDataSource 本地数据源
     * @return TrendingRepository实例
     */
    @Provides
    @Singleton
    fun provideTrendingRepository(
        apiService: GitHubTrendingApiService,
        localDataSource: TrendingLocalDataSource
    ): TrendingRepository {
        return TrendingRepository(apiService, localDataSource)
    }
}