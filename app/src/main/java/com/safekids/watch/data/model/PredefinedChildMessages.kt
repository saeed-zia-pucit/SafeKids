package com.safekids.watch.data.model

import androidx.annotation.StringRes
import com.safekids.watch.R

/**
 * Hardcoded quick messages the child can send (no free typing).
 * [key] is stored in Firestore; parent app resolves the same key to text.
 */
enum class PredefinedChildMessage(
    val key: String,
    @StringRes val labelRes: Int,
) {
    PICKUP("pickup", R.string.predef_msg_pickup),
    HUNGRY("hungry", R.string.predef_msg_hungry),
    HOME_SOON("home_soon", R.string.predef_msg_home_soon),
    CALL_ME("call_me", R.string.predef_msg_call_me),
    NEED_HELP("need_help", R.string.predef_msg_need_help),
    ;

    companion object {
        fun fromKey(key: String): PredefinedChildMessage? =
            entries.find { it.key == key }
    }
}
