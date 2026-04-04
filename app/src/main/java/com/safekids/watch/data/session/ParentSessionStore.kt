package com.safekids.watch.data.session

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.parentDataStore by preferencesDataStore(name = "parent_session")

data class ParentSession(
    val parentId: String,
)

class ParentSessionStore(
    context: Context,
) {

    private val dataStore = context.applicationContext.parentDataStore

    private val keyParentId = stringPreferencesKey("parent_id")

    val session: Flow<ParentSession?> = dataStore.data.map { prefs: Preferences ->
        val parentId = prefs[keyParentId]
        if (parentId.isNullOrBlank()) null else ParentSession(parentId)
    }

    suspend fun saveSession(session: ParentSession) {
        dataStore.edit { prefs ->
            prefs[keyParentId] = session.parentId
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(keyParentId)
        }
    }

    suspend fun readSessionOnce(): ParentSession? = session.first()
}

