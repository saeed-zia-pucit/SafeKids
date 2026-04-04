package com.safekids.watch.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.safekids.watch.AppGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return
        if (geofencingEvent.hasError()) {
            return
        }
        if (geofencingEvent.geofenceTransition != Geofence.GEOFENCE_TRANSITION_EXIT) {
            return
        }
        val location = geofencingEvent.triggeringLocation
        val lat = location?.latitude
        val lng = location?.longitude
        val clientTimeMs = System.currentTimeMillis()
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val session = AppGraph.sessionStore.readSessionOnce() ?: return@launch
                val firebase = AppGraph.firebase
                for (g in geofencingEvent.triggeringGeofences ?: emptyList()) {
                    val zoneId = g.requestId
                    firebase.sendGeofenceExitEvent(
                        session = session,
                        zoneId = zoneId,
                        zoneName = null,
                        lat = lat,
                        lng = lng,
                        clientTimeMs = clientTimeMs,
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
