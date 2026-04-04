package com.safekids.watch.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object MapIntents {

    /** Opens the default maps app (often Google Maps) at [lat], [lng]. */
    fun openInMaps(context: Context, lat: Double, lng: Double) {
        val geo = Uri.parse("geo:$lat,$lng?q=$lat,$lng")
        val intent = Intent(Intent.ACTION_VIEW, geo)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            val web = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
            context.startActivity(Intent(Intent.ACTION_VIEW, web))
        }
    }
}
