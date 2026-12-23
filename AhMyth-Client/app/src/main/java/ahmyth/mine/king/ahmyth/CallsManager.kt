package ahmyth.mine.king.ahmyth

import android.database.Cursor
import android.net.Uri
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

object CallsManager {

    fun getCallsLogs(): JSONObject? {
        return try {
            LogUtils.d("CallsManager", "getCallsLogs", "Fetching call logs")
            val calls = JSONObject()
            val list = JSONArray()

            val uri = Uri.parse("content://call_log/calls")
            val context = MainService.getContextOfApplication() ?: return null
            val cursor = context.contentResolver.query(uri, null, null, null, null) ?: return calls.put("callsList", list)

            try {
                while (cursor.moveToNext()) {
                    val call = JSONObject()

                    val number = cursor.getString(cursor.getColumnIndex("number"))
                    val name = cursor.getString(cursor.getColumnIndex("name"))
                    val duration = cursor.getString(cursor.getColumnIndex("duration"))
                    val type = cursor.getString(cursor.getColumnIndex("type")).toIntOrNull() ?: 0

                    call.put("phoneNo", number)
                    call.put("name", name)
                    call.put("duration", duration)
                    call.put("type", type)

                    list.put(call)
                }
            } finally {
                cursor.close()
            }

            calls.put("callsList", list)
            LogUtils.i("CallsManager", "getCallsLogs", "Call logs fetched, ${list.length()} entries")
            calls
        } catch (e: Exception) {
            LogUtils.e("CallsManager", "getCallsLogs", "Error getting call logs", e)
            null
        }
    }
}