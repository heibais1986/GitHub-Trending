package com.example.githubtrending.data.api

import com.example.githubtrending.data.model.TrendingResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * GitHub热门仓库API服务接口
 * 使用GitHub官方API获取公开仓库信息
 */
interface GitHubTrendingApiService {

    /**
     * 获取热门仓库列表（使用GitHub搜索API）
     * @param sort 排序方式 (stars, forks, updated)
     * @param order 排序顺序 (desc, asc)
     * @param per_page 每页数量
     * @return 仓库搜索响应数据
     */
    @GET("search/repositories")
    suspend fun getTrendingRepositories(
        @Query("q") query: String = "stars:>100",
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("per_page") perPage: Int = 20
    ): TrendingResponse

    /**
     * 获取指定日期的热门仓库（简化版）
     * @param date 日期参数 (格式: YYYY-MM-DD)
     * @return 热门仓库响应数据
     */
    @GET("search/repositories")
    suspend fun getTrendingRepositories(
        @Query("q") query: String = "created:2023-01-01..2023-12-31",
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("per_page") perPage: Int = 20,
        @Query("date") date: String
    ): TrendingResponse
}