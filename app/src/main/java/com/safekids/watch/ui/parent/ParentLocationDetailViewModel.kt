package com.safekids.watch.ui.parent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.model.LocationShareEvent
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ParentLocationDetailViewModel(
    private val parentId: String,
    private val eventId: String,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var isLoading by mutableStateOf(true)
        private set

    var errorCode by mutableStateOf<String?>(null)
        private set

    var event by mutableStateOf<LocationShareEvent?>(null)
        private set

    init {
        viewModelScope.launch {
            val result = repo.getLocationEvent(parentId, eventId)
            result.fold(
                onSuccess = { loc ->
                    event = loc
                    errorCode = if (loc == null) "not_found" else null
                    isLoading = false
                    if (loc != null && !loc.parentRead) {
                        repo.markLocationRead(parentId, eventId)
                    }
                },
                onFailure = {
                    errorCode = "unknown"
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
            return ParentLocationDetailViewModel(parentId, eventId, repo) as T
        }
    }
}
