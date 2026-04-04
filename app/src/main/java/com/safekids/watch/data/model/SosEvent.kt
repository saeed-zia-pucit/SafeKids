package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class SosEvent(
    val eventId: String,
    val childId: String,
    val parentId: String,
    val createdAtMillis: Long?,
    val clientTimeMs: Long?,
    val lat: Double?,
    val lng: Double?,
    val status: String?,
    val type: String?,
    val parentRead: Boolean,
)

object SosEventMapper {
    fun from(
        snapshot: DocumentSnapshot,
        parentIdFallback: String,
    ): SosEvent {
        val createdAt: Timestamp? = snapshot.getTimestamp(SosEventFields.CREATED_AT)
        val clientTimeMs: Long? = snapshot.getLong(SosEventFields.CLIENT_TIME_MS)
        val childId: String = snapshot.getString(SosEventFields.CHILD_ID) ?: ""
        val parentId: String = snapshot.getString(SosEventFields.PARENT_ID) ?: parentIdFallback
        val lat: Double? = snapshot.getDouble(SosEventFields.LAT)
        val lng: Double? = snapshot.getDouble(SosEventFields.LNG)
        val status: String? = snapshot.getString(SosEventFields.STATUS)
        val type: String? = snapshot.getString(SosEventFields.TYPE)
        val parentRead: Boolean = snapshot.getBoolean(SosEventFields.PARENT_READ) ?: false

        return SosEvent(
            eventId = snapshot.id,
            childId = childId,
            parentId = parentId,
            createdAtMillis = createdAt?.toDate()?.time,
            clientTimeMs = clientTimeMs,
            lat = lat,
            lng = lng,
            status = status,
            type = type,
            parentRead = parentRead,
        )
    }
}

