package com.example.githubtrending.utils

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.system.measureTimeMillis

/**
 * 性能监控工具类
 * 用于监控应用性能指标，特别是列表滚动和图片加载性能
 */
object PerformanceMonitor {
    const val TAG = "PerformanceMonitor"
    
    /**
     * 测量代码块执行时间
     */
    inline fun <T> measureExecutionTime(
        operation: String,
        block: () -> T
    ): T {
        val result: T
        val executionTime = measureTimeMillis {
            result = block()
        }
        
        Log.d(TAG, "$operation took ${executionTime}ms")
        return result
    }
    
    /**
     * 监控内存使用情况
     */
    fun logMemoryUsage(context: String) {
        val runtime = Runtime.getRuntime()
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        val maxMemory = runtime.maxMemory()
        val availableMemory = maxMemory - usedMemory
        
        Log.d(TAG, """
            Memory Usage - $context:
            Used: ${usedMemory / 1024 / 1024}MB
            Available: ${availableMemory / 1024 / 1024}MB
            Max: ${maxMemory / 1024 / 1024}MB
            Usage: ${(usedMemory * 100 / maxMemory)}%
        """.trimIndent())
    }
    
    /**
     * 性能基准测试
     */
    fun runPerformanceBenchmark(
        testName: String,
        iterations: Int = 100,
        operation: () -> Unit
    ) {
        val times = mutableListOf<Long>()
        
        repeat(iterations) {
            val time = measureTimeMillis {
                operation()
            }
            times.add(time)
        }
        
        val avgTime = times.average()
        val minTime = times.minOrNull() ?: 0
        val maxTime = times.maxOrNull() ?: 0
        
        Log.d(TAG, """
            Performance Benchmark - $testName:
            Iterations: $iterations
            Average: ${avgTime}ms
            Min: ${minTime}ms
            Max: ${maxTime}ms
        """.trimIndent())
    }
}

/**
 * Compose性能监控Hook
 */
@Composable
fun PerformanceMonitoringEffect(
    key: Any?,
    operation: String,
    onPerformanceUpdate: ((Long) -> Unit)? = null
) {
    var startTime by remember { mutableStateOf(0L) }
    
    LaunchedEffect(key) {
        startTime = System.currentTimeMillis()
    }
    
    LaunchedEffect(key) {
        if (startTime > 0) {
            delay(16) // 等待一帧
            val endTime = System.currentTimeMillis()
            val duration = endTime - startTime
            
            Log.d("PerformanceMonitor", "$operation completed in ${duration}ms")
            onPerformanceUpdate?.invoke(duration)
        }
    }
}

/**
 * 列表滚动性能监控
 */
class ListScrollPerformanceTracker {
    private var lastScrollTime = 0L
    private val scrollTimes = mutableListOf<Long>()
    
    fun onScrollStart() {
        lastScrollTime = System.currentTimeMillis()
    }
    
    fun onScrollEnd() {
        if (lastScrollTime > 0) {
            val scrollDuration = System.currentTimeMillis() - lastScrollTime
            scrollTimes.add(scrollDuration)
            
            Log.d("ScrollPerformance", "Scroll took ${scrollDuration}ms")
            
            // 保持最近100次滚动记录
            if (scrollTimes.size > 100) {
                scrollTimes.removeAt(0)
            }
        }
    }
    
    fun getAverageScrollTime(): Double {
        return if (scrollTimes.isNotEmpty()) {
            scrollTimes.average()
        } else {
            0.0
        }
    }
    
    fun logScrollPerformanceStats() {
        if (scrollTimes.isNotEmpty()) {
            val avg = scrollTimes.average()
            val min = scrollTimes.minOrNull() ?: 0
            val max = scrollTimes.maxOrNull() ?: 0
            
            Log.d("ScrollPerformance", """
                Scroll Performance Stats:
                Total scrolls: ${scrollTimes.size}
                Average: ${avg}ms
                Min: ${min}ms
                Max: ${max}ms
            """.trimIndent())
        }
    }
}

/**
 * 图片加载性能监控
 */
class ImageLoadingPerformanceTracker {
    private val loadingTimes = mutableMapOf<String, Long>()
    private val completedLoads = mutableListOf<Pair<String, Long>>()
    
    fun onImageLoadStart(imageUrl: String) {
        loadingTimes[imageUrl] = System.currentTimeMillis()
    }
    
    fun onImageLoadComplete(imageUrl: String, success: Boolean) {
        val startTime = loadingTimes.remove(imageUrl)
        if (startTime != null) {
            val loadTime = System.currentTimeMillis() - startTime
            completedLoads.add(imageUrl to loadTime)
            
            val status = if (success) "SUCCESS" else "FAILED"
            Log.d("ImagePerformance", "Image load $status: $imageUrl in ${loadTime}ms")
            
            // 保持最近50次加载记录
            if (completedLoads.size > 50) {
                completedLoads.removeAt(0)
            }
        }
    }
    
    fun getAverageLoadTime(): Double {
        return if (completedLoads.isNotEmpty()) {
            completedLoads.map { it.second }.average()
        } else {
            0.0
        }
    }
    
    fun logImageLoadingStats() {
        if (completedLoads.isNotEmpty()) {
            val times = completedLoads.map { it.second }
            val avg = times.average()
            val min = times.minOrNull() ?: 0
            val max = times.maxOrNull() ?: 0
            
            Log.d("ImagePerformance", """
                Image Loading Performance Stats:
                Total loads: ${completedLoads.size}
                Average: ${avg}ms
                Min: ${min}ms
                Max: ${max}ms
            """.trimIndent())
        }
    }
}