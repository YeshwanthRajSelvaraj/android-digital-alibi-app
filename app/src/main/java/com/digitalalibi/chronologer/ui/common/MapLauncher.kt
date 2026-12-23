package com.digitalalibi.chronologer.ui.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Robust map coordinates launcher.
 * Automatically tries geo: URI intent first, and falls back to Google Maps web view if
 * no native map application is installed (e.g. emulators without GMS).
 */
object MapLauncher {

    fun openCoordinates(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String = "Forensic Pinpoint"
    ) {
        val safeLat = latitude
        val safeLon = longitude
        val safeLabel = Uri.encode(label)

        // 1. Try native map intent with geo: URI (supported by Google Maps, OsmAnd, Waze, etc.)
        val geoUri = Uri.parse("geo:$safeLat,$safeLon?q=$safeLat,$safeLon($safeLabel)")
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        // Web fallback URL
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$safeLat,$safeLon")
        val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            // Check if any app responds to geo:
            val canHandleGeo = mapIntent.resolveActivity(context.packageManager) != null
            if (canHandleGeo) {
                val chooser = Intent.createChooser(mapIntent, "Open location with...")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            } else {
                // Open directly in browser / Google Maps web
                context.startActivity(webIntent)
            }
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(webIntent)
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Coordinates: $safeLat, $safeLon (No map/browser app found)",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Coordinates: $safeLat, $safeLon",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
