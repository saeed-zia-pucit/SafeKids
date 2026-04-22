package com.safekids.watch.ui.role

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.watchContentMaxWidth

@Composable
fun RoleSelectScreen(
    onChooseChild: () -> Unit,
    onChooseParent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .semantics { testTag = "role_select_screen" },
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
                text = stringResource(R.string.role_select_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.role_select_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = onChooseChild,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(WatchLikeMinTouch)
                    .semantics { testTag = "role_select_child_button" },
            ) {
                Text(stringResource(R.string.role_child))
            }

            Button(
                onClick = onChooseParent,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(WatchLikeMinTouch)
                    .semantics { testTag = "role_select_parent_button" },
            ) {
                Text(stringResource(R.string.role_parent))
            }
        }
    }
}

