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

class ParentSosListViewModel(
    private val parentId: String,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var events: List<SosEvent> by mutableStateOf(emptyList())
        private set

    var isLoading: Boolean by mutableStateOf(true)
        private set

    init {
        viewModelScope.launch {
            repo.listenSosEvents(parentId).collect { list ->
                events = list
                isLoading = false
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repo.deleteSosEvent(parentId, eventId)
        }
    }

    class Factory(
        private val parentId: String,
        private val repo: ParentFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentSosListViewModel(parentId, repo) as T
        }
    }
}
