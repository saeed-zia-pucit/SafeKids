package com.safekids.watch.ui.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.watchContentMaxWidth

@Composable
fun ParentLoginScreen(
    parentIdInput: String,
    isLoading: Boolean,
    errorCode: String?,
    onParentIdChange: (String) -> Unit,
    onContinue: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorMessage = when (errorCode) {
        "empty" -> stringResource(R.string.parent_error_empty)
        "invalid_parent" -> stringResource(R.string.parent_error_invalid)
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        null -> null
        else -> stringResource(R.string.parent_error_unknown)
    }

    if (errorCode != null && errorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text(stringResource(R.string.error_dialog_title_parent)) },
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
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = watchContentMaxWidth(maxWidth))
                .align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.parent_login_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.parent_login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = parentIdInput,
                onValueChange = onParentIdChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading,
                label = { Text(stringResource(R.string.parent_id_label)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onContinue() }),
            )
            Button(
                onClick = onContinue,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(WatchLikeMinTouch),
            ) {
                Text(if (isLoading) stringResource(R.string.parent_login_loading) else stringResource(R.string.parent_login_continue))
            }
        }
    }
}

