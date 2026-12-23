package com.digitalalibi.chronologer.domain.extractor

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.digitalalibi.chronologer.data.model.ExtractionStatus
import com.digitalalibi.chronologer.data.model.TimestampSource
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

data class ExifExtractionResult(
    val captureTimestamp: Long?,
    val captureTimestampSource: TimestampSource,
    val alternateTimestamps: Map<String, String>,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
    val cameraMake: String?,
    val cameraModel: String?,
    val imageWidth: Int,
    val imageHeight: Int,
    val orientation: Int,
    val software: String?,
    val extractionStatus: ExtractionStatus,
    val extractionError: String? = null
)

class ExifMetadataExtractor(private val context: Context) {

    private val exifDateFormats = listOf(
        SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
        SimpleDateFormat("yyyy:MM:dd HH:mm", Locale.US)
    )

    fun extract(uri: Uri, mediaStoreDateTaken: Long? = null, mediaStoreDateModified: Long? = null): ExifExtractionResult {
        var inputStream: InputStream? = null
        val altTimestamps = mutableMapOf<String, String>()

        try {
            // Android 10+ requires requireOriginal to prevent platform GPS redaction
            val contentUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                uri.scheme == ContentResolver.SCHEME_CONTENT &&
                uri.authority == MediaStore.AUTHORITY
            ) {
                try {
                    MediaStore.setRequireOriginal(uri)
                } catch (e: Exception) {
                    uri
                }
            } else {
                uri
            }

            inputStream = context.contentResolver.openInputStream(contentUri)
            if (inputStream == null) {
                return fallbackWithMediaStore(
                    mediaStoreDateTaken,
                    mediaStoreDateModified,
                    "Failed to open ContentResolver InputStream for $uri"
                )
            }

            val exif = ExifInterface(inputStream)

            // 1. Extract EXIF Timestamps
            val dtOriginalStr = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
            val dtDigitizedStr = exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED)
            val dtStr = exif.getAttribute(ExifInterface.TAG_DATETIME)
            val subSecOriginal = exif.getAttribute(ExifInterface.TAG_SUBSEC_TIME_ORIGINAL)
            val offsetOriginal = exif.getAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL)

            var parsedCaptureTs: Long? = null
            var source: TimestampSource = TimestampSource.NONE

            if (!dtOriginalStr.isNullOrBlank()) {
                altTimestamps["EXIF_DateTimeOriginal"] = dtOriginalStr + (offsetOriginal?.let { " ($it)" } ?: "")
                parsedCaptureTs = parseExifDate(dtOriginalStr, subSecOriginal, offsetOriginal)
                if (parsedCaptureTs != null) {
                    source = TimestampSource.EXIF_DATE_TIME_ORIGINAL
                }
            }

            if (!dtDigitizedStr.isNullOrBlank()) {
                altTimestamps["EXIF_DateTimeDigitized"] = dtDigitizedStr
                if (parsedCaptureTs == null) {
                    parsedCaptureTs = parseExifDate(dtDigitizedStr, null, null)
                    if (parsedCaptureTs != null) {
                        source = TimestampSource.EXIF_DATE_TIME_DIGITIZED
                    }
                }
            }

            if (!dtStr.isNullOrBlank()) {
                altTimestamps["EXIF_DateTime"] = dtStr
                if (parsedCaptureTs == null) {
                    parsedCaptureTs = parseExifDate(dtStr, null, null)
                    if (parsedCaptureTs != null) {
                        source = TimestampSource.EXIF_DATE_TIME
                    }
                }
            }

            // Record MediaStore fallbacks for complete transparency
            if (mediaStoreDateTaken != null && mediaStoreDateTaken > 0) {
                altTimestamps["MediaStore_DateTaken"] = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(mediaStoreDateTaken))
                if (parsedCaptureTs == null) {
                    parsedCaptureTs = mediaStoreDateTaken
                    source = TimestampSource.MEDIASTORE_DATE_TAKEN
                }
            }

            if (mediaStoreDateModified != null && mediaStoreDateModified > 0) {
                val modMs = if (mediaStoreDateModified < 10000000000L) mediaStoreDateModified * 1000 else mediaStoreDateModified
                altTimestamps["MediaStore_DateModified"] = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(modMs))
                if (parsedCaptureTs == null) {
                    parsedCaptureTs = modMs
                    source = TimestampSource.MEDIASTORE_DATE_MODIFIED
                }
            }

            // 2. Extract Geolocation (Lat, Lon, Alt)
            val latLong = exif.latLong
            val latitude = latLong?.get(0)
            val longitude = latLong?.get(1)
            val altitude = exif.getAltitude(Double.NaN).let { if (it.isNaN()) null else it }

            // 3. Extract Technical Metadata
            val width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0).let {
                if (it <= 0) exif.getAttributeInt(ExifInterface.TAG_PIXEL_X_DIMENSION, 0) else it
            }
            val height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0).let {
                if (it <= 0) exif.getAttributeInt(ExifInterface.TAG_PIXEL_Y_DIMENSION, 0) else it
            }
            val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim()
            val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim()
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val software = exif.getAttribute(ExifInterface.TAG_SOFTWARE)?.trim()

            // 4. Determine Extraction Status
            val status = when {
                parsedCaptureTs != null && latitude != null && longitude != null -> ExtractionStatus.SUCCESS
                parsedCaptureTs != null || latitude != null -> ExtractionStatus.PARTIAL
                altTimestamps.isEmpty() -> ExtractionStatus.NO_EXIF
                else -> ExtractionStatus.PARTIAL
            }

            return ExifExtractionResult(
                captureTimestamp = parsedCaptureTs,
                captureTimestampSource = source,
                alternateTimestamps = altTimestamps,
                latitude = latitude,
                longitude = longitude,
                altitude = altitude,
                cameraMake = make,
                cameraModel = model,
                imageWidth = width,
                imageHeight = height,
                orientation = orientation,
                software = software,
                extractionStatus = status,
                extractionError = null
            )

        } catch (e: Exception) {
            return fallbackWithMediaStore(
                mediaStoreDateTaken,
                mediaStoreDateModified,
                "EXIF extraction error: ${e.message}"
            )
        } finally {
            try {
                inputStream?.close()
            } catch (_: Exception) {}
        }
    }

    private fun parseExifDate(dateStr: String, subSec: String?, offsetStr: String?): Long? {
        val cleanStr = dateStr.trim()
        for (format in exifDateFormats) {
            try {
                // If offset is provided (+05:30, -04:00, Z), handle with specific timezone
                if (!offsetStr.isNullOrBlank()) {
                    val tz = TimeZone.getTimeZone("GMT$offsetStr")
                    format.timeZone = tz
                } else {
                    format.timeZone = TimeZone.getDefault()
                }
                val parsed = format.parse(cleanStr)
                if (parsed != null) {
                    var ms = parsed.time
                    if (!subSec.isNullOrBlank()) {
                        val subMs = subSec.take(3).toIntOrNull() ?: 0
                        ms += subMs
                    }
                    return ms
                }
            } catch (_: Exception) {}
        }
        return null
    }

    private fun fallbackWithMediaStore(
        dateTaken: Long?,
        dateModified: Long?,
        errorMsg: String
    ): ExifExtractionResult {
        val alt = mutableMapOf<String, String>()
        var ts: Long? = null
        var src = TimestampSource.NONE

        if (dateTaken != null && dateTaken > 0) {
            ts = dateTaken
            src = TimestampSource.MEDIASTORE_DATE_TAKEN
            alt["MediaStore_DateTaken"] = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(dateTaken))
        } else if (dateModified != null && dateModified > 0) {
            val modMs = if (dateModified < 10000000000L) dateModified * 1000 else dateModified
            ts = modMs
            src = TimestampSource.MEDIASTORE_DATE_MODIFIED
            alt["MediaStore_DateModified"] = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(modMs))
        }

        return ExifExtractionResult(
            captureTimestamp = ts,
            captureTimestampSource = src,
            alternateTimestamps = alt,
            latitude = null,
            longitude = null,
            altitude = null,
            cameraMake = null,
            cameraModel = null,
            imageWidth = 0,
            imageHeight = 0,
            orientation = 0,
            software = null,
            extractionStatus = if (ts != null) ExtractionStatus.PARTIAL else ExtractionStatus.FAILED,
            extractionError = errorMsg
        )
    }
}
