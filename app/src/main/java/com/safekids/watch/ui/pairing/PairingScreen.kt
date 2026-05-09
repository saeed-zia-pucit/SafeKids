package com.safekids.watch.ui.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.isCompactWatch
import com.safekids.watch.ui.theme.watchContentMaxWidth

@Composable
fun PairingScreen(
    childIdInput: String,
    isLoading: Boolean,
    errorCode: String?,
    onChildIdChange: (String) -> Unit,
    onContinue: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorMessage = when (errorCode) {
        "empty" -> stringResource(R.string.pairing_error_empty)
        "invalid_id" -> stringResource(R.string.pairing_error_invalid)
        "inactive" -> stringResource(R.string.pairing_error_inactive)
        "missing_parent" -> stringResource(R.string.pairing_error_missing_parent)
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        "unknown" -> stringResource(R.string.pairing_error_unknown)
        null -> null
        else -> stringResource(R.string.pairing_error_unknown)
    }

    if (errorCode != null && errorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text(stringResource(R.string.error_dialog_title_pairing)) },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("pairing_screen"),
    ) {
        val compactWatch = isCompactWatch(maxWidth)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp, bottom = if (compactWatch) 28.dp else 20.dp)
                .padding(horizontal = if (compactWatch) 20.dp else 16.dp)
                .widthIn(max = watchContentMaxWidth(maxWidth))
                .align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(if (compactWatch) 4.dp else 8.dp, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.pairing_title),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = if (compactWatch) 15.sp else 18.sp),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.pairing_subtitle),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = if (compactWatch) 11.sp else 12.sp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (compactWatch) 3 else 4,
                overflow = TextOverflow.Ellipsis,
            )
            OutlinedTextField(
                value = childIdInput,
                onValueChange = onChildIdChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (compactWatch) 44.dp else 52.dp)
                    .testTag("pairing_child_id_input"),
                singleLine = true,
                enabled = !isLoading,
                label = { Text(stringResource(R.string.pairing_field_label)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onContinue() }),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Button(
                    onClick = onContinue,
                    enabled = !isLoading,
                    modifier = Modifier
                        .widthIn(max = if (compactWatch) 132.dp else 168.dp)
                        .then(WatchLikeMinTouch)
                        .testTag("pairing_continue_button"),
                ) {
                    Text(
                        if (isLoading) stringResource(R.string.pairing_loading)
                        else stringResource(R.string.pairing_continue),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}
