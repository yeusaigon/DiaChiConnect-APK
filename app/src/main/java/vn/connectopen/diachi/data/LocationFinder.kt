package vn.connectopen.diachi.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

sealed class LocationAttempt {
    data class Success(val latitude: Double, val longitude: Double) : LocationAttempt()
    data object ProviderDisabled : LocationAttempt()
    data object Unavailable : LocationAttempt()
}

/**
 * Pure Android OS LocationManager helper (zero Google Play Services dependencies).
 * Requests a single coordinate only when explicitly invoked by the user.
 */
object LocationFinder {

    @SuppressLint("MissingPermission")
    suspend fun fetchOneShotCoordinate(context: Context): LocationAttempt {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return LocationAttempt.Unavailable

        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !netEnabled) {
            // Check passive/last-known only if recent (< 15 minutes) before telling user GPS is off
            val recent = bestLastKnownLocation(lm, maxAgeMs = 15 * 60_000L)
            return if (recent != null) {
                LocationAttempt.Success(recent.latitude, recent.longitude)
            } else {
                LocationAttempt.ProviderDisabled
            }
        }

        // Always attempt a fresh coordinate first so user gets exact current ward (not stale cache)
        val primaryProvider = when {
            gpsEnabled -> LocationManager.GPS_PROVIDER
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                lm.allProviders.contains(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
            else -> LocationManager.NETWORK_PROVIDER
        }

        val fresh = withTimeoutOrNull(4_500L) {
            requestSingleLocation(lm, primaryProvider)
        } ?: if (netEnabled && primaryProvider != LocationManager.NETWORK_PROVIDER) {
            withTimeoutOrNull(4_000L) {
                requestSingleLocation(lm, LocationManager.NETWORK_PROVIDER)
            }
        } else {
            null
        }
        if (fresh != null) {
            return LocationAttempt.Success(fresh.latitude, fresh.longitude)
        }

        // Fallback to any available last known location if live lock timed out
        val anyLast = bestLastKnownLocation(lm, maxAgeMs = Long.MAX_VALUE)
        return if (anyLast != null) {
            LocationAttempt.Success(anyLast.latitude, anyLast.longitude)
        } else {
            LocationAttempt.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private fun bestLastKnownLocation(lm: LocationManager, maxAgeMs: Long): Location? {
        val now = System.currentTimeMillis()
        val providers = listOfNotNull(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null
        )
        return providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.filter { loc ->
            maxAgeMs == Long.MAX_VALUE || (now - loc.time) <= maxAgeMs
        }.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(lm: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine { cont ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(provider, signal, Runnable::run) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        if (cont.isActive) cont.resume(location)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(p: String?, status: Int, extras: android.os.Bundle?) {}
                    override fun onProviderEnabled(p: String) {}
                    override fun onProviderDisabled(p: String) {}
                }
                cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                runCatching {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
}
