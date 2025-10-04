package com.example.githubtrending.data.network

/**
 * 网络请求结果封装类
 * 用于统一处理网络请求的不同状态
 */
sealed class NetworkResult<T> {
    /**
     * 成功状态
     * @param data 返回的数据
     */
    data class Success<T>(val data: T) : NetworkResult<T>()

    /**
     * 错误状态
     * @param exception 异常信息
     * @param message 错误消息
     */
    data class Error<T>(
        val exception: Throwable,
        val message: String = exception.message ?: "Unknown error"
    ) : NetworkResult<T>()

    /**
     * 加载状态
     */
    data class Loading<T>(val loading: Boolean = true) : NetworkResult<T>()

    /**
     * 判断是否为成功状态
     */
    fun isSuccess(): Boolean = this is Success

    /**
     * 判断是否为错误状态
     */
    fun isError(): Boolean = this is Error

    /**
     * 判断是否为加载状态
     */
    fun isLoading(): Boolean = this is Loading

    /**
     * 获取数据，如果不是成功状态则返回null
     */
    fun getDataOrNull(): T? = if (this is Success) data else null

    /**
     * 获取错误信息，如果不是错误状态则返回null
     */
    fun getErrorOrNull(): String? = if (this is Error) message else null
}