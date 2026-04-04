package com.safekids.watch.ui.parent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.model.ChildMessageEvent
import kotlinx.coroutines.launch

class ParentMessageListViewModel(
    private val parentId: String,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var events: List<ChildMessageEvent> by mutableStateOf(emptyList())
        private set

    var isLoading: Boolean by mutableStateOf(true)
        private set

    init {
        viewModelScope.launch {
            repo.listenMessageEvents(parentId).collect { list ->
                events = list
                isLoading = false
            }
        }
    }

    fun markRead(eventId: String) {
        viewModelScope.launch {
            repo.markMessageRead(parentId, eventId)
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repo.deleteMessageEvent(parentId, eventId)
        }
    }

    class Factory(
        private val parentId: String,
        private val repo: ParentFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentMessageListViewModel(parentId, repo) as T
        }
    }
}
