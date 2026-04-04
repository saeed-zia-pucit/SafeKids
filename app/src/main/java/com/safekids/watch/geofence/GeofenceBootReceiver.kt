package com.safekids.watch.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.safekids.watch.AppGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val session = AppGraph.sessionStore.readSessionOnce() ?: return@launch
                val zones = AppGraph.firebase.fetchGeofenceZonesForChild(
                    session.parentId,
                    session.childId,
                )
                ChildGeofenceRegistrar.sync(appCtx, zones, session)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
