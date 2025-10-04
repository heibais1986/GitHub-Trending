# GitHub Trending App - Optimization Validation Script
# This script validates that all optimization configurations are properly set up

Write-Host "🔍 Validating Android App Optimizations..." -ForegroundColor Green

$ErrorCount = 0
$WarningCount = 0

function Test-Configuration {
    param(
        [string]$FilePath,
        [string]$Pattern,
        [string]$Description,
        [bool]$Required = $true
    )
    
    if (Test-Path $FilePath) {
        $Content = Get-Content $FilePath -Raw
        if ($Content -match $Pattern) {
            Write-Host "✓ $Description" -ForegroundColor Green
            return $true
        } else {
            if ($Required) {
                Write-Host "❌ Missing: $Description" -ForegroundColor Red
                $script:ErrorCount++
            } else {
                Write-Host "⚠️ Optional: $Description" -ForegroundColor Yellow
                $script:WarningCount++
            }
            return $false
        }
    } else {
        Write-Host "❌ File not found: $FilePath" -ForegroundColor Red
        $script:ErrorCount++
        return $false
    }
}

Write-Host "`n=== Build Configuration Validation ===" -ForegroundColor Cyan

# Validate build.gradle.kts optimizations
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "isMinifyEnabled = true" -Description "Code minification enabled"
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "isShrinkResources = true" -Description "Resource shrinking enabled"
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "proguard-android-optimize.txt" -Description "ProGuard optimization enabled"
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "enableSplit = true" -Description "APK splitting enabled"
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "debugSymbolLevel.*NONE" -Description "Debug symbols removed in release"

Write-Host "`n=== ProGuard Rules Validation ===" -ForegroundColor Cyan

# Validate ProGuard rules
Test-Configuration -FilePath "app/proguard-rules.pro" -Pattern "-optimizationpasses" -Description "ProGuard optimization passes configured"
Test-Configuration -FilePath "app/proguard-rules.pro" -Pattern "-assumenosideeffects.*android\.util\.Log" -Description "Log removal configured"
Test-Configuration -FilePath "app/proguard-rules.pro" -Pattern "-keep.*data\.model" -Description "Data model preservation configured"
Test-Configuration -FilePath "app/proguard-rules.pro" -Pattern "-keep.*androidx\.compose" -Description "Compose preservation configured"

Write-Host "`n=== Performance Monitoring Validation ===" -ForegroundColor Cyan

# Validate performance monitoring files
Test-Configuration -FilePath "app/src/main/java/com/example/githubtrending/utils/PerformanceProfiler.kt" -Pattern "class PerformanceProfiler" -Description "Performance profiler implemented"
Test-Configuration -FilePath "app/src/main/java/com/example/githubtrending/utils/PerformanceMonitor.kt" -Pattern "object PerformanceMonitor" -Description "Performance monitor implemented"

Write-Host "`n=== Optimization Scripts Validation ===" -ForegroundColor Cyan

# Validate optimization scripts
Test-Configuration -FilePath "scripts/optimize-build.ps1" -Pattern "assembleRelease" -Description "Build optimization script created"
Test-Configuration -FilePath "app/consumer-rules.pro" -Pattern "-keep" -Description "Consumer ProGuard rules created" -Required $false

Write-Host "`n=== Performance Test Files Validation ===" -ForegroundColor Cyan

# Validate performance test files
Test-Configuration -FilePath "app/src/test/java/com/example/githubtrending/performance/FinalPerformanceValidationTest.kt" -Pattern "FinalPerformanceValidationTest" -Description "Final performance validation test created"
Test-Configuration -FilePath "app/src/test/java/com/example/githubtrending/performance/ApkSizeAnalysisTest.kt" -Pattern "ApkSizeAnalysisTest" -Description "APK size analysis test created"
Test-Configuration -FilePath "app/src/androidTest/java/com/example/githubtrending/performance/AppStartupPerformanceTest.kt" -Pattern "AppStartupPerformanceTest" -Description "App startup performance test created"

Write-Host "`n=== Dependency Optimization Validation ===" -ForegroundColor Cyan

# Validate dependency optimizations
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "compose-bom" -Description "Compose BOM for version management"
Test-Configuration -FilePath "app/build.gradle.kts" -Pattern "excludes.*META-INF" -Description "Unnecessary resources excluded"

Write-Host "`n=== Validation Summary ===" -ForegroundColor Cyan

if ($ErrorCount -eq 0 -and $WarningCount -eq 0) {
    Write-Host "🎉 All optimizations are properly configured!" -ForegroundColor Green
} elseif ($ErrorCount -eq 0) {
    Write-Host "✅ Core optimizations configured. $WarningCount optional items missing." -ForegroundColor Yellow
} else {
    Write-Host "❌ $ErrorCount critical issues found. $WarningCount warnings." -ForegroundColor Red
}

Write-Host "`n=== Performance Targets ===" -ForegroundColor Cyan
Write-Host "• Cold startup time: < 2 seconds" -ForegroundColor White
Write-Host "• APK size: < 50 MB" -ForegroundColor White
Write-Host "• Memory usage: < 100 MB" -ForegroundColor White
Write-Host "• List scrolling: 60 FPS" -ForegroundColor White
Write-Host "• Network requests: < 5 seconds" -ForegroundColor White

Write-Host "`n=== Next Steps ===" -ForegroundColor Cyan
Write-Host "1. Fix any missing launcher icons" -ForegroundColor White
Write-Host "2. Run './gradlew assembleRelease' to build optimized APK" -ForegroundColor White
Write-Host "3. Test on various devices and Android versions" -ForegroundColor White
Write-Host "4. Monitor performance metrics in production" -ForegroundColor White
Write-Host "5. Consider App Bundle for further optimization" -ForegroundColor White

Write-Host "`n✅ Optimization validation complete!" -ForegroundColor Green

exit $ErrorCount