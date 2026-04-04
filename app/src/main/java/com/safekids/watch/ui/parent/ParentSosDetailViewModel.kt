package com.safekids.watch.ui.parent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.model.SosEvent
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ParentSosDetailViewModel(
    private val parentId: String,
    private val eventId: String,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var isLoading by mutableStateOf(true)
        private set

    var errorCode by mutableStateOf<String?>(null)
        private set

    var event by mutableStateOf<SosEvent?>(null)
        private set

    init {
        viewModelScope.launch {
            val result = repo.getSosEvent(parentId, eventId)
            result.fold(
                onSuccess = { sos ->
                    event = sos
                    errorCode = if (sos == null) "not_found" else null
                    isLoading = false
                    if (sos != null && !sos.parentRead) {
                        repo.markSosRead(parentId, eventId)
                    }
                },
                onFailure = { e ->
                    errorCode = when (e.message) {
                        "permission_denied" -> "permission_denied"
                        "network" -> "network"
                        else -> "unknown"
                    }
                    isLoading = false
                },
            )
        }
    }

    fun formatTime(millis: Long?): String {
        if (millis == null) return "—"
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    class Factory(
        private val parentId: String,
        private val eventId: String,
        private val repo: ParentFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentSosDetailViewModel(parentId, eventId, repo) as T
        }
    }
}

