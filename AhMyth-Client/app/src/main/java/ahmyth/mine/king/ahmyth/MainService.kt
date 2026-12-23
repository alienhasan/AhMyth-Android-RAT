package ahmyth.mine.king.ahmyth

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log

class MainService : Service() {

    companion object {
        @Volatile private var contextOfApplication: Context? = null

        fun getContextOfApplication(): Context? {
            return contextOfApplication
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        contextOfApplication = this
        ConnectionManager.startAsync(this)
        return Service.START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        contextOfApplication = null
    }
}