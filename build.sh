#!/bin/bash

# Streamz Mobile App Build Script
# This script helps build and deploy the Android app

echo "🎬 Streamz Mobile App Build Script"
echo "=================================="

# Check if we're in the right directory
if [ ! -f "build.gradle.kts" ]; then
    echo "❌ Error: Please run this script from the mobile/ directory"
    exit 1
fi

# Function to show usage
show_usage() {
    echo "Usage: $0 [command]"
    echo ""
    echo "Commands:"
    echo "  build-debug    Build debug APK"
    echo "  build-release  Build release APK"
    echo "  install        Install debug APK to connected device"
    echo "  clean          Clean build files"
    echo "  help           Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 build-debug"
    echo "  $0 install"
}

# Function to build debug APK
build_debug() {
    echo "🔨 Building debug APK..."
    ./gradlew assembleDebug
    if [ $? -eq 0 ]; then
        echo "✅ Debug APK built successfully!"
        echo "📱 APK location: app/build/outputs/apk/debug/app-debug.apk"
    else
        echo "❌ Build failed!"
        exit 1
    fi
}

# Function to build release APK
build_release() {
    echo "🔨 Building release APK..."
    ./gradlew assembleRelease
    if [ $? -eq 0 ]; then
        echo "✅ Release APK built successfully!"
        echo "📱 APK location: app/build/outputs/apk/release/app-release.apk"
    else
        echo "❌ Build failed!"
        exit 1
    fi
}

# Function to install APK
install_apk() {
    echo "📱 Installing APK to connected device..."
    
    # Check if device is connected
    if ! adb devices | grep -q "device$"; then
        echo "❌ No Android device connected!"
        echo "Please connect your device and enable USB debugging"
        exit 1
    fi
    
    # Install the debug APK
    adb install -r app/build/outputs/apk/debug/app-debug.apk
    if [ $? -eq 0 ]; then
        echo "✅ APK installed successfully!"
        echo "🚀 You can now launch Streamz on your device"
    else
        echo "❌ Installation failed!"
        exit 1
    fi
}

# Function to clean build files
clean_build() {
    echo "🧹 Cleaning build files..."
    ./gradlew clean
    if [ $? -eq 0 ]; then
        echo "✅ Build files cleaned!"
    else
        echo "❌ Clean failed!"
        exit 1
    fi
}

# Main script logic
case "$1" in
    "build-debug")
        build_debug
        ;;
    "build-release")
        build_release
        ;;
    "install")
        install_apk
        ;;
    "clean")
        clean_build
        ;;
    "help"|"-h"|"--help"|"")
        show_usage
        ;;
    *)
        echo "❌ Unknown command: $1"
        echo ""
        show_usage
        exit 1
        ;;
esac
