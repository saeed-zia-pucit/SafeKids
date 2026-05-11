package com.safekids.watch.data.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.safekids.watch.data.model.ChildFields
import com.safekids.watch.data.model.ChildSession
import com.safekids.watch.data.model.FirestorePaths
import com.safekids.watch.data.model.WatchCallRequestFields
import com.safekids.watch.data.model.ChildDeviceStatusFields
import com.safekids.watch.data.model.ChildMessageEventFields
import com.safekids.watch.data.model.GeofenceExitEventFields
import com.safekids.watch.data.model.GeofenceZone
import com.safekids.watch.data.model.GeofenceZoneFields
import com.safekids.watch.data.model.GeofenceZoneMapper
import com.safekids.watch.data.model.LocationShareEventFields
import com.safekids.watch.data.model.SosEventFields
import com.safekids.watch.data.model.WatchRemovedEventFields
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChildFirebaseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {

    suspend fun verifyChildId(normalizedChildId: String): Result<ChildSession> {
        return try {
            val snap = firestore.collection(FirestorePaths.CHILDREN)
                .document(normalizedChildId)
                .get()
                .await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("invalid_id"))
            }
            val active = snap.getBoolean(ChildFields.ACTIVE) ?: false
            if (!active) {
                return Result.failure(IllegalStateException("inactive"))
            }
            val parentId = snap.getString(ChildFields.PARENT_ID)?.takeIf { it.isNotBlank() }
                ?: snap.getString(ChildFields.LEGACY_PARENT_UID)?.takeIf { it.isNotBlank() }
            if (parentId.isNullOrBlank()) {
                return Result.failure(IllegalStateException("missing_parent"))
            }
            Result.success(ChildSession(childId = normalizedChildId, parentId = parentId))
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    suspend fun sendSos(
        session: ChildSession,
        lat: Double?,
        lng: Double?,
        clientTimeMs: Long,
    ): Result<String> {
        return try {
            val payload = hashMapOf<String, Any>(
                SosEventFields.CHILD_ID to session.childId,
                SosEventFields.PARENT_ID to session.parentId,
                SosEventFields.CREATED_AT to FieldValue.serverTimestamp(),
                SosEventFields.TYPE to SosEventFields.TYPE_SOS,
                SosEventFields.STATUS to SosEventFields.STATUS_OPEN,
                SosEventFields.SOURCE to SosEventFields.SOURCE_CHILD_APP,
                SosEventFields.CLIENT_EVENT_ID to UUID.randomUUID().toString(),
                SosEventFields.CLIENT_TIME_MS to clientTimeMs,
                SosEventFields.PARENT_READ to false,
            )
            if (lat != null && lng != null) {
                payload[SosEventFields.LAT] = lat
                payload[SosEventFields.LNG] = lng
            }
            val ref = firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.SOS_EVENTS)
                .add(payload)
                .await()
            Result.success(ref.id)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    suspend fun sendLocationShare(
        session: ChildSession,
        lat: Double,
        lng: Double,
        clientTimeMs: Long,
    ): Result<String> {
        return try {
            val payload = hashMapOf<String, Any>(
                LocationShareEventFields.CHILD_ID to session.childId,
                LocationShareEventFields.PARENT_ID to session.parentId,
                LocationShareEventFields.CREATED_AT to FieldValue.serverTimestamp(),
                LocationShareEventFields.TYPE to LocationShareEventFields.TYPE_LOCATION_SHARE,
                LocationShareEventFields.STATUS to LocationShareEventFields.STATUS_OPEN,
                LocationShareEventFields.SOURCE to LocationShareEventFields.SOURCE_CHILD_APP,
                LocationShareEventFields.CLIENT_EVENT_ID to UUID.randomUUID().toString(),
                LocationShareEventFields.CLIENT_TIME_MS to clientTimeMs,
                LocationShareEventFields.LAT to lat,
                LocationShareEventFields.LNG to lng,
                LocationShareEventFields.PARENT_READ to false,
            )
            val ref = firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.LOCATION_EVENTS)
                .add(payload)
                .await()
            Result.success(ref.id)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    suspend fun sendPredefinedMessage(
        session: ChildSession,
        messageKey: String,
        clientTimeMs: Long,
    ): Result<String> {
        return try {
            val payload = hashMapOf<String, Any>(
                ChildMessageEventFields.CHILD_ID to session.childId,
                ChildMessageEventFields.PARENT_ID to session.parentId,
                ChildMessageEventFields.CREATED_AT to FieldValue.serverTimestamp(),
                ChildMessageEventFields.TYPE to ChildMessageEventFields.TYPE_PREDEFINED_MESSAGE,
                ChildMessageEventFields.STATUS to ChildMessageEventFields.STATUS_OPEN,
                ChildMessageEventFields.SOURCE to ChildMessageEventFields.SOURCE_CHILD_APP,
                ChildMessageEventFields.CLIENT_EVENT_ID to UUID.randomUUID().toString(),
                ChildMessageEventFields.CLIENT_TIME_MS to clientTimeMs,
                ChildMessageEventFields.MESSAGE_KEY to messageKey,
                ChildMessageEventFields.PARENT_READ to false,
            )
            val ref = firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.MESSAGE_EVENTS)
                .add(payload)
                .await()
            Result.success(ref.id)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    suspend fun sendWatchRemoved(
        session: ChildSession,
        clientTimeMs: Long,
    ): Result<String> {
        return try {
            val payload = hashMapOf<String, Any>(
                WatchRemovedEventFields.CHILD_ID to session.childId,
                WatchRemovedEventFields.PARENT_ID to session.parentId,
                WatchRemovedEventFields.CREATED_AT to FieldValue.serverTimestamp(),
                WatchRemovedEventFields.TYPE to WatchRemovedEventFields.TYPE_WATCH_REMOVED,
                WatchRemovedEventFields.STATUS to WatchRemovedEventFields.STATUS_OPEN,
                WatchRemovedEventFields.SOURCE to WatchRemovedEventFields.SOURCE_CHILD_APP,
                WatchRemovedEventFields.CLIENT_EVENT_ID to UUID.randomUUID().toString(),
                WatchRemovedEventFields.CLIENT_TIME_MS to clientTimeMs,
                WatchRemovedEventFields.PARENT_READ to false,
            )
            val ref = firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.WATCH_EVENTS)
                .add(payload)
                .await()
            Result.success(ref.id)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    suspend fun updateChildDeviceStatus(
        session: ChildSession,
        batteryPercent: Int,
    ): Result<Unit> {
        return try {
            val payload = hashMapOf<String, Any>(
                ChildDeviceStatusFields.CHILD_ID to session.childId,
                ChildDeviceStatusFields.PARENT_ID to session.parentId,
                ChildDeviceStatusFields.BATTERY_PERCENT to batteryPercent.coerceIn(0, 100),
                ChildDeviceStatusFields.UPDATED_AT to FieldValue.serverTimestamp(),
            )
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.CHILD_DEVICE_STATUS)
                .document(session.childId)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    fun listenGeofenceZonesForChild(parentId: String, childId: String): Flow<List<GeofenceZone>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.GEOFENCES)
            .whereEqualTo(GeofenceZoneFields.CHILD_ID, childId)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                GeofenceZoneMapper.from(doc, parentIdFallback = parentId)
            }.filter { it.active }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun fetchGeofenceZonesForChild(parentId: String, childId: String): List<GeofenceZone> {
        return try {
            val snapshots = firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.GEOFENCES)
                .whereEqualTo(GeofenceZoneFields.CHILD_ID, childId)
                .get()
                .await()
            snapshots.documents.map { doc ->
                GeofenceZoneMapper.from(doc, parentIdFallback = parentId)
            }.filter { it.active }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun sendGeofenceExitEvent(
        session: ChildSession,
        zoneId: String,
        zoneName: String?,
        lat: Double?,
        lng: Double?,
        clientTimeMs: Long,
    ): Result<String> {
        return try {
            val payload = hashMapOf<String, Any>(
                GeofenceExitEventFields.CHILD_ID to session.childId,
                GeofenceExitEventFields.PARENT_ID to session.parentId,
                GeofenceExitEventFields.ZONE_ID to zoneId,
                GeofenceExitEventFields.CREATED_AT to FieldValue.serverTimestamp(),
                GeofenceExitEventFields.TYPE to GeofenceExitEventFields.TYPE_GEOFENCE_EXIT,
                GeofenceExitEventFields.STATUS to GeofenceExitEventFields.STATUS_OPEN,
                GeofenceExitEventFields.SOURCE to GeofenceExitEventFields.SOURCE_CHILD_APP,
                GeofenceExitEventFields.CLIENT_EVENT_ID to UUID.randomUUID().toString(),
                GeofenceExitEventFields.CLIENT_TIME_MS to clientTimeMs,
                GeofenceExitEventFields.PARENT_READ to false,
            )
            if (zoneName != null) {
                payload[GeofenceExitEventFields.ZONE_NAME] = zoneName
            }
            if (lat != null) payload[GeofenceExitEventFields.LAT] = lat
            if (lng != null) payload[GeofenceExitEventFields.LNG] = lng
            val ref = firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.GEOFENCE_EVENTS)
                .add(payload)
                .await()
            Result.success(ref.id)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    suspend fun publishWatchCallRequest(session: ChildSession, callType: String): Result<Unit> {
        return try {
            val payload = hashMapOf<String, Any>(
                WatchCallRequestFields.PARENT_ID to session.parentId,
                WatchCallRequestFields.CHILD_ID to session.childId,
                WatchCallRequestFields.TYPE to callType,
                WatchCallRequestFields.CLIENT_TIME_MS to System.currentTimeMillis(),
            )
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(session.parentId)
                .collection(FirestorePaths.WATCH_CALL_REQUEST_COLL)
                .document(FirestorePaths.WATCH_CALL_REQUEST_DOC_ID)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: FirebaseFirestoreException) {
            Result.failure(Exception(mapFirestoreToCode(e), e))
        } catch (e: Exception) {
            Result.failure(Exception("unknown", e))
        }
    }

    private fun mapFirestoreToCode(e: FirebaseFirestoreException): String =
        when (e.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> "permission_denied"
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            -> "network"
            else -> "unknown"
        }
}
