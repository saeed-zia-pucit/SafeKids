package com.safekids.watch.ui.pairing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ChildFirebaseRepository
import com.safekids.watch.data.normalizeChildId
import com.safekids.watch.data.session.ChildSessionStore
import kotlinx.coroutines.launch

class PairingViewModel(
    private val sessionStore: ChildSessionStore,
    private val firebase: ChildFirebaseRepository,
) : ViewModel() {

    var childIdInput by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    /** Shown in error dialog; cleared on dismiss or input change. */
    var errorCode by mutableStateOf<String?>(null)
        private set

    fun onChildIdChange(value: String) {
        childIdInput = value
        errorCode = null
    }

    fun dismissError() {
        errorCode = null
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
            val result = firebase.verifyChildId(id)
            result.fold(
                onSuccess = { session ->
                    sessionStore.saveSession(session)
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

    private fun mapErrorCode(e: Throwable): String {
        val msg = e.message ?: return "unknown"
        return when (msg) {
            "invalid_id", "inactive", "missing_parent", "network", "permission_denied", "unknown" -> msg
            else -> "unknown"
        }
    }

    class Factory(
        private val sessionStore: ChildSessionStore,
        private val firebase: ChildFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PairingViewModel(sessionStore, firebase) as T
        }
    }
}
