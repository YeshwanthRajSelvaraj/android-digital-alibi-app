package com.digitalalibi.chronologer.domain.matcher

import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.data.model.LocationMatchStatus
import com.digitalalibi.chronologer.data.model.TimeMatchStatus
import java.util.UUID
import kotlin.math.*

object CrimeSceneMatcher {

    private const val EARTH_RADIUS_METERS = 6371000.0

    /**
     * Calculates the geodesic distance between two latitude/longitude pairs
     * using the Haversine formula.
     * Returns distance in meters, or null if coordinates are invalid.
     */
    fun calculateHaversineDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double? {
        if (!isValidCoordinate(lat1, lon1) || !isValidCoordinate(lat2, lon2)) {
            return null
        }

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)

        val a = sin(dLat / 2).pow(2) + cos(rLat1) * cos(rLat2) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_METERS * c
    }

    fun isValidCoordinate(latitude: Double, longitude: Double): Boolean {
        return latitude in -90.0..90.0 && longitude in -180.0..180.0 && !latitude.isNaN() && !longitude.isNaN()
    }

    /**
     * Analyzes an evidence record against an investigation's temporal window and scene radius.
     */
    fun analyze(
        investigation: InvestigationEntity,
        evidence: EvidenceRecordEntity
    ): AnalysisResultEntity {
        // 1. Evaluate Time Window Match
        val timeStatus = when {
            evidence.captureTimestamp == null -> TimeMatchStatus.TIMESTAMP_UNAVAILABLE
            evidence.captureTimestamp in investigation.incidentStart..investigation.incidentEnd -> TimeMatchStatus.WITHIN_WINDOW
            else -> TimeMatchStatus.OUTSIDE_WINDOW
        }

        // 2. Evaluate Location Proximity
        val lat = evidence.latitude
        val lon = evidence.longitude
        val distanceMeters: Double?
        val locationStatus: LocationMatchStatus

        if (lat == null || lon == null) {
            distanceMeters = null
            locationStatus = LocationMatchStatus.LOCATION_UNAVAILABLE
        } else if (!isValidCoordinate(lat, lon)) {
            distanceMeters = null
            locationStatus = LocationMatchStatus.LOCATION_INVALID
        } else {
            val dist = calculateHaversineDistance(
                lat,
                lon,
                investigation.crimeSceneLatitude,
                investigation.crimeSceneLongitude
            )
            distanceMeters = dist
            locationStatus = if (dist != null && dist <= investigation.radiusMeters) {
                LocationMatchStatus.WITHIN_RADIUS
            } else {
                LocationMatchStatus.OUTSIDE_RADIUS
            }
        }

        // 3. Classify Overall Forensic Correlation
        val classification = when {
            timeStatus == TimeMatchStatus.TIMESTAMP_UNAVAILABLE ||
            locationStatus == LocationMatchStatus.LOCATION_UNAVAILABLE ||
            locationStatus == LocationMatchStatus.LOCATION_INVALID ->
                ForensicClassification.INCOMPLETE_METADATA

            timeStatus == TimeMatchStatus.WITHIN_WINDOW && locationStatus == LocationMatchStatus.WITHIN_RADIUS ->
                ForensicClassification.TIME_AND_LOCATION_MATCH

            timeStatus == TimeMatchStatus.WITHIN_WINDOW && locationStatus == LocationMatchStatus.OUTSIDE_RADIUS ->
                ForensicClassification.TIME_MATCH

            timeStatus == TimeMatchStatus.OUTSIDE_WINDOW && locationStatus == LocationMatchStatus.WITHIN_RADIUS ->
                ForensicClassification.LOCATION_MATCH

            else -> ForensicClassification.NO_MATCH
        }

        val details = buildString {
            append("Temporal: ${timeStatus.label}. ")
            if (distanceMeters != null) {
                append("Distance: ${String.format("%.1f", distanceMeters)}m (Scene radius: ${investigation.radiusMeters.toInt()}m). ")
            } else {
                append("Location: ${locationStatus.label}. ")
            }
            append("Classification: ${classification.label}")
        }

        return AnalysisResultEntity(
            UUID.randomUUID().toString(),
            investigation.investigationId,
            evidence.evidenceId,
            timeStatus,
            locationStatus,
            distanceMeters,
            classification,
            System.currentTimeMillis(),
            details
        )
    }
}
