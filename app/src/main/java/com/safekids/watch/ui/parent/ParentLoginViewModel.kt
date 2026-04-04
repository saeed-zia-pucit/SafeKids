package com.safekids.watch.ui.parent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.normalizeChildId
import com.safekids.watch.data.session.ParentSession
import com.safekids.watch.data.session.ParentSessionStore
import kotlinx.coroutines.launch

class ParentLoginViewModel(
    private val sessionStore: ParentSessionStore,
    private val repo: ParentFirebaseRepository,
) : ViewModel() {

    var parentIdInput by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorCode by mutableStateOf<String?>(null)
        private set

    fun onParentIdChange(value: String) {
        parentIdInput = value
        errorCode = null
    }

    fun dismissError() {
        errorCode = null
    }

    fun submit(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorCode = null

            val id = parentIdInput.normalizeChildId()
            if (id.isEmpty()) {
                errorCode = "empty"
                isLoading = false
                return@launch
            }

            val result = repo.verifyParentId(id)
            result.fold(
                onSuccess = { ok ->
                    if (!ok) {
                        errorCode = "invalid_parent"
                        isLoading = false
                        return@fold
                    }
                    sessionStore.saveSession(ParentSession(parentId = id))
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

    private fun mapErrorCode(t: Throwable): String =
        when (t.message) {
            "network" -> "network"
            "permission_denied" -> "permission_denied"
            "invalid_parent" -> "invalid_parent"
            else -> "unknown"
        }

    class Factory(
        private val sessionStore: ParentSessionStore,
        private val repo: ParentFirebaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentLoginViewModel(sessionStore, repo) as T
        }
    }
}

