package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class GeofenceZone(
    val zoneId: String,
    val parentId: String,
    val childId: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    /** Radius in meters (min 100 for reliable OS geofencing). */
    val radiusM: Double,
    val active: Boolean,
    val createdAtMillis: Long?,
)

object GeofenceZoneFields {
    const val PARENT_ID = "parentId"
    const val CHILD_ID = "childId"
    const val NAME = "name"
    const val LAT = "lat"
    const val LNG = "lng"
    const val RADIUS_M = "radiusM"
    const val ACTIVE = "active"
    const val CREATED_AT = "createdAt"
}

object GeofenceZoneMapper {
    fun from(snapshot: DocumentSnapshot, parentIdFallback: String): GeofenceZone {
        val createdAt: Timestamp? = snapshot.getTimestamp(GeofenceZoneFields.CREATED_AT)
        return GeofenceZone(
            zoneId = snapshot.id,
            parentId = snapshot.getString(GeofenceZoneFields.PARENT_ID) ?: parentIdFallback,
            childId = snapshot.getString(GeofenceZoneFields.CHILD_ID) ?: "",
            name = snapshot.getString(GeofenceZoneFields.NAME) ?: "",
            lat = snapshot.getDouble(GeofenceZoneFields.LAT) ?: 0.0,
            lng = snapshot.getDouble(GeofenceZoneFields.LNG) ?: 0.0,
            radiusM = snapshot.getDouble(GeofenceZoneFields.RADIUS_M) ?: 100.0,
            active = snapshot.getBoolean(GeofenceZoneFields.ACTIVE) ?: true,
            createdAtMillis = createdAt?.toDate()?.time,
        )
    }
}
