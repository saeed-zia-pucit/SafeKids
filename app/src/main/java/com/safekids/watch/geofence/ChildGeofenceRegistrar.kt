package com.safekids.watch.geofence

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.safekids.watch.data.model.ChildSession
import com.safekids.watch.data.model.GeofenceZone

/**
 * Registers [Geofence] regions with Play services; [GeofenceBroadcastReceiver] receives EXIT transitions.
 */
object ChildGeofenceRegistrar {

    private const val MIN_RADIUS_M = 100f
    private const val MAX_RADIUS_M = 5000f
    private const val PI_REQUEST_CODE = 9401

    fun geofencePendingIntent(context: Context): PendingIntent {
        val app = context.applicationContext
        val intent = Intent(app, GeofenceBroadcastReceiver::class.java)
        return PendingIntent.getBroadcast(
            app,
            PI_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun sync(context: Context, zones: List<GeofenceZone>, session: ChildSession) {
        val app = context.applicationContext
        val client = LocationServices.getGeofencingClient(app)
        val pi = geofencePendingIntent(app)
        val active = zones.filter { it.active && it.childId == session.childId }
        if (active.isEmpty()) {
            client.removeGeofences(pi)
            return
        }
        val geofences = active.map { zone ->
            val radius = zone.radiusM.toFloat().coerceIn(MIN_RADIUS_M, MAX_RADIUS_M)
            Geofence.Builder()
                .setRequestId(zone.zoneId)
                .setCircularRegion(zone.lat, zone.lng, radius)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
                .build()
        }
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(0)
            .addGeofences(geofences)
            .build()
        client.removeGeofences(pi).addOnCompleteListener {
            client.addGeofences(request, pi)
        }
    }

    fun removeAll(context: Context) {
        val app = context.applicationContext
        LocationServices.getGeofencingClient(app).removeGeofences(geofencePendingIntent(app))
    }
}
