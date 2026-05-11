package com.safekids.watch.ui.role

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import com.safekids.watch.ui.components.HarmainCircularContentFrame
import com.safekids.watch.ui.components.HarmainGradientPillButton
import com.safekids.watch.ui.components.HarmainWatchRootBackground
import com.safekids.watch.ui.theme.HarmainPalette
import com.safekids.watch.ui.theme.watchContentMaxWidth

@Composable
fun RoleSelectScreen(
    onChooseChild: () -> Unit,
    onChooseParent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTag = "role_select_screen" },
    ) {
        HarmainWatchRootBackground(Modifier.fillMaxSize())
        HarmainCircularContentFrame(Modifier.fillMaxSize()) {
            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                val constraintsWidth = maxWidth
                Box(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = watchContentMaxWidth(constraintsWidth))
                            .align(Alignment.Center)
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.role_select_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = HarmainPalette.WhiteHighlight,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.role_select_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = HarmainPalette.MutedLabel,
                        )
                        Spacer(Modifier.height(4.dp))
                        HarmainGradientPillButton(
                            text = stringResource(R.string.role_child),
                            gradient = HarmainPalette.roleChildButton(),
                            onClick = onChooseChild,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { testTag = "role_select_child_button" },
                        )
                        HarmainGradientPillButton(
                            text = stringResource(R.string.role_parent),
                            gradient = HarmainPalette.roleParentButton(),
                            onClick = onChooseParent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { testTag = "role_select_parent_button" },
                        )
                    }
                }
            }
        }
    }
}
