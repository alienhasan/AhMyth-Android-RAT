# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /home/king/Android/Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# ProGuard rules for AhMyth-Android-RAT

# Keep Socket.IO client classes
-keep class io.socket.** { *; }
-keep class org.json.** { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep our application classes
-keep class ahmyth.mine.king.ahmyth.** { *; }

# Keep AndroidX and support libraries
-keep class androidx.** { *; }
-keep class android.support.** { *; }

# Keep MediaRecorder and location classes
-keep class android.media.MediaRecorder { *; }
-keep class android.location.** { *; }

# Keep Camera classes
-keep class android.hardware.Camera { *; }

# Prevent obfuscation of service and receiver entry points
-keep public class ahmyth.mine.king.ahmyth.MainService
-keep public class ahmyth.mine.king.ahmyth.MyReceiver
-keep public class ahmyth.mine.king.ahmyth.MainActivity

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}