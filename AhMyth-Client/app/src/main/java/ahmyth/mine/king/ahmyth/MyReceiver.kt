package ahmyth.mine.king.ahmyth

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class MyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = Intent(context, MainService::class.java)
        context.startService(serviceIntent)
    }
}