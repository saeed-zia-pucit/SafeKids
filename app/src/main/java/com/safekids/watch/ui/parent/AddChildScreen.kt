package com.safekids.watch.ui.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.ParentChildInfo
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.watchContentMaxWidth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddChildScreen(
    children: List<ParentChildInfo>,
    childIdInput: String,
    isLoading: Boolean,
    isDeletingId: String?,
    errorCode: String?,
    deleteErrorCode: String?,
    onChildIdChange: (String) -> Unit,
    onSubmitAdd: () -> Unit,
    onDismissError: () -> Unit,
    onDismissDeleteError: () -> Unit,
    onDeleteChild: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorMessage = when (errorCode) {
        "empty" -> stringResource(R.string.parent_child_error_empty)
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        null -> null
        else -> stringResource(R.string.parent_child_error_unknown)
    }

    var childToDelete by remember { mutableStateOf<String?>(null) }
    var showAddForm by remember { mutableStateOf(false) }

    if (errorCode != null && errorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text(stringResource(R.string.parent_child_dialog_title)) },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    if (deleteErrorCode != null) {
        AlertDialog(
            onDismissRequest = onDismissDeleteError,
            title = { Text(stringResource(R.string.parent_child_delete_error_title)) },
            text = { Text(stringResource(R.string.parent_child_delete_error_body)) },
            confirmButton = {
                TextButton(onClick = onDismissDeleteError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    childToDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { childToDelete = null },
            title = { Text(stringResource(R.string.parent_child_delete_confirm_title)) },
            text = { Text(stringResource(R.string.parent_child_delete_confirm_body, id)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteChild(id)
                        childToDelete = null
                    },
                ) {
                    Text(stringResource(R.string.parent_child_delete_confirm_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { childToDelete = null }) {
                    Text(stringResource(R.string.parent_child_delete_confirm_no))
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SafeKidsTopBar(
                title = stringResource(R.string.parent_children_title),
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddForm = !showAddForm },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                    )
                },
                text = { Text(stringResource(R.string.parent_add_new_child_fab)) },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = watchContentMaxWidth(maxWidth))
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.parent_children_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (children.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.parent_no_children_yet),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                } else {
                    items(children, key = { it.childId }) { row ->
                        ChildRowCard(
                            row = row,
                            busy = isDeletingId == row.childId,
                            onDeleteClick = { childToDelete = row.childId },
                        )
                    }
                }

                if (showAddForm) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.parent_add_child_title),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                OutlinedTextField(
                                    value = childIdInput,
                                    onValueChange = onChildIdChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    enabled = !isLoading,
                                    label = { Text(stringResource(R.string.child_id_label)) },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { onSubmitAdd() }),
                                )
                                TextButton(
                                    onClick = onSubmitAdd,
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(WatchLikeMinTouch),
                                ) {
                                    Text(
                                        if (isLoading) {
                                            stringResource(R.string.parent_child_adding)
                                        } else {
                                            stringResource(R.string.parent_child_add)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildRowCard(
    row: ParentChildInfo,
    busy: Boolean,
    onDeleteClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.childId,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = if (row.active) {
                            stringResource(R.string.parent_child_status_active)
                        } else {
                            stringResource(R.string.parent_child_status_inactive)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    enabled = !busy,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.parent_child_delete_cd),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
