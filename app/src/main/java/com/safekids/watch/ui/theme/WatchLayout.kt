package com.safekids.watch.ui.theme

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Minimum interactive size friendly for small round watch displays; safe on phone too. */
val WatchLikeMinTouch: Modifier = Modifier.defaultMinSize(minWidth = 72.dp, minHeight = 72.dp)
