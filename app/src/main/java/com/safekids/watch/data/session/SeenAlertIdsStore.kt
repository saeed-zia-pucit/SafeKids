package com.safekids.watch.data.session

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.safekids.watch.data.model.ChildMessageEvent
import com.safekids.watch.data.model.LocationShareEvent
import com.safekids.watch.data.model.SosEvent
import com.safekids.watch.data.model.GeofenceExitEvent
import com.safekids.watch.data.model.WatchRemovedEvent
import kotlinx.coroutines.flow.first

private val Context.seenAlertsDataStore by preferencesDataStore(name = "seen_alerts")

/**
 * Persists which SOS / location event IDs we already know about so new Firestore documents
 * still trigger notifications after [ParentHomeViewModel] is recreated.
 */
class SeenAlertIdsStore(
    context: Context,
) {

    private val ds = context.applicationContext.seenAlertsDataStore

    private fun sosHydratedKey(parentId: String) = booleanPreferencesKey("sos_hydrated_$parentId")
    private fun sosSeenKey(parentId: String) = stringPreferencesKey("sos_seen_$parentId")
    private fun locHydratedKey(parentId: String) = booleanPreferencesKey("loc_hydrated_$parentId")
    private fun locSeenKey(parentId: String) = stringPreferencesKey("loc_seen_$parentId")
    private fun msgHydratedKey(parentId: String) = booleanPreferencesKey("msg_hydrated_$parentId")
    private fun msgSeenKey(parentId: String) = stringPreferencesKey("msg_seen_$parentId")
    private fun watchHydratedKey(parentId: String) = booleanPreferencesKey("watch_hydrated_$parentId")
    private fun watchSeenKey(parentId: String) = stringPreferencesKey("watch_seen_$parentId")
    private fun geofenceHydratedKey(parentId: String) = booleanPreferencesKey("geofence_hydrated_$parentId")
    private fun geofenceSeenKey(parentId: String) = stringPreferencesKey("geofence_seen_$parentId")

    suspend fun processSosSnapshot(
        parentId: String,
        events: List<SosEvent>,
        onNewUnread: (SosEvent) -> Unit,
    ) {
        val prefs: Preferences = ds.data.first()
        val hydrated: Boolean = prefs[sosHydratedKey(parentId)] ?: false
        val seen: Set<String> = parseIds(prefs[sosSeenKey(parentId)])
        val ids: Set<String> = events.map { it.eventId }.toSet()

        if (!hydrated) {
            ds.edit { e ->
                e[sosHydratedKey(parentId)] = true
                e[sosSeenKey(parentId)] = compactIds(ids)
            }
            return
        }

        val newIds = ids - seen
        for (event in events.filter { it.eventId in newIds && !it.parentRead }) {
            onNewUnread(event)
        }
        ds.edit { e ->
            e[sosSeenKey(parentId)] = compactIds(seen + ids)
        }
    }

    suspend fun processLocationSnapshot(
        parentId: String,
        events: List<LocationShareEvent>,
        onNewUnread: (LocationShareEvent) -> Unit,
    ) {
        val prefs: Preferences = ds.data.first()
        val hydrated: Boolean = prefs[locHydratedKey(parentId)] ?: false
        val seen: Set<String> = parseIds(prefs[locSeenKey(parentId)])
        val ids: Set<String> = events.map { it.eventId }.toSet()

        if (!hydrated) {
            ds.edit { e ->
                e[locHydratedKey(parentId)] = true
                e[locSeenKey(parentId)] = compactIds(ids)
            }
            return
        }

        val newIds = ids - seen
        for (event in events.filter { it.eventId in newIds && !it.parentRead }) {
            onNewUnread(event)
        }
        ds.edit { e ->
            e[locSeenKey(parentId)] = compactIds(seen + ids)
        }
    }

    suspend fun processMessageSnapshot(
        parentId: String,
        events: List<ChildMessageEvent>,
        onNewUnread: (ChildMessageEvent) -> Unit,
    ) {
        val prefs: Preferences = ds.data.first()
        val hydrated: Boolean = prefs[msgHydratedKey(parentId)] ?: false
        val seen: Set<String> = parseIds(prefs[msgSeenKey(parentId)])
        val ids: Set<String> = events.map { it.eventId }.toSet()

        if (!hydrated) {
            ds.edit { e ->
                e[msgHydratedKey(parentId)] = true
                e[msgSeenKey(parentId)] = compactIds(ids)
            }
            return
        }

        val newIds = ids - seen
        for (event in events.filter { it.eventId in newIds && !it.parentRead }) {
            onNewUnread(event)
        }
        ds.edit { e ->
            e[msgSeenKey(parentId)] = compactIds(seen + ids)
        }
    }

    suspend fun processWatchSnapshot(
        parentId: String,
        events: List<WatchRemovedEvent>,
        onNewUnread: (WatchRemovedEvent) -> Unit,
    ) {
        val prefs: Preferences = ds.data.first()
        val hydrated: Boolean = prefs[watchHydratedKey(parentId)] ?: false
        val seen: Set<String> = parseIds(prefs[watchSeenKey(parentId)])
        val ids: Set<String> = events.map { it.eventId }.toSet()

        if (!hydrated) {
            ds.edit { e ->
                e[watchHydratedKey(parentId)] = true
                e[watchSeenKey(parentId)] = compactIds(ids)
            }
            return
        }

        val newIds = ids - seen
        for (event in events.filter { it.eventId in newIds && !it.parentRead }) {
            onNewUnread(event)
        }
        ds.edit { e ->
            e[watchSeenKey(parentId)] = compactIds(seen + ids)
        }
    }

    suspend fun processGeofenceSnapshot(
        parentId: String,
        events: List<GeofenceExitEvent>,
        onNewUnread: (GeofenceExitEvent) -> Unit,
    ) {
        val prefs: Preferences = ds.data.first()
        val hydrated: Boolean = prefs[geofenceHydratedKey(parentId)] ?: false
        val seen: Set<String> = parseIds(prefs[geofenceSeenKey(parentId)])
        val ids: Set<String> = events.map { it.eventId }.toSet()

        if (!hydrated) {
            ds.edit { e ->
                e[geofenceHydratedKey(parentId)] = true
                e[geofenceSeenKey(parentId)] = compactIds(ids)
            }
            return
        }

        val newIds = ids - seen
        for (event in events.filter { it.eventId in newIds && !it.parentRead }) {
            onNewUnread(event)
        }
        ds.edit { e ->
            e[geofenceSeenKey(parentId)] = compactIds(seen + ids)
        }
    }

    private fun parseIds(raw: String?): Set<String> =
        raw?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()

    /** Keep last ~400 ids to bound storage. */
    private fun compactIds(ids: Set<String>): String =
        ids.sorted().takeLast(400).joinToString(",")
}
