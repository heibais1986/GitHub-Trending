package com.example.githubtrending.data.repository

import com.example.githubtrending.data.api.GitHubTrendingApiService
import com.example.githubtrending.data.local.TrendingLocalDataSource
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.network.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.catch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 热门仓库数据仓库类
 * 整合网络和本地数据源，实现缓存优先的数据获取策略
 * 
 * 数据获取策略：
 * 1. 首先检查本地缓存是否有效
 * 2. 如果缓存有效，先发射缓存数据
 * 3. 然后尝试获取网络数据更新缓存
 * 4. 如果网络请求失败且有缓存数据，使用缓存数据
 * 5. 如果网络请求失败且无缓存数据，抛出异常
 */
@Singleton
class TrendingRepository @Inject constructor(
    private val apiService: GitHubTrendingApiService,
    private val localDataSource: TrendingLocalDataSource
) {
    
    /**
     * 获取热门仓库列表
     * 实现缓存优先策略：先返回缓存数据，然后尝试更新
     * 
     * @return Flow<List<Repository>> 仓库列表数据流
     */
    fun getTrendingRepositories(): Flow<List<Repository>> = flow {
        try {
            // 1. 检查并发射缓存数据
            val cachedData = localDataSource.getCachedRepositories()
            if (cachedData.isNotEmpty()) {
                emit(cachedData)
            }
            
            // 2. 尝试获取网络数据
            val remoteResponse = apiService.getTrendingRepositories()
            val remoteData = remoteResponse.repositories
            
            // 3. 保存到本地缓存
            localDataSource.saveRepositories(remoteData)
            
            // 4. 发射最新数据（如果与缓存数据不同）
            if (remoteData != cachedData) {
                emit(remoteData)
            }
            
        } catch (exception: Exception) {
            // 5. 网络请求失败时的处理
            val cachedData = localDataSource.getCachedRepositories()
            if (cachedData.isNotEmpty()) {
                // 如果有缓存数据，使用缓存数据
                emit(cachedData)
            } else {
                // 如果没有缓存数据，抛出异常
                throw exception
            }
        }
    }
    
    /**
     * 获取指定日期的热门仓库列表
     * 
     * @param date 日期字符串 (格式: YYYY-MM-DD)
     * @return Flow<List<Repository>> 仓库列表数据流
     */
    fun getTrendingRepositories(date: String): Flow<List<Repository>> = flow {
        try {
            // 对于指定日期的请求，直接从网络获取
            val remoteResponse = apiService.getTrendingRepositories(date)
            val remoteData = remoteResponse.repositories
            
            // 如果是今天的数据，保存到缓存
            val today = java.time.LocalDate.now().toString()
            if (date == today) {
                localDataSource.saveRepositories(remoteData)
            }
            
            emit(remoteData)
            
        } catch (exception: Exception) {
            // 如果是今天的数据且网络失败，尝试使用缓存
            val today = java.time.LocalDate.now().toString()
            if (date == today) {
                val cachedData = localDataSource.getCachedRepositories()
                if (cachedData.isNotEmpty()) {
                    emit(cachedData)
                } else {
                    throw exception
                }
            } else {
                throw exception
            }
        }
    }
    
    /**
     * 刷新数据
     * 强制从网络获取最新数据并更新缓存
     * 
     * @return Flow<List<Repository>> 仓库列表数据流
     */
    fun refreshRepositories(): Flow<List<Repository>> = flow {
        try {
            // 直接从网络获取数据
            val remoteResponse = apiService.getTrendingRepositories()
            val remoteData = remoteResponse.repositories
            
            // 更新本地缓存
            localDataSource.saveRepositories(remoteData)
            
            // 发射最新数据
            emit(remoteData)
            
        } catch (exception: Exception) {
            // 刷新失败时，仍然尝试返回缓存数据
            val cachedData = localDataSource.getCachedRepositories()
            if (cachedData.isNotEmpty()) {
                emit(cachedData)
            }
            // 无论是否有缓存数据，都要抛出异常让UI知道刷新失败
            throw exception
        }
    }
    
    /**
     * 获取热门仓库列表（带NetworkResult封装）
     * 提供更详细的状态信息
     * 
     * @return Flow<NetworkResult<List<Repository>>> 带状态的数据流
     */
    fun getTrendingRepositoriesWithResult(): Flow<NetworkResult<List<Repository>>> = flow {
        emit(NetworkResult.Loading())
        
        try {
            // 先尝试发射缓存数据
            val cachedData = localDataSource.getCachedRepositories()
            if (cachedData.isNotEmpty()) {
                emit(NetworkResult.Success(cachedData))
            }
            
            // 然后获取网络数据
            val remoteResponse = apiService.getTrendingRepositories()
            val remoteData = remoteResponse.repositories
            
            // 保存到缓存
            localDataSource.saveRepositories(remoteData)
            
            // 发射最新数据
            emit(NetworkResult.Success(remoteData))
            
        } catch (exception: Exception) {
            // 处理异常
            val cachedData = localDataSource.getCachedRepositories()
            if (cachedData.isNotEmpty()) {
                // 有缓存数据时，发射缓存数据但也要报告错误
                emit(NetworkResult.Success(cachedData))
            } else {
                // 没有缓存数据时，发射错误状态
                emit(NetworkResult.Error(exception))
            }
        }
    }
    
    /**
     * 根据ID获取特定仓库
     * 
     * @param id 仓库ID
     * @return Repository? 仓库对象，如果不存在则返回null
     */
    suspend fun getRepositoryById(id: String): Repository? {
        return try {
            // 先从本地缓存查找
            localDataSource.getRepositoryById(id)
        } catch (exception: Exception) {
            null
        }
    }
    
    /**
     * 检查缓存是否有效
     * 
     * @return Boolean 缓存是否有效
     */
    suspend fun isCacheValid(): Boolean {
        return try {
            localDataSource.isCacheValid()
        } catch (exception: Exception) {
            false
        }
    }
    
    /**
     * 清除所有缓存数据
     */
    suspend fun clearCache() {
        try {
            localDataSource.clearAllCache()
        } catch (exception: Exception) {
            // 忽略清除缓存时的异常
        }
    }
    
    /**
     * 获取缓存统计信息
     * 
     * @return CacheStats 缓存统计数据
     */
    suspend fun getCacheStats() = localDataSource.getCacheStats()
}