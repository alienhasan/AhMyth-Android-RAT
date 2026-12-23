package ahmyth.mine.king.ahmyth

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.socket.client.IO
import io.socket.client.Socket
import java.net.URISyntaxException

class IOSocket private constructor(context: Context) {

    companion object {
        @Volatile private var instance: IOSocket? = null

        fun getInstance(context: Context): IOSocket {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) {
                        instance = IOSocket(context)
                    }
                }
            }
            return instance!!
        }

        fun resetInstance() {
            instance = null
        }
    }

    private val ioSocket: Socket

    init {
        val opts = IO.Options().apply {
            reconnection = true
            reconnectionDelay = 5000L
            reconnectionDelayMax = 60000L
        }

        val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"

        val url = StringBuilder("http://192.168.8.100:42474?model=")
            .append(Uri.encode(Build.MODEL))
            .append("&manf=")
            .append(Uri.encode(Build.MANUFACTURER))
            .append("&release=")
            .append(Uri.encode(Build.VERSION.RELEASE))
            .append("&id=")
            .append(Uri.encode(deviceId))
            .toString()

        try {
            ioSocket = IO.socket(url, opts)
            LogUtils.i("IOSocket", "init", "Socket initialized with URL: $url")
        } catch (e: URISyntaxException) {
            LogUtils.critical("IOSocket", "init", "Invalid socket URL", e)
            throw RuntimeException("Invalid socket URL", e)
        }
    }

    fun getIoSocket(): Socket = ioSocket

    fun connect() {
        if (!ioSocket.connected()) {
            LogUtils.d("IOSocket", "connect", "Connecting socket...")
            ioSocket.connect()
        }
    }

    fun disconnect() {
        if (ioSocket.connected()) {
            LogUtils.d("IOSocket", "disconnect", "Disconnecting socket...")
            ioSocket.disconnect()
        }
    }
}