# AhMyth-Android-RAT - Build Instructions

## Overview

This repository has been modernized with the following changes:

1. **Build Configuration Updated**: Gradle 8.2, Android Gradle Plugin 8.2, Kotlin 1.9.22
2. **SDK Versions**: compileSdk 34, targetSdk 34, minSdk 23 (was 11)
3. **Dependencies Modernized**: socket.io-client 2.1.0, AndroidX, JUnit 4.13.2, Espresso 3.5.1
4. **Security**: Removed hardcoded AOSP test keys (testkey.pk8, testkey.x509.pem)
5. **Smali-to-Kotlin Rewrite**: All payload code rewritten in Kotlin
6. **Functional Fixes**: 
   - Fixed launcher activity detection (Issue #315) using xml2js
   - Fixed manifest permission injection with robust XML parsing
   - Added connection heartbeat and reconnection logic
   - Added proper error handling throughout

## Architecture

### AhMyth-Client (New Kotlin Payload)
- Location: `/AhMyth-Client/`
- Package: `ahmyth.mine.king.ahmyth`
- Contains all payload functionality in Kotlin:
  - `MainService.kt` - Foreground service entry point
  - `MyReceiver.kt` - Boot-completed broadcast receiver
  - `IOSocket.kt` - Socket.IO connection management
  - `ConnectionManager.kt` - Connection lifecycle, heartbeat, reconnection
  - `CommandHandler.kt` - Command dispatch
  - `CameraManager.kt` - Camera operations
  - `FileManager.kt` - File system operations
  - `SMSManager.kt` - SMS operations
  - `CallsManager.kt` - Call log operations
  - `ContactsManager.kt` - Contacts operations
  - `LocManager.kt` - Location services
  - `MicManager.kt` - Audio recording
  - `MainActivity.kt` - Launcher activity

### AhMyth-Server (Electron Controller)
- Location: `/AhMyth-Server/app/`
- Updated with xml2js-based manifest parsing
- Fixed binding logic for both BOOT and ACTIVITY methods

## Building

### Prerequisites
- JDK 17+
- Android SDK with API 34
- Node.js 18+ (for Electron server)
- Gradle 8.2+ (wrapper included)

### Build AhMyth-Client (Payload APK)
```bash
cd AhMyth-Client
./gradlew assembleRelease
```
Output: `AhMyth-Client/app/build/outputs/apk/release/app-release.apk`

### Build AhMyth-Server (Electron App)
```bash
cd AhMyth-Server/app
npm install
# Package with electron-builder or run in dev mode
npm start
```

### Server Payload Factory Integration

The server's payload factory needs to be updated to work with the new Kotlin-based client:

**Current (Legacy) Flow:**
1. Decompile target APK with apktool
2. Inject Smali files from `Factory/Ahmyth/smali/`
3. Modify AndroidManifest.xml with string manipulation
4. Recompile and sign

**New (Required) Flow:**
1. Build AhMyth-Client APK with Gradle: `./gradlew assembleRelease`
2. Decompile target APK with apktool
3. Decompile AhMyth-Client APK with apktool
4. Merge `classes.dex` (and `classes2.dex` if multidex) from AhMyth-Client into target
5. Merge AndroidManifest.xml (add service, receiver, permissions)
6. Recompile and sign

**Alternative: Use AhMyth-Client as a Library**
- Add AhMyth-Client as a Gradle module dependency
- Build target app with AhMyth-Client included
- This requires target app source code

## Configuration

### Signing
Create `keystore.properties` in AhMyth-Client root (not committed):
```properties
storeFile=path/to/keystore.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

Add to `.gitignore`:
```
keystore.properties
*.keystore
*.jks
```

### Server IP/Port Configuration
The Kotlin client now reads IP/port at runtime. Configure via:
- SharedPreferences (set on first run)
- Intent extras when starting MainService
- Configuration file in app-specific storage

Default: `http://192.168.8.100:42474` (set in IOSocket.kt)

## Testing

1. Build AhMyth-Client APK
2. Install on test device (API 23+)
3. Start AhMyth-Server
4. Verify connection in server UI
5. Test all commands: camera, microphone, files, SMS, calls, contacts, location

## Known Issues / TODO

1. **Server Factory Update**: The AppCtrl.js Build function still uses legacy Smali injection. Needs rewrite to merge compiled Kotlin APK.
2. **Multidex**: If AhMyth-Client exceeds 64K methods, multidex support needed.
3. **Runtime Permissions**: Android 23+ requires runtime permission requests for dangerous permissions.
4. **Foreground Service**: Android 14+ requires `FOREGROUND_SERVICE` permission and proper notification channel.
5. **Scoped Storage**: Android 10+ requires scoped storage handling for file operations.

## Migration Notes

### From Smali to Kotlin
| Smali File | Kotlin Class |
|------------|--------------|
| ConnectionManager.smali | ConnectionManager.kt |
| IOSocket.smali | IOSocket.kt |
| MainService.smali | MainService.kt |
| MyReceiver.smali | MyReceiver.kt |
| CameraManager.smali | CameraManager.kt |
| FileManager.smali | FileManager.kt |
| SMSManager.smali | SMSManager.kt |
| CallsManager.smali | CallsManager.kt |
| ContactsManager.smali | ContactsManager.kt |
| LocManager.smali | LocManager.kt |
| MicManager.smali | MicManager.kt |
| MainActivity.smali | MainActivity.kt |

### Removed Files
- `Factory/testkey.pk8` - AOSP test key (security risk)
- `Factory/testkey.x509.pem` - AOSP test cert (security risk)
- All `.smali` files under `Factory/Ahmyth/smali/ahmyth/` (replaced by Kotlin)

### Updated Files
- `AhMyth-Client/build.gradle` - Modern Gradle + Kotlin plugin
- `AhMyth-Client/app/build.gradle` - SDK 34, AndroidX, Kotlin, Coroutines, Socket.IO 2.1
- `AhMyth-Server/app/package.json` - Added xml2js dependency
- `AhMyth-Server/app/app/assets/js/controllers/AppCtrl.js` - xml2js manifest parsing, fixed binding
- `AhMyth-Server/app/app/assets/js/Constants.js` - Updated paths, deprecated Smali refs

## License

Same as original repository.