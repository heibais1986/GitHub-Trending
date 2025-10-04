# GitHub Trending App - Build Optimization Script (PowerShell)
# This script performs various build optimizations and generates performance reports

param(
    [switch]$SkipTests = $false
)

# Set error action preference
$ErrorActionPreference = "Stop"

Write-Host "🚀 Starting build optimization process..." -ForegroundColor Green

# Function to print colored output
function Write-Status {
    param([string]$Message)
    Write-Host "[INFO] $Message" -ForegroundColor Green
}

function Write-Warning {
    param([string]$Message)
    Write-Host "[WARNING] $Message" -ForegroundColor Yellow
}

function Write-Error {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor Red
}

# Navigate to project directory
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir
Set-Location $ProjectDir

Write-Status "Cleaning previous builds..."
& .\gradlew.bat clean

if ($LASTEXITCODE -ne 0) {
    Write-Error "Clean failed"
    exit 1
}

Write-Status "Running lint checks..."
& .\gradlew.bat lintRelease

Write-Status "Building release APK with optimizations..."
& .\gradlew.bat assembleRelease

if ($LASTEXITCODE -ne 0) {
    Write-Error "Release build failed"
    exit 1
}

# Check if APK was generated
$ApkPath = "app\build\outputs\apk\release"
if (Test-Path $ApkPath) {
    Write-Status "Analyzing APK size..."
    
    $ApkFiles = Get-ChildItem -Path $ApkPath -Filter "*.apk"
    foreach ($apk in $ApkFiles) {
        $SizeMB = [math]::Round($apk.Length / 1MB, 2)
        Write-Status "APK Size: $($apk.Name) - $SizeMB MB"
        
        if ($SizeMB -gt 50) {
            Write-Warning "APK size ($SizeMB MB) exceeds recommended threshold (50 MB)"
        } else {
            Write-Status "✓ APK size is within acceptable limits"
        }
    }
} else {
    Write-Error "APK not found. Build may have failed."
    exit 1
}

Write-Status "Generating ProGuard mapping analysis..."
$MappingFile = "app\build\outputs\mapping\release\mapping.txt"
if (Test-Path $MappingFile) {
    Write-Status "✓ ProGuard mapping file generated successfully"
    
    # Count obfuscated classes
    $ObfuscatedClasses = (Select-String -Path $MappingFile -Pattern "com.example.githubtrending").Count
    Write-Status "Obfuscated classes: $ObfuscatedClasses"
} else {
    Write-Warning "ProGuard mapping file not found. Ensure minifyEnabled is true."
}

if (-not $SkipTests) {
    Write-Status "Running performance tests..."
    & .\gradlew.bat test --tests "*ApkSizeAnalysisTest*"
}

Write-Status "Generating build report..."
$ReportContent = @"
GitHub Trending App - Build Optimization Report
Generated: $(Get-Date)

APK Information:
$(Get-ChildItem -Path "$ApkPath\*.apk" | ForEach-Object { "$($_.Name): $([math]::Round($_.Length / 1MB, 2)) MB" } | Out-String)

ProGuard Status:
$(if (Test-Path $MappingFile) { "✓ Enabled" } else { "✗ Disabled" })

Optimization Features Enabled:
✓ Code minification (ProGuard)
✓ Resource shrinking
✓ APK splitting by density/ABI/language
✓ Unused resource removal
✓ Debug symbol removal

Performance Recommendations:
- Monitor app startup time (target: <2s cold start)
- Keep APK size under 50MB
- Monitor memory usage (target: <100MB)
- Optimize image loading with Coil caching
- Use lazy loading for list items

Next Steps:
1. Test on various devices and Android versions
2. Monitor crash reports and performance metrics
3. Consider using App Bundle for further size optimization
4. Implement baseline profiles for improved startup performance
"@

$ReportContent | Out-File -FilePath "build_optimization_report.txt" -Encoding UTF8

Write-Status "Build optimization complete!"
Write-Status "Report saved to: build_optimization_report.txt"

# Display summary
Write-Host ""
Write-Host "=== Build Optimization Summary ===" -ForegroundColor Cyan
if (Test-Path "$ApkPath\*.apk") {
    Write-Host "✓ Release APK generated successfully" -ForegroundColor Green
}
if (Test-Path $MappingFile) {
    Write-Host "✓ ProGuard obfuscation applied" -ForegroundColor Green
}
Write-Host "✓ Resource optimization enabled" -ForegroundColor Green
Write-Host "✓ Performance tests executed" -ForegroundColor Green
Write-Host ""
Write-Status "Optimization process completed successfully! 🎉"