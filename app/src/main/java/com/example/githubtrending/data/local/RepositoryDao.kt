package com.example.githubtrending.data.local

import androidx.room.*
import com.example.githubtrending.data.model.Repository

/**
 * Room DAO接口：定义Repository数据的数据库操作
 * 支持增删改查和缓存过期清理功能
 */
@Dao
interface RepositoryDao {
    
    /**
     * 获取所有仓库，按星标数降序排列
     */
    @Query("SELECT * FROM repositories ORDER BY stars DESC")
    suspend fun getAllRepositories(): List<Repository>
    
    /**
     * 根据ID获取特定仓库
     */
    @Query("SELECT * FROM repositories WHERE id = :id")
    suspend fun getRepositoryById(id: String): Repository?
    
    /**
     * 插入或替换仓库列表
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepositories(repositories: List<Repository>)
    
    /**
     * 插入单个仓库
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepository(repository: Repository)
    
    /**
     * 更新仓库信息
     */
    @Update
    suspend fun updateRepository(repository: Repository)
    
    /**
     * 删除特定仓库
     */
    @Delete
    suspend fun deleteRepository(repository: Repository)
    
    /**
     * 删除所有仓库
     */
    @Query("DELETE FROM repositories")
    suspend fun deleteAllRepositories()
    
    /**
     * 删除过期的缓存数据
     * @param expireTime 过期时间戳，早于此时间的数据将被删除
     */
    @Query("DELETE FROM repositories WHERE cached_at < :expireTime")
    suspend fun deleteExpiredRepositories(expireTime: Long)
    
    /**
     * 获取缓存数据的数量
     */
    @Query("SELECT COUNT(*) FROM repositories")
    suspend fun getRepositoryCount(): Int
    
    /**
     * 检查是否有有效的缓存数据
     * @param expireTime 过期时间戳
     */
    @Query("SELECT COUNT(*) FROM repositories WHERE cached_at >= :expireTime")
    suspend fun getValidCacheCount(expireTime: Long): Int
}