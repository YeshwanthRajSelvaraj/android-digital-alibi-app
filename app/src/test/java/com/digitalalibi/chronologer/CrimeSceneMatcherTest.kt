package com.digitalalibi.chronologer

import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.ExtractionStatus
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.data.model.LocationMatchStatus
import com.digitalalibi.chronologer.data.model.TimeMatchStatus
import com.digitalalibi.chronologer.data.model.TimestampSource
import com.digitalalibi.chronologer.domain.matcher.CrimeSceneMatcher
import org.junit.Assert.*
import org.junit.Test

class CrimeSceneMatcherTest {

    private val baseInvestigation = InvestigationEntity(
        "INV-TEST-001",
        "Test Crime Scene",
        "CASE-2026-TEST",
        "Test notes",
        37.774929,
        -122.419416,
        100_000L,
        200_000L,
        500.0,
        1000L,
        1000L,
        "ACTIVE"
    )

    @Test
    fun testHaversineDistanceAccuracy() {
        // Test zero distance
        val distZero = CrimeSceneMatcher.calculateHaversineDistance(
            37.774929, -122.419416,
            37.774929, -122.419416
        )
        assertNotNull(distZero)
        assertEquals(0.0, distZero!!, 0.001)

        // Known distance test: San Francisco City Hall to Ferry Building (~2.37 km)
        // City Hall: 37.7793, -122.4192
        // Ferry Building: 37.7955, -122.3937
        val distSFFerry = CrimeSceneMatcher.calculateHaversineDistance(
            37.7793, -122.4192,
            37.7955, -122.3937
        )
        assertNotNull(distSFFerry)
        assertTrue("Distance should be approx 2.8-2.9 km", distSFFerry!! in 2700.0..3000.0)
    }

    @Test
    fun testCoordinateValidation() {
        assertTrue(CrimeSceneMatcher.isValidCoordinate(0.0, 0.0))
        assertTrue(CrimeSceneMatcher.isValidCoordinate(90.0, 180.0))
        assertTrue(CrimeSceneMatcher.isValidCoordinate(-90.0, -180.0))

        assertFalse(CrimeSceneMatcher.isValidCoordinate(90.0001, 0.0))
        assertFalse(CrimeSceneMatcher.isValidCoordinate(-90.0001, 0.0))
        assertFalse(CrimeSceneMatcher.isValidCoordinate(0.0, 180.0001))
        assertFalse(CrimeSceneMatcher.isValidCoordinate(0.0, -180.0001))
        assertFalse(CrimeSceneMatcher.isValidCoordinate(Double.NaN, 0.0))
    }

    private fun createTestEvidence(
        evidenceId: String,
        investigationId: String,
        mediaUri: String,
        mediaStoreId: Long,
        displayName: String,
        captureTimestamp: Long? = null,
        captureTimestampSource: TimestampSource = TimestampSource.NONE,
        latitude: Double? = null,
        longitude: Double? = null,
        altitude: Double? = null,
        extractionStatus: ExtractionStatus = ExtractionStatus.SUCCESS
    ): EvidenceRecordEntity {
        return EvidenceRecordEntity(
            evidenceId,
            investigationId,
            mediaUri,
            mediaStoreId,
            displayName,
            captureTimestamp,
            captureTimestampSource,
            "",
            latitude,
            longitude,
            altitude,
            null,
            null,
            1920,
            1080,
            0,
            null,
            "image/jpeg",
            1024L,
            null,
            null,
            extractionStatus,
            null,
            System.currentTimeMillis(),
            true
        )
    }

    @Test
    fun testDualMatchClassification() {
        val evidence = createTestEvidence(
            evidenceId = "EV-1",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/1",
            mediaStoreId = 1L,
            displayName = "dual_match.jpg",
            captureTimestamp = 150_000L, // In window
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL,
            latitude = 37.7750,          // Very close (~10m)
            longitude = -122.4194,
            extractionStatus = ExtractionStatus.SUCCESS
        )

        val analysis = CrimeSceneMatcher.analyze(baseInvestigation, evidence)

        assertEquals(TimeMatchStatus.WITHIN_WINDOW, analysis.timeMatch)
        assertEquals(LocationMatchStatus.WITHIN_RADIUS, analysis.locationMatch)
        assertEquals(ForensicClassification.TIME_AND_LOCATION_MATCH, analysis.classification)
        assertNotNull(analysis.calculatedDistanceMeters)
        assertTrue(analysis.calculatedDistanceMeters!! <= baseInvestigation.radiusMeters)
    }

