package com.example.githubtrending.performance

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 应用启动性能测试
 * 测试应用冷启动、热启动和温启动的性能指标
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class AppStartupPerformanceTest {
    
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()
    
    @Test
    fun startup_coldStart() = benchmarkRule.measureRepeated(
        packageName = "com.example.githubtrending",
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.COLD
    ) {
        pressHome()
        startActivityAndWait()
    }
    
    @Test
    fun startup_warmStart() = benchmarkRule.measureRepeated(
        packageName = "com.example.githubtrending",
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.WARM
    ) {
        pressHome()
        startActivityAndWait()
    }
    
    @Test
    fun startup_hotStart() = benchmarkRule.measureRepeated(
        packageName = "com.example.githubtrending",
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.HOT
    ) {
        pressHome()
        startActivityAndWait()
    }
    
    @Test
    fun scrolling_frameMetrics() = benchmarkRule.measureRepeated(
        packageName = "com.example.githubtrending",
        metrics = listOf(FrameTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.COLD,
        compilationMode = CompilationMode.DEFAULT
    ) {
        startActivityAndWait()
        
        // 等待数据加载
        Thread.sleep(2000)
        
        // 执行滚动操作
        repeat(3) {
            device.swipe(
                device.displayWidth / 2,
                device.displayHeight * 3 / 4,
                device.displayWidth / 2,
                device.displayHeight / 4,
                10
            )
            Thread.sleep(1000)
        }
    }
    
    private fun MacrobenchmarkScope.startActivityAndWait() {
        startActivityAndWait {
            it.setPackage("com.example.githubtrending")
            it.setAction("android.intent.action.MAIN")
        }
    }
}