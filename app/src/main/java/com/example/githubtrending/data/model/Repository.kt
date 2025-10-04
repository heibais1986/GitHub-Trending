package com.example.githubtrending.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 数据模型：GitHub仓库信息
 * 用于Room数据库存储和API响应解析
 */
@Entity(tableName = "repositories")
data class Repository(
    @PrimaryKey 
    val id: String,
    val name: String,
    val fullName: String,
    val description: String?,
    val url: String,
    val stars: Int,
    val language: String?,
    val authorName: String,
    val authorAvatar: String,
    val createdAt: String,
    val updatedAt: String,
    @ColumnInfo(name = "cached_at") 
    val cachedAt: Long = System.currentTimeMillis()
)