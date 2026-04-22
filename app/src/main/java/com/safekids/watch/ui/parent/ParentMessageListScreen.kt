package com.safekids.watch.ui.parent

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.ChildMessageEvent
import com.safekids.watch.data.model.PredefinedChildMessage
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.watchContentMaxWidth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentMessageListScreen(
    events: List<ChildMessageEvent>,
    isLoading: Boolean,
    onRowClick: (String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeFmt = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    ParentListDeleteConfirmDialog(
        pendingEventId = pendingDeleteId,
        onDismiss = { pendingDeleteId = null },
        onConfirmDelete = onDeleteEvent,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SafeKidsTopBar(
                title = stringResource(R.string.parent_message_list_title),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val contentModifier = Modifier
                .fillMaxWidth()
                .widthIn(max = watchContentMaxWidth(maxWidth))
                .align(Alignment.TopCenter)
            when {
                isLoading -> Text(
                    text = stringResource(R.string.parent_loading),
                    modifier = contentModifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                events.isEmpty() -> Text(
                    text = stringResource(R.string.parent_no_messages),
                    modifier = contentModifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                else -> LazyColumn(
                    modifier = contentModifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(events, key = { it.eventId }) { event ->
                        val labelText = when (val def = PredefinedChildMessage.fromKey(event.messageKey)) {
                            null -> event.messageKey
                            else -> stringResource(def.labelRes)
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (!event.parentRead) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(WatchLikeMinTouch)
                                        .clickable { onRowClick(event.eventId) }
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.parent_list_child, event.childId),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = event.createdAtMillis?.let { timeFmt.format(Date(it)) } ?: "—",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (!event.parentRead) {
                                        Text(
                                            text = stringResource(R.string.parent_list_unread),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                                IconButton(onClick = { pendingDeleteId = event.eventId }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.parent_list_event_delete_cd),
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
