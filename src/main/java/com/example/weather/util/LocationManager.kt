package com.example.weather.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Utility class for getting device's current location
 */
class LocationManager(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Get the device's current location asynchronously
     * Returns a pair of (latitude, longitude)
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Pair<Double, Double>? {
        // 5 second timeout in case lastLocation never fires
        return withTimeoutOrNull(5_000L) {
            suspendCancellableCoroutine { continuation ->
                fusedLocationClient.lastLocation
                    .addOnCompleteListener { task ->
                        // addOnCompleteListener is ALWAYS called, unlike addOnSuccessListener
                        val location: Location? = if (task.isSuccessful) task.result else null
                        if (location != null) {
                            continuation.resume(Pair(location.latitude, location.longitude))
                        } else {
                            continuation.resume(null)
                        }
                    }
            }
        }
        // Returns null on timeout or no location — caller falls back to default
    }

    /**
     * Get location name from coordinates using reverse geocoding
     * For now, returns a generic location string
     */
    suspend fun getLocationName(latitude: Double, longitude: Double): String {
        return withTimeoutOrNull(3_000L) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // API 33+: use async callback
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            continuation.resume(formatAddress(addresses.firstOrNull()))
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                    formatAddress(addresses?.firstOrNull())
                }
            } catch (e: Exception) {
                null
            }
        } ?: "Current Location"
    }

    private fun formatAddress(address: android.location.Address?): String {
        if (address == null) return "Current Location"
        // Prefer subLocality (neighbourhood) → locality (city) → adminArea (state)
        return address.subLocality?.takeIf { it.isNotBlank() }
            ?: address.locality?.takeIf { it.isNotBlank() }
            ?: address.subAdminArea?.takeIf { it.isNotBlank() }
            ?: address.adminArea?.takeIf { it.isNotBlank() }
            ?: "Current Location"
    }
}
