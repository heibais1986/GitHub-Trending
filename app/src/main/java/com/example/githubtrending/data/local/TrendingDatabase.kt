package com.example.githubtrending.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.githubtrending.data.model.Repository

/**
 * Room数据库类：GitHub热门仓库本地存储
 * 
 * 功能：
 * - 存储Repository实体数据
 * - 支持数据缓存和过期管理
 * - 提供类型转换器支持复杂数据类型
 */
@Database(
    entities = [Repository::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TrendingDatabase : RoomDatabase() {
    
    /**
     * 获取Repository数据访问对象
     */
    abstract fun repositoryDao(): RepositoryDao
    
    companion object {
        /**
         * 数据库名称
         */
        const val DATABASE_NAME = "trending_database"
        
        /**
         * 数据库实例（单例模式）
         */
        @Volatile
        private var INSTANCE: TrendingDatabase? = null
        
        /**
         * 获取数据库实例
         * 使用双重检查锁定模式确保线程安全的单例
         */
        fun getDatabase(context: Context): TrendingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TrendingDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration() // 开发阶段允许破坏性迁移
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * 清理数据库实例（主要用于测试）
         */
        fun clearInstance() {
            INSTANCE = null
        }
    }
}