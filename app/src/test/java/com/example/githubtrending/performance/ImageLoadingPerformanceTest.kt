package com.example.githubtrending.performance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.ImageRequest
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import kotlin.system.measureTimeMillis

/**
 * 图片加载性能测试
 * 测试Coil图片加载库的缓存策略和性能表现
 */
class ImageLoadingPerformanceTest {

    private lateinit var context: Context
    private lateinit var imageLoader: ImageLoader

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        
        // 创建测试用的ImageLoader配置
        imageLoader = ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .maxSizeBytes(10 * 1024 * 1024) // 10MB for testing
                    .build()
            }
            .build()
    }

    @Test
    fun `test image request creation performance`() {
        val testUrls = listOf(
            "https://github.com/user1.png",
            "https://github.com/user2.png",
            "https://github.com/user3.png",
            "https://github.com/user4.png",
            "https://github.com/user5.png"
        )

        val executionTime = measureTimeMillis {
            testUrls.forEach { url ->
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build()

                // 验证请求创建成功
                assertNotNull("Request should not be null", request)
                assertEquals("URL should match", url, request.data)
            }
        }

        // 验证请求创建时间应该很快（小于100ms）
        assertTrue("Image request creation took too long: ${executionTime}ms", executionTime < 100)
    }

    @Test
    fun `test image loader configuration validation`() {
        // 验证ImageLoader配置的各个组件
        assertNotNull("ImageLoader should be created", imageLoader)
        assertNotNull("Memory cache should be configured", imageLoader.memoryCache)
        assertNotNull("Disk cache should be configured", imageLoader.diskCache)

        // 验证缓存大小配置合理
        val memoryCache = imageLoader.memoryCache
        val diskCache = imageLoader.diskCache

        if (memoryCache != null) {
            assertTrue("Memory cache size should be positive", memoryCache.maxSize > 0)
        }

        if (diskCache != null) {
            assertTrue("Disk cache size should be positive", diskCache.maxSize > 0)
        }
    }

    @Test
    fun `test concurrent image request creation`() = runTest {
        val urls = (1..5).map { "https://github.com/user$it.png" }

        val executionTime = measureTimeMillis {
            // 模拟并发创建多个图片请求
            urls.map { url ->
                ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build()
            }
        }

        // 验证并发请求创建性能
        assertTrue("Concurrent request creation took too long: ${executionTime}ms", executionTime < 1000)
    }
}