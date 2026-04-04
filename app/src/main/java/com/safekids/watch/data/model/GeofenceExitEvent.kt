package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class GeofenceExitEvent(
    val eventId: String,
    val parentId: String,
    val childId: String,
    val zoneId: String,
    val zoneName: String?,
    val createdAtMillis: Long?,
    val clientTimeMs: Long?,
    val lat: Double?,
    val lng: Double?,
    val parentRead: Boolean,
    val type: String?,
)

object GeofenceExitEventFields {
    const val PARENT_ID = "parentId"
    const val CHILD_ID = "childId"
    const val ZONE_ID = "zoneId"
    const val ZONE_NAME = "zoneName"
    const val CREATED_AT = "createdAt"
    const val CLIENT_TIME_MS = "clientTimeMs"
    const val LAT = "lat"
    const val LNG = "lng"
    const val PARENT_READ = "parentRead"
    const val TYPE = "type"
    const val STATUS = "status"
    const val SOURCE = "source"
    const val CLIENT_EVENT_ID = "clientEventId"
    const val TYPE_GEOFENCE_EXIT = "geofence_exit"
    const val STATUS_OPEN = "open"
    const val SOURCE_CHILD_APP = "child_app"
}

object GeofenceExitEventMapper {
    fun from(snapshot: DocumentSnapshot, parentIdFallback: String): GeofenceExitEvent {
        val createdAt: Timestamp? = snapshot.getTimestamp(GeofenceExitEventFields.CREATED_AT)
        val clientTimeMs: Long? = snapshot.getLong(GeofenceExitEventFields.CLIENT_TIME_MS)
        return GeofenceExitEvent(
            eventId = snapshot.id,
            parentId = snapshot.getString(GeofenceExitEventFields.PARENT_ID) ?: parentIdFallback,
            childId = snapshot.getString(GeofenceExitEventFields.CHILD_ID) ?: "",
            zoneId = snapshot.getString(GeofenceExitEventFields.ZONE_ID) ?: "",
            zoneName = snapshot.getString(GeofenceExitEventFields.ZONE_NAME),
            createdAtMillis = createdAt?.toDate()?.time,
            clientTimeMs = clientTimeMs,
            lat = snapshot.getDouble(GeofenceExitEventFields.LAT),
            lng = snapshot.getDouble(GeofenceExitEventFields.LNG),
            parentRead = snapshot.getBoolean(GeofenceExitEventFields.PARENT_READ) ?: false,
            type = snapshot.getString(GeofenceExitEventFields.TYPE),
        )
    }
}
