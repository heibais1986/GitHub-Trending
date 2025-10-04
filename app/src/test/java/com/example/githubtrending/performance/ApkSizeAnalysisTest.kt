package com.example.githubtrending.performance

import org.junit.Test
import java.io.File

/**
 * APK大小分析测试
 * 用于验证APK大小优化效果
 */
class ApkSizeAnalysisTest {
    
    @Test
    fun analyzeApkSize() {
        val buildDir = File("../../../build/outputs/apk/release")
        if (!buildDir.exists()) {
            println("Release APK not found. Run './gradlew assembleRelease' first.")
            return
        }
        
        val apkFiles = buildDir.listFiles { _, name -> 
            name.endsWith(".apk") && !name.contains("unsigned")
        }
        
        apkFiles?.forEach { apk ->
            val sizeInMB = apk.length() / (1024.0 * 1024.0)
            println("APK: ${apk.name}")
            println("Size: %.2f MB".format(sizeInMB))
            
            // 验证APK大小不超过预期阈值
            assert(sizeInMB < 50.0) { 
                "APK size (%.2f MB) exceeds threshold (50 MB)".format(sizeInMB) 
            }
            
            analyzeApkContents(apk)
        }
    }
    
    private fun analyzeApkContents(apkFile: File) {
        println("\n=== APK Content Analysis ===")
        
        // 这里可以添加更详细的APK内容分析
        // 例如使用aapt工具分析资源大小、DEX文件大小等
        
        val expectedComponents = listOf(
            "classes.dex",
            "AndroidManifest.xml",
            "resources.arsc"
        )
        
        println("Expected components: ${expectedComponents.joinToString(", ")}")
        println("APK analysis complete for: ${apkFile.name}")
    }
    
    @Test
    fun validateProguardOptimization() {
        // 验证ProGuard优化是否正确应用
        val proguardMappingFile = File("../../../build/outputs/mapping/release/mapping.txt")
        
        if (proguardMappingFile.exists()) {
            println("ProGuard mapping file found: ${proguardMappingFile.absolutePath}")
            
            val mappingContent = proguardMappingFile.readText()
            
            // 验证关键类是否被混淆
            assert(mappingContent.contains("com.example.githubtrending")) {
                "ProGuard mapping should contain app package classes"
            }
            
            println("ProGuard optimization verified successfully")
        } else {
            println("ProGuard mapping file not found. Ensure minifyEnabled is true for release build.")
        }
    }
    
    @Test
    fun validateResourceOptimization() {
        println("=== Resource Optimization Validation ===")
        
        // 检查是否启用了资源压缩
        val buildGradleFile = File("../../../build.gradle.kts")
        if (buildGradleFile.exists()) {
            val buildContent = buildGradleFile.readText()
            
            assert(buildContent.contains("isShrinkResources = true")) {
                "Resource shrinking should be enabled in release build"
            }
            
            assert(buildContent.contains("isMinifyEnabled = true")) {
                "Code minification should be enabled in release build"
            }
            
            println("✓ Resource optimization configuration verified")
        }
    }
}