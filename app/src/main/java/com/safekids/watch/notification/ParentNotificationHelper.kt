package com.safekids.watch.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.safekids.watch.MainActivity
import com.safekids.watch.R
import com.safekids.watch.ui.navigation.NavIntentExtras

object ParentNotificationHelper {

    private const val CHANNEL_ID = "safekids_parent_alerts"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_parent_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        mgr.createNotificationChannel(channel)
    }

    fun notifyNewSos(context: Context, eventId: String, childId: String) {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NavIntentExtras.NAV_DEST, NavIntentExtras.PARENT_SOS_DETAIL)
            putExtra(NavIntentExtras.EVENT_ID, eventId)
        }
        val pending = PendingIntent.getActivity(
            context,
            "sos_$eventId".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.notification_sos_title))
            .setContentText(context.getString(R.string.notification_sos_body, childId))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(
            "sos_$eventId".hashCode() and 0x7fffffff,
            notification,
        )
    }

    fun notifyNewLocation(context: Context, eventId: String, childId: String) {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NavIntentExtras.NAV_DEST, NavIntentExtras.PARENT_LOCATION_DETAIL)
            putExtra(NavIntentExtras.EVENT_ID, eventId)
        }
        val pending = PendingIntent.getActivity(
            context,
            "loc_$eventId".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle(context.getString(R.string.notification_location_title))
            .setContentText(context.getString(R.string.notification_location_body, childId))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(
            "loc_$eventId".hashCode() and 0x7fffffff,
            notification,
        )
    }

    fun notifyNewMessage(context: Context, eventId: String, childId: String) {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NavIntentExtras.NAV_DEST, NavIntentExtras.PARENT_MESSAGE_LIST)
            putExtra(NavIntentExtras.EVENT_ID, eventId)
        }
        val pending = PendingIntent.getActivity(
            context,
            "msg_$eventId".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle(context.getString(R.string.notification_message_title))
            .setContentText(context.getString(R.string.notification_message_body, childId))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(
            "msg_$eventId".hashCode() and 0x7fffffff,
            notification,
        )
    }

    fun notifyWatchRemoved(context: Context, eventId: String, childId: String) {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NavIntentExtras.NAV_DEST, NavIntentExtras.PARENT_WATCH_LIST)
            putExtra(NavIntentExtras.EVENT_ID, eventId)
        }
        val pending = PendingIntent.getActivity(
            context,
            "watch_$eventId".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.notification_watch_title))
            .setContentText(context.getString(R.string.notification_watch_body, childId))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(
            "watch_$eventId".hashCode() and 0x7fffffff,
            notification,
        )
    }

    fun notifyGeofenceExit(
        context: Context,
        eventId: String,
        childId: String,
        zoneLabel: String,
    ) {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NavIntentExtras.NAV_DEST, NavIntentExtras.PARENT_GEOFENCE)
            putExtra(NavIntentExtras.EVENT_ID, eventId)
        }
        val pending = PendingIntent.getActivity(
            context,
            "geo_$eventId".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle(context.getString(R.string.notification_geofence_title))
            .setContentText(
                context.getString(R.string.notification_geofence_body, childId, zoneLabel),
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(
            "geo_$eventId".hashCode() and 0x7fffffff,
            notification,
        )
    }
}
