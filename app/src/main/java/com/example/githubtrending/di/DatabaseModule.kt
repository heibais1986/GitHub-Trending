package com.example.githubtrending.di

import android.content.Context
import androidx.room.Room
import com.example.githubtrending.data.local.RepositoryDao
import com.example.githubtrending.data.local.TrendingDatabase
import com.example.githubtrending.data.local.TrendingLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt数据库模块
 * 提供Room数据库相关的依赖注入配置
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * 提供TrendingDatabase实例
     * 使用应用程序上下文创建数据库实例
     */
    @Provides
    @Singleton
    fun provideTrendingDatabase(
        @ApplicationContext context: Context
    ): TrendingDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            TrendingDatabase::class.java,
            TrendingDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    /**
     * 提供RepositoryDao实例
     * 从数据库实例中获取DAO
     */
    @Provides
    fun provideRepositoryDao(database: TrendingDatabase): RepositoryDao {
        return database.repositoryDao()
    }
    
    /**
     * 提供TrendingLocalDataSource实例
     * 注入RepositoryDao依赖
     */
    @Provides
    @Singleton
    fun provideTrendingLocalDataSource(repositoryDao: RepositoryDao): TrendingLocalDataSource {
        return TrendingLocalDataSource(repositoryDao)
    }
}