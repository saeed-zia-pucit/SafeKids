package com.safekids.watch.ui.parent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.model.ParentChildInfo
import com.safekids.watch.data.normalizeChildId
import kotlinx.coroutines.launch

class AddChildViewModel(
    private val parentId: String,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var children: List<ParentChildInfo> by mutableStateOf(emptyList())
        private set

    var childIdInput by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isDeletingId: String? by mutableStateOf(null)
        private set

    var errorCode by mutableStateOf<String?>(null)
        private set

    var deleteErrorCode by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            repo.listenChildren(parentId).collect { list ->
                children = list
            }
        }
    }

    fun onChildIdChange(value: String) {
        childIdInput = value
        errorCode = null
    }

    fun dismissError() {
        errorCode = null
    }

    fun dismissDeleteError() {
        deleteErrorCode = null
    }

    fun submit(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorCode = null

            val id = childIdInput.normalizeChildId()
            if (id.isEmpty()) {
                errorCode = "empty"
                isLoading = false
                return@launch
            }

            val result = repo.addChild(parentId = parentId, childId = id)
            result.fold(
                onSuccess = {
                    childIdInput = ""
                    isLoading = false
                    onSuccess()
                },
                onFailure = { e ->
                    errorCode = mapErrorCode(e)
                    isLoading = false
                },
            )
        }
    }

    fun deleteChild(childId: String, onFinished: (Boolean) -> Unit) {
        viewModelScope.launch {
            isDeletingId = childId
            deleteErrorCode = null
            val result = repo.deleteChild(childId)
            result.fold(
                onSuccess = {
                    isDeletingId = null
                    onFinished(true)
                },
                onFailure = {
                    deleteErrorCode = "unknown"
                    isDeletingId = null
                    onFinished(false)
                },
            )
        }
    }

    private fun mapErrorCode(t: Throwable): String =
        when (t.message) {
            "network" -> "network"
            "permission_denied" -> "permission_denied"
            else -> "unknown"
        }

    class Factory(
        private val parentId: String,
        private val repo: ParentFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddChildViewModel(parentId, repo) as T
        }
    }
}