    @Test
    fun testTemporalMatchOnlyClassification() {
        val evidence = createTestEvidence(
            evidenceId = "EV-2",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/2",
            mediaStoreId = 2L,
            displayName = "temporal_only.jpg",
            captureTimestamp = 150_000L, // In window
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL,
            latitude = 37.8500,          // Far away (~8.5km)
            longitude = -122.4194,
            extractionStatus = ExtractionStatus.SUCCESS
        )

        val analysis = CrimeSceneMatcher.analyze(baseInvestigation, evidence)

        assertEquals(TimeMatchStatus.WITHIN_WINDOW, analysis.timeMatch)
        assertEquals(LocationMatchStatus.OUTSIDE_RADIUS, analysis.locationMatch)
        assertEquals(ForensicClassification.TIME_MATCH, analysis.classification)
    }

    @Test
    fun testLocationMatchOnlyClassification() {
        val evidence = createTestEvidence(
            evidenceId = "EV-3",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/3",
            mediaStoreId = 3L,
            displayName = "location_only.jpg",
            captureTimestamp = 50_000L, // Prior to window
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL,
            latitude = 37.7750,         // At scene
            longitude = -122.4194,
            extractionStatus = ExtractionStatus.SUCCESS
        )

        val analysis = CrimeSceneMatcher.analyze(baseInvestigation, evidence)

        assertEquals(TimeMatchStatus.OUTSIDE_WINDOW, analysis.timeMatch)
        assertEquals(LocationMatchStatus.WITHIN_RADIUS, analysis.locationMatch)
        assertEquals(ForensicClassification.LOCATION_MATCH, analysis.classification)
    }

    @Test
    fun testIncompleteMetadataClassification() {
        val evidenceNoGps = createTestEvidence(
            evidenceId = "EV-4",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/4",
            mediaStoreId = 4L,
            displayName = "no_gps.jpg",
            captureTimestamp = 150_000L,
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL,
            latitude = null,
            longitude = null,
            extractionStatus = ExtractionStatus.PARTIAL
        )

        val analysis = CrimeSceneMatcher.analyze(baseInvestigation, evidenceNoGps)
        assertEquals(ForensicClassification.INCOMPLETE_METADATA, analysis.classification)
        assertEquals(LocationMatchStatus.LOCATION_UNAVAILABLE, analysis.locationMatch)
    }

    @Test
    fun testTimeWindowBoundaries() {
        // Exact start boundary (inclusive)
        val atStart = createTestEvidence(
            evidenceId = "EV-START",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/start",
            mediaStoreId = 10L,
            displayName = "start.jpg",
            captureTimestamp = 100_000L,
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL
        )
        val analysisStart = CrimeSceneMatcher.analyze(baseInvestigation, atStart)
        assertEquals(TimeMatchStatus.WITHIN_WINDOW, analysisStart.timeMatch)

        // Exact end boundary (inclusive)
        val atEnd = createTestEvidence(
            evidenceId = "EV-END",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/end",
            mediaStoreId = 11L,
            displayName = "end.jpg",
            captureTimestamp = 200_000L,
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL
        )
        val analysisEnd = CrimeSceneMatcher.analyze(baseInvestigation, atEnd)
        assertEquals(TimeMatchStatus.WITHIN_WINDOW, analysisEnd.timeMatch)

        // 1 ms before start
        val beforeStart = createTestEvidence(
            evidenceId = "EV-BEFORE",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/before",
            mediaStoreId = 12L,
            displayName = "before.jpg",
            captureTimestamp = 99_999L,
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL
        )
        val analysisBefore = CrimeSceneMatcher.analyze(baseInvestigation, beforeStart)
        assertEquals(TimeMatchStatus.OUTSIDE_WINDOW, analysisBefore.timeMatch)

        // 1 ms after end
        val afterEnd = createTestEvidence(
            evidenceId = "EV-AFTER",
            investigationId = baseInvestigation.investigationId,
            mediaUri = "content://test/after",
            mediaStoreId = 13L,
            displayName = "after.jpg",
            captureTimestamp = 200_001L,
            captureTimestampSource = TimestampSource.EXIF_DATE_TIME_ORIGINAL
        )
        val analysisAfter = CrimeSceneMatcher.analyze(baseInvestigation, afterEnd)
        assertEquals(TimeMatchStatus.OUTSIDE_WINDOW, analysisAfter.timeMatch)
    }
}
