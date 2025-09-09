# Streamz Mobile App Configuration

## Server Configuration

Before building the app, you need to configure the server URL to connect to your web application.

### Step 1: Find Your Server IP

1. **On Windows:**
   ```cmd
   ipconfig
   ```
   Look for "IPv4 Address" (usually starts with 192.168.x.x or 10.x.x.x)

2. **On Mac/Linux:**
   ```bash
   ifconfig
   ```
   Look for "inet" address

### Step 2: Update Server URL

Edit the file: `app/src/main/java/com/streamz/data/StreamRepository.kt`

Find this line:
```kotlin
.baseUrl("http://192.168.1.6:3000/") // Replace with your server IP
```

Replace `192.168.1.6` with your actual server IP address.

### Step 3: Test Connection

Make sure your web app is running and accessible from your mobile device:

1. Start your web app: `npm run dev`
2. Test from mobile browser: `http://YOUR_IP:3000`
3. Build and install the mobile app

## Build Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 35+ (Android 14)
- Java 11 or later

### Build Commands

**Windows:**
```cmd
build.bat build-debug
build.bat install
```

**Mac/Linux:**
```bash
./build.sh build-debug
./build.sh install
```

### Manual Build
```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Install on device
./gradlew installDebug
```

## Android TV Setup

### Enable Developer Options
1. Go to Settings > About
2. Click "Build" 7 times
3. Go back to Settings > Developer Options
4. Enable "USB Debugging"

### Install on Android TV
1. Connect Android TV to same network as your computer
2. Enable ADB over network in Developer Options
3. Connect via ADB: `adb connect TV_IP:5555`
4. Install app: `adb install app-debug.apk`

## Troubleshooting

### Common Issues

1. **"Network error" or "Connection refused"**
   - Check server IP address
   - Ensure web app is running
   - Verify network connectivity

2. **"App not found" on Android TV**
   - Check AndroidManifest.xml has LEANBACK_LAUNCHER
   - Verify Android TV compatibility

3. **Build errors**
   - Clean project: `./gradlew clean`
   - Check Android SDK version
   - Verify all dependencies

4. **Compile SDK errors**
   - Ensure Android SDK 35+ is installed
   - Update Android Studio to latest version
   - Check that all dependencies are compatible

### Debug Mode

Enable debug logging by adding to `build.gradle.kts`:
```kotlin
buildTypes {
    debug {
        isDebuggable = true
        buildConfigField("boolean", "DEBUG_MODE", "true")
    }
}
```

## Network Requirements

- **Same Network**: Mobile device and server must be on same network
- **Port 3000**: Web app must be accessible on port 3000
- **HTTP**: App uses HTTP (not HTTPS) for local development
- **Firewall**: Ensure firewall allows connections on port 3000

## Version Compatibility

### Android Versions
- **Minimum**: Android 8.0 (API 26)
- **Target**: Android 14 (API 35)
- **Compile**: Android 14 (API 35)

### Dependencies
- **Core KTX**: 1.12.0 (compatible with API 35)
- **Lifecycle**: 2.7.0 (compatible with API 35)
- **Activity Compose**: 1.8.2 (compatible with API 35)
- **Compose BOM**: 2024.09.00 (latest stable)

### Build Tools
- **Android Gradle Plugin**: 8.11.1
- **Kotlin**: 2.0.21
- **Gradle**: 8.0+
