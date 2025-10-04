package com.example.githubtrending.data.network

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GitHub API认证拦截器
 * 为请求添加GitHub API Token（如果配置了的话）
 */
@Singleton
class AuthInterceptor @Inject constructor() : Interceptor {

    companion object {
        private const val GITHUB_TOKEN_HEADER = "Authorization"
        private const val TOKEN_PREFIX = "token "
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // 从系统属性获取GitHub Token
        val githubToken = getGitHubToken()

        if (githubToken.isNotBlank()) {
            // 添加认证头
            requestBuilder.addHeader(GITHUB_TOKEN_HEADER, TOKEN_PREFIX + githubToken)
        }

        return chain.proceed(requestBuilder.build())
    }

    /**
     * 获取GitHub Token
     * 优先级：环境变量 > 系统属性 > gradle.properties
     */
    private fun getGitHubToken(): String {
        return System.getProperty("GITHUB_API_TOKEN")
            ?: System.getenv("GITHUB_API_TOKEN")
            ?: "" // 返回空字符串表示不使用认证
    }
}