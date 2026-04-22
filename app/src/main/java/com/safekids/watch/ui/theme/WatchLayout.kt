package com.safekids.watch.ui.theme

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Compact touch size for very small round watch displays. */
val WatchLikeMinTouch: Modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)

private val CompactWatchBreakpoint = 220.dp
private val CompactWatchContentMaxWidth = 156.dp
private val RegularWatchContentMaxWidth = 204.dp

fun isCompactWatch(maxWidth: Dp): Boolean = maxWidth < CompactWatchBreakpoint

fun watchContentMaxWidth(maxWidth: Dp): Dp = if (isCompactWatch(maxWidth)) {
    CompactWatchContentMaxWidth
} else {
    RegularWatchContentMaxWidth
}
