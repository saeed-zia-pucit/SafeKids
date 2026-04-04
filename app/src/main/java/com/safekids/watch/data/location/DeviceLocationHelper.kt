package com.safekids.watch.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class DeviceLocationHelper(private val context: Context) {

    /**
     * **Real** coordinates from the device: Google Play services **Fused Location Provider**
     * (GPS, Wi‑Fi, cell — no hardcoded or in-app dummy values).
     *
     * Order: fresh high-accuracy fix → last known location → one-shot updates (for cold GPS / emulator).
     * On emulators, set a location in **Extended Controls → Location**; otherwise results may be null or stale.
     */
    suspend fun getBestLocation(): Pair<Double, Double>? = withContext(Dispatchers.Main) {
        if (!hasLocationPermission()) return@withContext null
        val client = LocationServices.getFusedLocationProviderClient(context)

        runCatching {
            val cts = CancellationTokenSource()
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
        }.getOrNull()?.let { loc ->
            return@withContext loc.latitude to loc.longitude
        }

        runCatching { client.lastLocation.await() }.getOrNull()?.let { loc ->
            return@withContext loc.latitude to loc.longitude
        }

        withTimeoutOrNull(25_000L) {
            requestSingleHighAccuracyUpdate(client)
        }
    }

    private suspend fun requestSingleHighAccuracyUpdate(
        client: FusedLocationProviderClient,
    ): Pair<Double, Double>? = suspendCancellableCoroutine { cont ->
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L,
        )
            .setMinUpdateIntervalMillis(2000L)
            .setMaxUpdates(1)
            .setWaitForAccurateLocation(true)
            .build()

        var finished = false

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                if (finished || !cont.isActive) return
                finished = true
                runCatching { client.removeLocationUpdates(this) }
                cont.resume(loc.latitude to loc.longitude)
            }
        }

        try {
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            if (cont.isActive) cont.resume(null)
            return@suspendCancellableCoroutine
        }

        cont.invokeOnCancellation {
            runCatching { client.removeLocationUpdates(callback) }
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }
}
