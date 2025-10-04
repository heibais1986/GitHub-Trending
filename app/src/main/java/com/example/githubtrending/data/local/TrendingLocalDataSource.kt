package com.example.githubtrending.data.local

import com.example.githubtrending.data.model.Repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 本地数据源类
 * 负责管理Repository数据的本地缓存，包括数据存储、获取和过期清理
 */
@Singleton
class TrendingLocalDataSource @Inject constructor(
    private val repositoryDao: RepositoryDao
) {
    
    companion object {
        /**
         * 缓存有效期：24小时（毫秒）
         */
        private const val CACHE_VALIDITY_DURATION = 24 * 60 * 60 * 1000L
        
        /**
         * 最大缓存数量
         */
        private const val MAX_CACHE_SIZE = 100
    }
    
    /**
     * 获取缓存的仓库列表
     * @return 缓存的仓库列表，如果缓存过期则返回空列表
     */
    suspend fun getCachedRepositories(): List<Repository> {
        return try {
            // 先清理过期数据
            clearExpiredCache()
            
            // 获取有效的缓存数据
            repositoryDao.getAllRepositories()
        } catch (e: Exception) {
            // 如果获取缓存失败，返回空列表
            emptyList()
        }
    }
    
    /**
     * 获取缓存的仓库列表作为Flow
     * @return Flow<List<Repository>> 缓存数据流
     */
    fun getCachedRepositoriesFlow(): Flow<List<Repository>> = flow {
        emit(getCachedRepositories())
    }
    
    /**
     * 保存仓库列表到本地缓存
     * @param repositories 要缓存的仓库列表
     */
    suspend fun saveRepositories(repositories: List<Repository>) {
        try {
            // 限制缓存数量，只保存前MAX_CACHE_SIZE个
            val repositoriesToSave = repositories.take(MAX_CACHE_SIZE).map { repo ->
                repo.copy(cachedAt = System.currentTimeMillis())
            }
            
            // 清空旧数据并插入新数据
            repositoryDao.deleteAllRepositories()
            repositoryDao.insertRepositories(repositoriesToSave)
            
        } catch (e: Exception) {
            // 记录错误但不抛出异常，避免影响主流程
            e.printStackTrace()
        }
    }
    
    /**
     * 保存单个仓库到本地缓存
     * @param repository 要缓存的仓库
     */
    suspend fun saveRepository(repository: Repository) {
        try {
            val repositoryWithTimestamp = repository.copy(cachedAt = System.currentTimeMillis())
            repositoryDao.insertRepository(repositoryWithTimestamp)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 根据ID获取特定仓库
     * @param id 仓库ID
     * @return Repository对象，如果不存在或已过期则返回null
     */
    suspend fun getRepositoryById(id: String): Repository? {
        return try {
            val repository = repositoryDao.getRepositoryById(id)
            
            // 检查是否过期
            if (repository != null && !isExpired(repository.cachedAt)) {
                repository
            } else {
                // 如果过期，删除该记录
                repository?.let { repositoryDao.deleteRepository(it) }
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 检查缓存是否有效（未过期且有数据）
     * @return true如果缓存有效，false如果缓存无效或过期
     */
    suspend fun isCacheValid(): Boolean {
        return try {
            val currentTime = System.currentTimeMillis()
            val expireTime = currentTime - CACHE_VALIDITY_DURATION
            val validCount = repositoryDao.getValidCacheCount(expireTime)
            validCount > 0
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * 获取缓存数据的数量
     * @return 缓存中的仓库数量
     */
    suspend fun getCacheSize(): Int {
        return try {
            repositoryDao.getRepositoryCount()
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * 清理过期的缓存数据
     */
    suspend fun clearExpiredCache() {
        try {
            val currentTime = System.currentTimeMillis()
            val expireTime = currentTime - CACHE_VALIDITY_DURATION
            repositoryDao.deleteExpiredRepositories(expireTime)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 清空所有缓存数据
     */
    suspend fun clearAllCache() {
        try {
            repositoryDao.deleteAllRepositories()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 更新仓库信息
     * @param repository 要更新的仓库
     */
    suspend fun updateRepository(repository: Repository) {
        try {
            val updatedRepository = repository.copy(cachedAt = System.currentTimeMillis())
            repositoryDao.updateRepository(updatedRepository)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 删除特定仓库
     * @param repository 要删除的仓库
     */
    suspend fun deleteRepository(repository: Repository) {
        try {
            repositoryDao.deleteRepository(repository)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 检查数据是否过期
     * @param cachedAt 缓存时间戳
     * @return true如果已过期，false如果仍有效
     */
    private fun isExpired(cachedAt: Long): Boolean {
        val currentTime = System.currentTimeMillis()
        return (currentTime - cachedAt) > CACHE_VALIDITY_DURATION
    }
    
    /**
     * 获取缓存统计信息
     * @return CacheStats 缓存统计数据
     */
    suspend fun getCacheStats(): CacheStats {
        return try {
            val totalCount = repositoryDao.getRepositoryCount()
            val currentTime = System.currentTimeMillis()
            val expireTime = currentTime - CACHE_VALIDITY_DURATION
            val validCount = repositoryDao.getValidCacheCount(expireTime)
            val expiredCount = totalCount - validCount
            
            CacheStats(
                totalCount = totalCount,
                validCount = validCount,
                expiredCount = expiredCount,
                isValid = validCount > 0
            )
        } catch (e: Exception) {
            CacheStats()
        }
    }
}

/**
 * 缓存统计数据类
 */
data class CacheStats(
    val totalCount: Int = 0,
    val validCount: Int = 0,
    val expiredCount: Int = 0,
    val isValid: Boolean = false
)