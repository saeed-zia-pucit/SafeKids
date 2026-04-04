package com.safekids.watch.data.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.safekids.watch.data.model.ChildDeviceStatus
import com.safekids.watch.data.model.ChildDeviceStatusMapper
import com.safekids.watch.data.model.ChildFields
import com.safekids.watch.data.model.ChildMessageEvent
import com.safekids.watch.data.model.ChildMessageEventFields
import com.safekids.watch.data.model.ChildMessageEventMapper
import com.safekids.watch.data.model.GeofenceExitEvent
import com.safekids.watch.data.model.GeofenceExitEventFields
import com.safekids.watch.data.model.GeofenceExitEventMapper
import com.safekids.watch.data.model.GeofenceZone
import com.safekids.watch.data.model.GeofenceZoneFields
import com.safekids.watch.data.model.GeofenceZoneMapper
import com.safekids.watch.data.model.FirestorePaths
import com.safekids.watch.data.model.LocationShareEvent
import com.safekids.watch.data.model.ParentChildInfo
import com.safekids.watch.data.model.LocationShareEventFields
import com.safekids.watch.data.model.LocationShareEventMapper
import com.safekids.watch.data.model.SosEvent
import com.safekids.watch.data.model.SosEventFields
import com.safekids.watch.data.model.SosEventMapper
import com.safekids.watch.data.model.WatchRemovedEvent
import com.safekids.watch.data.model.WatchRemovedEventFields
import com.safekids.watch.data.model.WatchRemovedEventMapper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ParentFirebaseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {

    suspend fun verifyParentId(parentId: String): Result<Boolean> {
        // New parent should be able to log in immediately and add children.
        // Child docs will be created later via `addChild()`.
        return Result.success(true)
    }

    fun listenSosEvents(parentId: String): Flow<List<SosEvent>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.SOS_EVENTS)
            .orderBy(SosEventFields.CREATED_AT, Query.Direction.DESCENDING)
            .limit(30)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                // Emit empty on errors; UI will keep previous value.
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                SosEventMapper.from(
                    snapshot = doc,
                    parentIdFallback = parentId,
                )
            }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun getSosEvent(parentId: String, eventId: String): Result<SosEvent?> {
        return try {
            val doc = firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.SOS_EVENTS)
                .document(eventId)
                .get()
                .await()
            if (!doc.exists()) Result.success(null)
            else Result.success(SosEventMapper.from(doc, parentIdFallback = parentId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markSosRead(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.SOS_EVENTS)
                .document(eventId)
                .update(SosEventFields.PARENT_READ, true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenLocationEvents(parentId: String): Flow<List<LocationShareEvent>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.LOCATION_EVENTS)
            .orderBy(LocationShareEventFields.CREATED_AT, Query.Direction.DESCENDING)
            .limit(50)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                LocationShareEventMapper.from(
                    snapshot = doc,
                    parentIdFallback = parentId,
                )
            }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun getLocationEvent(parentId: String, eventId: String): Result<LocationShareEvent?> {
        return try {
            val doc = firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.LOCATION_EVENTS)
                .document(eventId)
                .get()
                .await()
            if (!doc.exists()) Result.success(null)
            else Result.success(LocationShareEventMapper.from(doc, parentIdFallback = parentId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markLocationRead(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.LOCATION_EVENTS)
                .document(eventId)
                .update(LocationShareEventFields.PARENT_READ, true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenMessageEvents(parentId: String): Flow<List<ChildMessageEvent>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.MESSAGE_EVENTS)
            .orderBy(ChildMessageEventFields.CREATED_AT, Query.Direction.DESCENDING)
            .limit(50)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                ChildMessageEventMapper.from(doc, parentIdFallback = parentId)
            }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun markMessageRead(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.MESSAGE_EVENTS)
                .document(eventId)
                .update(ChildMessageEventFields.PARENT_READ, true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenWatchEvents(parentId: String): Flow<List<WatchRemovedEvent>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.WATCH_EVENTS)
            .orderBy(WatchRemovedEventFields.CREATED_AT, Query.Direction.DESCENDING)
            .limit(30)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                WatchRemovedEventMapper.from(doc, parentIdFallback = parentId)
            }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun markWatchRead(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.WATCH_EVENTS)
                .document(eventId)
                .update(WatchRemovedEventFields.PARENT_READ, true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteWatchEvent(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.WATCH_EVENTS)
                .document(eventId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenChildDeviceStatus(parentId: String): Flow<Map<String, ChildDeviceStatus>> = callbackFlow {
        val coll = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.CHILD_DEVICE_STATUS)

        val registration = coll.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyMap())
                return@addSnapshotListener
            }
            val map = snapshots.documents.associate { doc ->
                doc.id to ChildDeviceStatusMapper.from(doc, parentIdFallback = parentId)
            }
            trySend(map)
        }

        awaitClose { registration.remove() }
    }

    fun listenGeofenceZones(parentId: String): Flow<List<GeofenceZone>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.GEOFENCES)
            .orderBy(GeofenceZoneFields.CREATED_AT, Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                GeofenceZoneMapper.from(doc, parentIdFallback = parentId)
            }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun addGeofenceZone(
        parentId: String,
        childId: String,
        name: String,
        lat: Double,
        lng: Double,
        radiusM: Double,
    ): Result<String> {
        return try {
            val payload = hashMapOf<String, Any>(
                GeofenceZoneFields.PARENT_ID to parentId,
                GeofenceZoneFields.CHILD_ID to childId,
                GeofenceZoneFields.NAME to name,
                GeofenceZoneFields.LAT to lat,
                GeofenceZoneFields.LNG to lng,
                GeofenceZoneFields.RADIUS_M to radiusM,
                GeofenceZoneFields.ACTIVE to true,
                GeofenceZoneFields.CREATED_AT to FieldValue.serverTimestamp(),
            )
            val ref = firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.GEOFENCES)
                .add(payload)
                .await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGeofenceZone(parentId: String, zoneId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.GEOFENCES)
                .document(zoneId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenGeofenceEvents(parentId: String): Flow<List<GeofenceExitEvent>> = callbackFlow {
        val query = firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.GEOFENCE_EVENTS)
            .orderBy(GeofenceExitEventFields.CREATED_AT, Query.Direction.DESCENDING)
            .limit(50)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                GeofenceExitEventMapper.from(doc, parentIdFallback = parentId)
            }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun markGeofenceEventRead(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.GEOFENCE_EVENTS)
                .document(eventId)
                .update(GeofenceExitEventFields.PARENT_READ, true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGeofenceEvent(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.GEOFENCE_EVENTS)
                .document(eventId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSosEvent(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.SOS_EVENTS)
                .document(eventId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLocationEvent(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.LOCATION_EVENTS)
                .document(eventId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMessageEvent(parentId: String, eventId: String): Result<Unit> {
        return try {
            firestore
                .collection(FirestorePaths.PARENTS)
                .document(parentId)
                .collection(FirestorePaths.MESSAGE_EVENTS)
                .document(eventId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listenChildren(parentId: String): Flow<List<ParentChildInfo>> = callbackFlow {
        val query = firestore.collection(FirestorePaths.CHILDREN)
            .whereEqualTo(ChildFields.PARENT_ID, parentId)

        val registration = query.addSnapshotListener { snapshots, e ->
            if (e != null || snapshots == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshots.documents.map { doc ->
                ParentChildInfo(
                    childId = doc.id,
                    active = doc.getBoolean(ChildFields.ACTIVE) ?: false,
                )
            }.sortedBy { it.childId }
            trySend(items)
        }

        awaitClose { registration.remove() }
    }

    suspend fun deleteChild(childId: String): Result<Unit> {
        return try {
            firestore.collection(FirestorePaths.CHILDREN)
                .document(childId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addChild(parentId: String, childId: String): Result<Unit> {
        return try {
            val now = FieldValue.serverTimestamp()
            firestore.collection(FirestorePaths.CHILDREN)
                .document(childId)
                .set(
                    hashMapOf(
                        ChildFields.PARENT_ID to parentId,
                        ChildFields.ACTIVE to true,
                        ChildFields.CREATED_AT to now,
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

