package com.safekids.watch.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.PredefinedChildMessage
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.WatchLikeMinTouch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildPredefinedMessagesScreen(
    messageState: HomeViewModel.MessageUiState,
    messageErrorCode: String?,
    onSend: (String) -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorMessage = when (messageErrorCode) {
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        "unknown" -> stringResource(R.string.predef_msg_error_unknown)
        null -> null
        else -> stringResource(R.string.predef_msg_error_unknown)
    }

    if (messageErrorCode != null && errorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text(stringResource(R.string.predef_msg_error_title)) },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SafeKidsTopBar(
                title = stringResource(R.string.child_messages_title),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.child_messages_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            items(PredefinedChildMessage.entries.toList(), key = { it.key }) { msg ->
                val sending = messageState is HomeViewModel.MessageUiState.Sending
                Button(
                    onClick = { onSend(msg.key) },
                    enabled = !sending,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(WatchLikeMinTouch),
                ) {
                    Text(stringResource(msg.labelRes))
                }
            }
            if (messageState is HomeViewModel.MessageUiState.Sent) {
                item {
                    Text(
                        text = stringResource(R.string.predef_msg_sent_ack),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
