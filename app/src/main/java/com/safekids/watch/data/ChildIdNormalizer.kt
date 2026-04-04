package com.safekids.watch.data

import java.util.Locale

fun String.normalizeChildId(): String =
    trim().uppercase(Locale.US).replace("\\s+".toRegex(), "")
