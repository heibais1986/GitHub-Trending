package com.example.githubtrending.data.model

/**
 * 数据模型：GitHub API搜索响应数据结构
 * 对应GitHub官方搜索API的返回格式
 */
data class TrendingResponse(
    val total_count: Int,
    val incomplete_results: Boolean,
    val items: List<Repository>
) {
    // 为了保持向后兼容，提供旧的属性名
    val repositories: List<Repository>
        get() = items

    val total: Int
        get() = total_count
}