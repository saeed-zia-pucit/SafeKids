package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class LocationShareEvent(
    val eventId: String,
    val childId: String,
    val parentId: String,
    val createdAtMillis: Long?,
    val clientTimeMs: Long?,
    val lat: Double?,
    val lng: Double?,
    val parentRead: Boolean,
)

object LocationShareEventFields {
    const val CHILD_ID = "childId"
    const val PARENT_ID = "parentId"
    const val LAT = "lat"
    const val LNG = "lng"
    const val CLIENT_TIME_MS = "clientTimeMs"
    const val CREATED_AT = "createdAt"
    const val TYPE = "type"
    const val STATUS = "status"
    const val SOURCE = "source"
    const val CLIENT_EVENT_ID = "clientEventId"
    const val PARENT_READ = "parentRead"
    const val TYPE_LOCATION_SHARE = "location_share"
    const val STATUS_OPEN = "open"
    const val SOURCE_CHILD_APP = "child_app"
}

object LocationShareEventMapper {
    fun from(
        snapshot: DocumentSnapshot,
        parentIdFallback: String,
    ): LocationShareEvent {
        val createdAt: Timestamp? = snapshot.getTimestamp(LocationShareEventFields.CREATED_AT)
        val clientTimeMs: Long? = snapshot.getLong(LocationShareEventFields.CLIENT_TIME_MS)
        val childId: String = snapshot.getString(LocationShareEventFields.CHILD_ID) ?: ""
        val parentId: String = snapshot.getString(LocationShareEventFields.PARENT_ID) ?: parentIdFallback
        val lat: Double? = snapshot.getDouble(LocationShareEventFields.LAT)
        val lng: Double? = snapshot.getDouble(LocationShareEventFields.LNG)
        val parentRead: Boolean = snapshot.getBoolean(LocationShareEventFields.PARENT_READ) ?: false

        return LocationShareEvent(
            eventId = snapshot.id,
            childId = childId,
            parentId = parentId,
            createdAtMillis = createdAt?.toDate()?.time,
            clientTimeMs = clientTimeMs,
            lat = lat,
            lng = lng,
            parentRead = parentRead,
        )
    }
}
