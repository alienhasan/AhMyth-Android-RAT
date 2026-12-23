# AhMyth Android Rat
###### Beta Version
It consists of two parts :
* Server side : desktop application based on electron framework (control panel)
* Client side : android application (backdoor)


## Getting Started
### You have two options to install it
#### 1) From source code
###### Prerequisite :
* Electron (to start the app)
* Java (to generate apk backdoor)
* Electron-builder and electron-packer (to build binaries for (OSX,WINDOWS,LINUX))
1. ```git clone https://github.com/alienhasan/AhMyth-Android-RAT.git```
2. ```cd AhMyth-Android-RAT/AhMyth-Server```
3. ```npm install```
4. ```npm start```

#### 2) From binaries
###### Prerequisite :
* Download a binary from https://github.com/alienhasan/AhMyth-Android-RAT/releases
* Java (to generate apk backdoor)

## Screenshots
<p align="center">
  <img src="http://i.imgur.com/HM3uXL6.png" width="600"/>
</p>

---------------------------------------------------------------

<p align="center">
  <img src="http://i.imgur.com/nHTGGHi.png" width="600"/>
</p>

---------------------------------------------------------------

<p align="center">
  <img src="http://i.imgur.com/XVXCHV9.png" width="600"/>
</p>


## Logging and Debugging

A centralized logging system has been implemented across both server (Electron) and client (Android) components. All logs follow a consistent format that includes timestamp, log level, file name, and function name for easy debugging and traceability.

### Where Logs Are Stored

**Server (Electron):**
- **Windows:** `%APPDATA%\AhMyth\logs\ahmyth.log`
- **Linux:** `~/.config/AhMyth/logs/ahmyth.log`
- **macOS:** `~/Library/Logs/AhMyth/ahmyth.log`

**Client (Android):**
- Android Logcat (tag: `AhMyth`)

### How to Enable / Configure Logging

**Server:**
Edit `AhMyth-Server/app/app/assets/js/lib/logger.js` and change the log level:
```js
log.transports.file.level = 'info';  // Options: 'debug', 'info', 'warn', 'error'
log.transports.console.level = 'debug';
```

**Client:**
- Change `LogUtils` calls in the Kotlin/Java source files.
- For release builds, remove or comment out `LogUtils.d(...)` (debug) calls.
- Alternatively, use `Timber` with a `DebugTree` in debug builds only (not currently integrated).

### How to View Application Logs

**Windows:**
```cmd
type "%APPDATA%\AhMyth\logs\ahmyth.log"
```

**Linux / WSL:**
```bash
tail -f ~/.config/AhMyth/logs/ahmyth.log
```

**macOS:**
```bash
tail -f ~/Library/Logs/AhMyth/ahmyth.log
```

**Android (Logcat):**
```bash
adb logcat -s AhMyth
```

### How to View Error Logs Only

**Server:**
```bash
grep "\[error\]" ~/.config/AhMyth/logs/ahmyth.log
# Windows PowerShell:
Select-String "\[error\]" "$env:APPDATA\AhMyth\logs\ahmyth.log"
```

**Android:**
```bash
adb logcat -s AhMyth:E
```

### How to Identify Which File/Function Caused an Error

Every log line includes `[filename] [function]`, so a `grep` or `findstr` for the error message immediately reveals the responsible code location.

**Example server log line:**
```
[2026-12-23 16:30:15] [error] [builder.js] [buildAPK] APK build failed: Missing dependency
```

**Example Android Logcat line:**
```
E/AhMyth: [ConnectionManager] [connectWithRetry] Connection attempt 1 failed: Connection refused
```

### Troubleshooting Common Errors

| Issue | Where to Look |
|-------|---------------|
| APK build failure | Search `builder.js` or `AppCtrl.js` in server logs |
| Connection failure | Search `ConnectionManager` in Logcat |
| Camera not working | Search `CameraManager` in Logcat |
| File download failed | Search `FileManager` in server logs or Logcat |
| SMS/Call/Contacts not loading | Search respective managers in Logcat |
| Location not found | Search `LocManager` in Logcat |
| Microphone recording failed | Search `MicManager` in Logcat |
| Uncaught server exception | Search `CRITICAL` in server logs |

### How to Change the Logging Level

**Server:**
Edit `AhMyth-Server/app/app/assets/js/lib/logger.js`:
```js
log.transports.file.level = 'warn';  // Only warnings and errors
```

**Client:**
Replace `LogUtils.d(...)` calls with `LogUtils.i(...)` or remove debug calls for release builds.

### How to Clear Old Logs Safely

**Server:**
1. Stop the AhMyth application.
2. Delete `ahmyth.log` and `ahmyth.old.log` from the logs directory (see locations above).

**Client (Android):**
```bash
adb logcat -c
```

### Log Format

**Server (file):**
```
[YYYY-MM-DD HH:MM:SS] [level] [process] [filename] [function] message
```

**Client (Logcat):**
```
LEVEL/AhMyth: [filename] [function] message
```

### Log Levels

| Level | Usage |
|-------|-------|
| **DEBUG** | Detailed flow, variable values (disabled in production) |
| **INFO** | Successful operations, lifecycle events, connection status |
| **WARN** | Recoverable issues (e.g., retry, fallback) |
| **ERROR** | Operation failed; includes exception message and stack trace |
| **CRITICAL** | Application-level failure (uncaught exception, startup failure) |

---

###### Created and maintained by: server999