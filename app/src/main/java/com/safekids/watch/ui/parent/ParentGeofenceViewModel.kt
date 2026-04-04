package com.safekids.watch.ui.parent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.model.GeofenceExitEvent
import com.safekids.watch.data.model.GeofenceZone
import com.safekids.watch.data.model.ParentChildInfo
import kotlinx.coroutines.launch
import java.util.Locale

class ParentGeofenceViewModel(
    private val parentId: String,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var zones: List<GeofenceZone> by mutableStateOf(emptyList())
        private set

    var events: List<GeofenceExitEvent> by mutableStateOf(emptyList())
        private set

    var children: List<ParentChildInfo> by mutableStateOf(emptyList())
        private set

    var isLoading: Boolean by mutableStateOf(true)
        private set

    var addError: String? by mutableStateOf(null)
        private set

    var showAddZoneDialog: Boolean by mutableStateOf(false)
        private set

    var addZoneChildId: String by mutableStateOf("")
        private set

    var addZoneName: String by mutableStateOf("")
        private set

    var addZoneLatText: String by mutableStateOf("")
        private set

    var addZoneLngText: String by mutableStateOf("")
        private set

    var addZoneRadiusText: String by mutableStateOf("200")
        private set

    init {
        viewModelScope.launch {
            repo.listenChildren(parentId).collect { list ->
                children = list
                if (addZoneChildId.isBlank() && list.isNotEmpty()) {
                    addZoneChildId = list.first().childId
                }
            }
        }
        viewModelScope.launch {
            repo.listenGeofenceZones(parentId).collect { list ->
                zones = list
                isLoading = false
            }
        }
        viewModelScope.launch {
            repo.listenGeofenceEvents(parentId).collect { list ->
                events = list
            }
        }
    }

    fun openAddZoneDialog() {
        addError = null
        if (addZoneChildId.isBlank() && children.isNotEmpty()) {
            addZoneChildId = children.first().childId
        }
        showAddZoneDialog = true
    }

    fun dismissAddZoneDialog() {
        showAddZoneDialog = false
    }

    fun updateAddZoneChildId(value: String) {
        addZoneChildId = value
    }

    fun updateAddZoneName(value: String) {
        addZoneName = value
    }

    fun updateAddZoneLatText(value: String) {
        addZoneLatText = value
    }

    fun updateAddZoneLngText(value: String) {
        addZoneLngText = value
    }

    fun updateAddZoneRadiusText(value: String) {
        addZoneRadiusText = value
    }

    fun applyMapLocation(lat: Double, lng: Double) {
        addZoneLatText = String.format(Locale.US, "%.6f", lat)
        addZoneLngText = String.format(Locale.US, "%.6f", lng)
    }

    fun submitAddZoneFromForm() {
        val lat = addZoneLatText.toDoubleOrNull() ?: return
        val lng = addZoneLngText.toDoubleOrNull() ?: return
        val r = (addZoneRadiusText.toDoubleOrNull() ?: 200.0).coerceIn(100.0, 5000.0)
        if (addZoneChildId.isBlank()) return
        viewModelScope.launch {
            addError = null
            val result = repo.addGeofenceZone(
                parentId = parentId,
                childId = addZoneChildId.trim(),
                name = addZoneName.trim(),
                lat = lat,
                lng = lng,
                radiusM = r,
            )
            result.fold(
                onSuccess = {
                    dismissAddZoneDialog()
                    addZoneName = ""
                    addZoneLatText = ""
                    addZoneLngText = ""
                    addZoneRadiusText = "200"
                },
                onFailure = { addError = "unknown" },
            )
        }
    }

    fun dismissAddError() {
        addError = null
    }

    fun deleteZone(zoneId: String) {
        viewModelScope.launch {
            repo.deleteGeofenceZone(parentId, zoneId)
        }
    }

    fun markEventRead(eventId: String) {
        viewModelScope.launch {
            repo.markGeofenceEventRead(parentId, eventId)
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repo.deleteGeofenceEvent(parentId, eventId)
        }
    }

    class Factory(
        private val parentId: String,
        private val repo: ParentFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentGeofenceViewModel(parentId, repo) as T
        }
    }
}
