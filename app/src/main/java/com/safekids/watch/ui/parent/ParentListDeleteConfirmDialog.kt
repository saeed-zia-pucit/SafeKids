package com.safekids.watch.ui.parent

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.safekids.watch.R

@Composable
fun ParentListDeleteConfirmDialog(
    pendingEventId: String?,
    onDismiss: () -> Unit,
    onConfirmDelete: (String) -> Unit,
) {
    val id = pendingEventId ?: return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.parent_list_event_delete_confirm_title)) },
        text = { Text(stringResource(R.string.parent_list_event_delete_confirm_body)) },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmDelete(id)
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.parent_list_event_delete_confirm_yes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.parent_child_delete_confirm_no))
            }
        },
    )
}
