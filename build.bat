@echo off
REM Streamz Mobile App Build Script for Windows
REM This script helps build and deploy the Android app

echo 🎬 Streamz Mobile App Build Script
echo ==================================

REM Check if we're in the right directory
if not exist "build.gradle.kts" (
    echo ❌ Error: Please run this script from the mobile/ directory
    exit /b 1
)

if "%1"=="build-debug" goto build_debug
if "%1"=="build-release" goto build_release
if "%1"=="install" goto install
if "%1"=="clean" goto clean
if "%1"=="help" goto help
if "%1"=="" goto help
goto unknown

:build_debug
echo 🔨 Building debug APK...
call gradlew.bat assembleDebug
if %errorlevel% equ 0 (
    echo ✅ Debug APK built successfully!
    echo 📱 APK location: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ❌ Build failed!
    exit /b 1
)
goto end

:build_release
echo 🔨 Building release APK...
call gradlew.bat assembleRelease
if %errorlevel% equ 0 (
    echo ✅ Release APK built successfully!
    echo 📱 APK location: app\build\outputs\apk\release\app-release.apk
) else (
    echo ❌ Build failed!
    exit /b 1
)
goto end

:install
echo 📱 Installing APK to connected device...

REM Check if device is connected
adb devices | findstr "device$" >nul
if %errorlevel% neq 0 (
    echo ❌ No Android device connected!
    echo Please connect your device and enable USB debugging
    exit /b 1
)

REM Install the debug APK
adb install -r app\build\outputs\apk\debug\app-debug.apk
if %errorlevel% equ 0 (
    echo ✅ APK installed successfully!
    echo 🚀 You can now launch Streamz on your device
) else (
    echo ❌ Installation failed!
    exit /b 1
)
goto end

:clean
echo 🧹 Cleaning build files...
call gradlew.bat clean
if %errorlevel% equ 0 (
    echo ✅ Build files cleaned!
) else (
    echo ❌ Clean failed!
    exit /b 1
)
goto end

:help
echo Usage: %0 [command]
echo.
echo Commands:
echo   build-debug    Build debug APK
echo   build-release  Build release APK
echo   install        Install debug APK to connected device
echo   clean          Clean build files
echo   help           Show this help message
echo.
echo Examples:
echo   %0 build-debug
echo   %0 install
goto end

:unknown
echo ❌ Unknown command: %1
echo.
goto help

:end
