package ahmyth.mine.king.ahmyth

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder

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
        LogUtils.i("MainService", "onStartCommand", "Service started")
        ConnectionManager.startAsync(this)
        return Service.START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        LogUtils.i("MainService", "onDestroy", "Service stopped")
        contextOfApplication = null
    }
}