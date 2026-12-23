package com.sanketra.app.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

sealed interface LocationResult {
    data class Success(val latitude: Double, val longitude: Double, val accuracyMeters: Float) : LocationResult
    data object PermissionDenied : LocationResult
    data object GpsDisabled : LocationResult
    data object TimedOut : LocationResult
    data class Failure(val message: String) : LocationResult
}

class PhoneLocationRepository(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    @Suppress("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult {
        val fine = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return LocationResult.PermissionDenied

        val provider = when {
            fine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return LocationResult.GpsDisabled
        }

        val result = withTimeoutOrNull(20_000L) {
            suspendCancellableCoroutine { continuation ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        manager.removeUpdates(this)
                        if (continuation.isActive) continuation.resume(
                            LocationResult.Success(location.latitude, location.longitude, location.accuracy)
                        )
                    }
                    @Deprecated("Deprecated by Android") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                try {
                    manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                } catch (security: SecurityException) {
                        if (continuation.isActive) continuation.resume(LocationResult.PermissionDenied)
                } catch (error: Exception) {
                        if (continuation.isActive) continuation.resume(LocationResult.Failure(error.localizedMessage ?: "Unable to read phone location"))
                }
            }
        }
        return result ?: LocationResult.TimedOut
    }
}
