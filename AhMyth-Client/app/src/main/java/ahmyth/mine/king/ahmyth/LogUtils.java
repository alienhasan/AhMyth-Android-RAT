package ahmyth.mine.king.ahmyth;

import android.util.Log;

/**
 * Centralized logging utility for AhMyth client.
 * Provides consistent log format with file and function context.
 * All logs use the "AhMyth" tag for easy filtering in Logcat.
 */
public final class LogUtils {
    private static final String TAG = "AhMyth";

    private LogUtils() {
        // Prevent instantiation
    }

    public static void d(String file, String func, String msg) {
        Log.d(TAG, "[" + file + "] [" + func + "] " + msg);
    }

    public static void i(String file, String func, String msg) {
        Log.i(TAG, "[" + file + "] [" + func + "] " + msg);
    }

    public static void w(String file, String func, String msg) {
        Log.w(TAG, "[" + file + "] [" + func + "] " + msg);
    }

    public static void e(String file, String func, String msg, Throwable tr) {
        Log.e(TAG, "[" + file + "] [" + func + "] " + msg, tr);
    }

    public static void e(String file, String func, String msg) {
        Log.e(TAG, "[" + file + "] [" + func + "] " + msg);
    }

    public static void critical(String file, String func, String msg, Throwable tr) {
        Log.e(TAG, "[CRITICAL] [" + file + "] [" + func + "] " + msg, tr);
    }

    public static void critical(String file, String func, String msg) {
        Log.e(TAG, "[CRITICAL] [" + file + "] [" + func + "] " + msg);
    }
}