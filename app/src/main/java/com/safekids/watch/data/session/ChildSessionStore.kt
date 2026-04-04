package com.safekids.watch.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.safekids.watch.data.model.ChildSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "child_session",
)

class ChildSessionStore(
    context: Context,
) {

    private val dataStore = context.applicationContext.sessionDataStore

    private val keyChildId = stringPreferencesKey("child_id")
    private val keyParentId = stringPreferencesKey("parent_id")
    private val legacyKeyParentUid = stringPreferencesKey("parent_uid")

    val session: Flow<ChildSession?> = dataStore.data.map { prefs ->
        val childId = prefs[keyChildId]
        val parentId = prefs[keyParentId]
            ?: prefs[legacyKeyParentUid] // migrate old installs
        if (childId.isNullOrBlank() || parentId.isNullOrBlank()) null
        else ChildSession(childId = childId, parentId = parentId)
    }

    suspend fun readSessionOnce(): ChildSession? = session.first()

    suspend fun saveSession(session: ChildSession) {
        dataStore.edit { prefs ->
            prefs[keyChildId] = session.childId
            prefs[keyParentId] = session.parentId
            prefs.remove(legacyKeyParentUid)
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(keyChildId)
            prefs.remove(keyParentId)
            prefs.remove(legacyKeyParentUid)
        }
    }
}
