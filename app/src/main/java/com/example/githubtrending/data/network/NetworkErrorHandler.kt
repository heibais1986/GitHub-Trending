package com.example.githubtrending.data.network

import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 网络错误处理器
 * 将网络异常转换为用户友好的错误信息
 * 满足需求 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
 */
@Singleton
class NetworkErrorHandler @Inject constructor() {

    /**
     * 处理网络错误，返回用户友好的错误信息
     * @param throwable 网络异常
     * @return 用户友好的错误信息
     */
    fun handleError(throwable: Throwable): String {
        return when (throwable) {
            // 网络连接相关错误 (需求 5.1)
            is UnknownHostException -> "网络连接失败，请检查网络设置"
            is ConnectException -> "网络连接失败，请检查网络设置"
            is SocketTimeoutException -> "请求超时，请稍后重试"
            is IOException -> "网络连接异常，请稍后重试"
            
            // 数据解析错误 (需求 5.2)
            is JsonParseException, is JsonSyntaxException -> "数据格式错误"
            
            // HTTP错误处理
            is HttpException -> {
                when (throwable.code()) {
                    400 -> "请求参数错误"
                    401 -> "未授权访问"
                    403 -> "访问被禁止"
                    404 -> "请求的数据不存在"
                    500 -> "服务器内部错误"
                    502 -> "网关错误"
                    503 -> "服务暂时不可用，请稍后重试" // 需求 5.3
                    else -> "网络请求失败 (${throwable.code()})"
                }
            }
            else -> "未知错误：${throwable.message ?: "请稍后重试"}"
        }
    }

    /**
     * 判断是否为网络连接错误
     * @param throwable 异常
     * @return 是否为网络连接错误
     */
    fun isNetworkError(throwable: Throwable): Boolean {
        return throwable is UnknownHostException || 
               throwable is SocketTimeoutException ||
               (throwable is HttpException && throwable.code() >= 500)
    }

    /**
     * 判断是否为客户端错误
     * @param throwable 异常
     * @return 是否为客户端错误
     */
    fun isClientError(throwable: Throwable): Boolean {
        return throwable is HttpException && throwable.code() in 400..499
    }

    /**
     * 判断是否为服务器错误
     * @param throwable 异常
     * @return 是否为服务器错误
     */
    fun isServerError(throwable: Throwable): Boolean {
        return throwable is HttpException && throwable.code() >= 500
    }

    /**
     * 判断是否为数据解析错误 (需求 5.2)
     * @param throwable 异常
     * @return 是否为数据解析错误
     */
    fun isParsingError(throwable: Throwable): Boolean {
        return throwable is JsonParseException || throwable is JsonSyntaxException
    }

    /**
     * 判断是否为可重试的错误 (需求 3.5)
     * @param throwable 异常
     * @return 是否可以重试
     */
    fun isRetryableError(throwable: Throwable): Boolean {
        return when (throwable) {
            is SocketTimeoutException -> true
            is ConnectException -> true
            is IOException -> true
            is HttpException -> throwable.code() >= 500
            else -> false
        }
    }

    /**
     * 获取错误的严重程度
     * @param throwable 异常
     * @return 错误严重程度
     */
    fun getErrorSeverity(throwable: Throwable): ErrorSeverity {
        return when (throwable) {
            is UnknownHostException, is ConnectException -> ErrorSeverity.CRITICAL
            is SocketTimeoutException -> ErrorSeverity.WARNING
            is JsonParseException, is JsonSyntaxException -> ErrorSeverity.ERROR
            is HttpException -> {
                when (throwable.code()) {
                    in 400..499 -> ErrorSeverity.ERROR
                    in 500..599 -> ErrorSeverity.CRITICAL
                    else -> ErrorSeverity.WARNING
                }
            }
            else -> ErrorSeverity.ERROR
        }
    }

    /**
     * 错误严重程度枚举
     */
    enum class ErrorSeverity {
        WARNING,    // 警告级别，用户可以继续使用
        ERROR,      // 错误级别，需要用户注意
        CRITICAL    // 严重级别，阻止正常使用
    }
}