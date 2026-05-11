package com.safekids.watch.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.PredefinedChildMessage
import com.safekids.watch.ui.components.HarmainGradientPillButton
import com.safekids.watch.ui.components.HarmainWatchRootBackground
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.HarmainPalette
import com.safekids.watch.ui.theme.isCompactWatch
import com.safekids.watch.ui.theme.watchContentMaxWidth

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

    Box(modifier.fillMaxSize()) {
        HarmainWatchRootBackground(Modifier.fillMaxSize())
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                SafeKidsTopBar(
                    title = stringResource(R.string.child_messages_title),
                    onBack = onBack,
                )
            },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
            val compactWatch = isCompactWatch(maxWidth)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = watchContentMaxWidth(maxWidth))
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.child_messages_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = HarmainPalette.MutedLabel,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
                items(PredefinedChildMessage.entries.toList(), key = { it.key }) { msg ->
                    val sending = messageState is HomeViewModel.MessageUiState.Sending
                    HarmainGradientPillButton(
                        text = stringResource(msg.labelRes),
                        gradient = HarmainPalette.tileGradientMessages(),
                        onClick = { onSend(msg.key) },
                        enabled = !sending,
                        height = 44.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (messageState is HomeViewModel.MessageUiState.Sent) {
                    item {
                        Text(
                            text = stringResource(R.string.predef_msg_sent_ack),
                            style = MaterialTheme.typography.bodySmall,
                            color = HarmainPalette.Cyan,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
        }
    }
}
