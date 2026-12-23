package ahmyth.mine.king.ahmyth

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation

class LocManager(private val context: Context) : LocationListener {

    companion object {
        private const val MIN_DISTANCE_CHANGE_FOR_UPDATES = 10f // 10 meters
        private const val MIN_TIME_BW_UPDATES = 60000L // 1 minute
    }

    private var locationManager: LocationManager? = null
    private var location: Location? = null
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var canGetLocation = false
    private var isGPSEnabled = false
    private var isNetworkEnabled = false

    init {
        getLocation()
    }

    fun canGetLocation(): Boolean = canGetLocation

    fun getLatitude(): Double {
        location?.let { latitude = it.latitude }
        return latitude
    }

    fun getLongitude(): Double {
        location?.let { longitude = it.longitude }
        return longitude
    }

    fun getLocation(): Location? {
        try {
            locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager?

            isGPSEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) ?: false
            isNetworkEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ?: false

            if (!isGPSEnabled && !isNetworkEnabled) {
                canGetLocation = false
                LogUtils.w("LocManager", "getLocation", "No location providers enabled (GPS/Network)")
                return null
            }

            canGetLocation = true

            // Try network first
            if (isNetworkEnabled) {
                locationManager?.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    MIN_TIME_BW_UPDATES,
                    MIN_DISTANCE_CHANGE_FOR_UPDATES,
                    this,
                    Looper.getMainLooper()
                )
                LogUtils.d("LocManager", "getLocation", "Network provider enabled")

                location = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                }
            }

            // Try GPS
            if (isGPSEnabled) {
                if (location == null) {
                    locationManager?.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        MIN_TIME_BW_UPDATES,
                        MIN_DISTANCE_CHANGE_FOR_UPDATES,
                        this,
                        Looper.getMainLooper()
                    )
                    LogUtils.d("LocManager", "getLocation", "GPS provider enabled")

                    location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                    }
                }
            }

        } catch (e: Exception) {
            LogUtils.e("LocManager", "getLocation", "Error getting location", e)
        }

        stopUsingGPS()
        return location
    }

    fun stopUsingGPS() {
        locationManager?.let {
            try {
                it.removeUpdates(this)
            } catch (e: Exception) {
                LogUtils.e("LocManager", "stopUsingGPS", "Error stopping GPS updates", e)
            }
        }
    }

    override fun onLocationChanged(location: Location) {
        this.location = location
        latitude = location.latitude
        longitude = location.longitude
        LogUtils.d("LocManager", "onLocationChanged", "Location updated: $latitude, $longitude")
    }

    override fun onProviderDisabled(provider: String) {}

    override fun onProviderEnabled(provider: String) {}

    override fun onStatusChanged(provider: String, status: Int, extras: android.os.Bundle?) {}
}