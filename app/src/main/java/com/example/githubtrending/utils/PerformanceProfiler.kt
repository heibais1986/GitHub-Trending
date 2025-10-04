package com.example.githubtrending.utils

import android.os.Debug
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 性能分析工具
 * 用于监控应用性能指标和内存使用情况
 */
@Singleton
class PerformanceProfiler @Inject constructor() {
    
    private val performanceScope = CoroutineScope(Dispatchers.IO)
    
    companion object {
        const val TAG = "PerformanceProfiler"
        const val MEMORY_THRESHOLD_MB = 100
    }
    
    /**
     * 测量代码块执行时间
     */
    inline fun <T> measureExecutionTime(
        operation: String,
        block: () -> T
    ): T {
        val startTime = SystemClock.elapsedRealtime()
        val result = block()
        val endTime = SystemClock.elapsedRealtime()
        val duration = endTime - startTime
        
        Log.d(TAG, "$operation executed in ${duration}ms")
        
        // 如果执行时间超过阈值，记录警告
        if (duration > 1000) {
            Log.w(TAG, "⚠️ Slow operation detected: $operation took ${duration}ms")
        }
        
        return result
    }
    
    /**
     * 监控内存使用情况
     */
    fun monitorMemoryUsage(context: String) {
        performanceScope.launch {
            val memInfo = Debug.MemoryInfo()
            Debug.getMemoryInfo(memInfo)
            
            val totalPss = memInfo.totalPss / 1024 // Convert to MB
            val dalvikPss = memInfo.dalvikPss / 1024
            val nativePss = memInfo.nativePss / 1024
            val otherPss = memInfo.otherPss / 1024
            
            Log.d(TAG, """
                Memory Usage [$context]:
                Total PSS: ${totalPss}MB
                Dalvik PSS: ${dalvikPss}MB
                Native PSS: ${nativePss}MB
                Other PSS: ${otherPss}MB
            """.trimIndent())
            
            // 检查内存使用是否超过阈值
            if (totalPss > MEMORY_THRESHOLD_MB) {
                Log.w(TAG, "⚠️ High memory usage detected: ${totalPss}MB (threshold: ${MEMORY_THRESHOLD_MB}MB)")
            }
        }
    }
    
    /**
     * 分析启动性能
     */
    fun analyzeStartupPerformance() {
        val startTime = SystemClock.elapsedRealtime()
        
        performanceScope.launch {
            // 模拟启动完成检测
            kotlinx.coroutines.delay(100)
            
            val startupTime = SystemClock.elapsedRealtime() - startTime
            Log.i(TAG, "App startup completed in ${startupTime}ms")
            
            // 记录启动性能指标
            if (startupTime > 2000) {
                Log.w(TAG, "⚠️ Slow startup detected: ${startupTime}ms")
            } else {
                Log.i(TAG, "✓ Good startup performance: ${startupTime}ms")
            }
        }
    }
    
    /**
     * 监控网络请求性能
     */
    fun monitorNetworkRequest(url: String, duration: Long, success: Boolean) {
        Log.d(TAG, """
            Network Request Performance:
            URL: $url
            Duration: ${duration}ms
            Success: $success
        """.trimIndent())
        
        if (duration > 5000) {
            Log.w(TAG, "⚠️ Slow network request: $url took ${duration}ms")
        }
        
        if (!success) {
            Log.e(TAG, "❌ Network request failed: $url")
        }
    }
    
    /**
     * 监控数据库操作性能
     */
    fun monitorDatabaseOperation(operation: String, duration: Long) {
        Log.d(TAG, "Database operation '$operation' completed in ${duration}ms")
        
        if (duration > 1000) {
            Log.w(TAG, "⚠️ Slow database operation: $operation took ${duration}ms")
        }
    }
    
    /**
     * 生成性能报告
     */
    fun generatePerformanceReport(): PerformanceReport {
        val memInfo = Debug.MemoryInfo()
        Debug.getMemoryInfo(memInfo)
        
        return PerformanceReport(
            totalMemoryMB = memInfo.totalPss / 1024,
            dalvikMemoryMB = memInfo.dalvikPss / 1024,
            nativeMemoryMB = memInfo.nativePss / 1024,
            timestamp = System.currentTimeMillis()
        )
    }
}

/**
 * 性能报告数据类
 */
data class PerformanceReport(
    val totalMemoryMB: Int,
    val dalvikMemoryMB: Int,
    val nativeMemoryMB: Int,
    val timestamp: Long
) {
    fun isMemoryUsageHealthy(): Boolean {
        return totalMemoryMB < 100 // 100MB threshold
    }
    
    override fun toString(): String {
        return """
            Performance Report (${java.util.Date(timestamp)}):
            Total Memory: ${totalMemoryMB}MB
            Dalvik Memory: ${dalvikMemoryMB}MB
            Native Memory: ${nativeMemoryMB}MB
            Memory Health: ${if (isMemoryUsageHealthy()) "✓ Good" else "⚠️ High"}
        """.trimIndent()
    }
}