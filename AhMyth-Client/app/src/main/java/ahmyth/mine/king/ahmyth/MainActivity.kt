package ahmyth.mine.king.ahmyth

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setContentView(R.layout.activity_main) // Layout would be needed if UI is required

        val serviceIntent = Intent(this, MainService::class.java)
        startService(serviceIntent)
        finish()
    }
}