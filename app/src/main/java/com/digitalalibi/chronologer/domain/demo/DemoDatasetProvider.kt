package com.digitalalibi.chronologer.domain.demo

import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.AuditEventEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.AuditActionType
import com.digitalalibi.chronologer.data.model.ExtractionStatus
import com.digitalalibi.chronologer.data.model.TimestampSource
import com.digitalalibi.chronologer.domain.matcher.CrimeSceneMatcher
import java.util.UUID

object DemoDatasetProvider {

    const val DEMO_INVESTIGATION_ID = "INV-2026-DEMO-01"

    fun createDemoInvestigation(): InvestigationEntity {
        // Base reference time: Today around midday
        val now = System.currentTimeMillis()
        val twoHoursAgo = now - (2 * 3600 * 1000)
        val fourHoursAgo = now - (4 * 3600 * 1000)

        return InvestigationEntity(
            DEMO_INVESTIGATION_ID,
            "Operation Chronos: Downtown Metropolitan Incident",
            "CR-2026-8849-FORENSICS",
            "Authorized forensic triage of seized mobile storage. Suspect claims alibi at secondary location during critical incident window. Triage goal: match image timestamps and embedded geolocation against primary scene.",
            37.774929,
            -122.419416,
            fourHoursAgo,
            twoHoursAgo,
            800.0,
            now - (24 * 3600 * 1000),
            now,
            "ACTIVE"
        )
    }

    fun createDemoEvidence(investigation: InvestigationEntity): List<EvidenceRecordEntity> {
        val windowStart = investigation.incidentStart
        val windowEnd = investigation.incidentEnd
        val windowMid = windowStart + ((windowEnd - windowStart) / 2)
        val now = System.currentTimeMillis()

        return listOf(
            // 1. Dual Match: In window + In scene (~75m away)
            EvidenceRecordEntity(
                "EV-DEMO-001",
                investigation.investigationId,
                "content://simulated/media/photos/EV-DEMO-001.jpg",
                1001L,
                "IMG_20261009_142210_SCENE_VICINITY.jpg",
                windowMid - (15 * 60 * 1000),
                TimestampSource.EXIF_DATE_TIME_ORIGINAL,
                "{\"EXIF_DateTimeOriginal\":\"Capture verified\",\"EXIF_DateTimeDigitized\":\"Synchronized\"}",
                37.775350,
                -122.418920,
                18.4,
                "Google",
                "Pixel 8 Pro",
                4080,
                3072,
                1,
                "HDR+ 1.0.6",
                "image/jpeg",
                4_823_104L,
                "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                now,
                ExtractionStatus.SUCCESS,
                null,
                now,
                true
            ),

            // 2. Temporal Match Only (Exculpatory Alibi lead: taken during window, but 4.2 km away!)
            EvidenceRecordEntity(
                "EV-DEMO-002",
                investigation.investigationId,
                "content://simulated/media/photos/EV-DEMO-002.jpg",
                1002L,
                "IMG_20261009_145005_PIER_ALIBI.jpg",
                windowMid,
                TimestampSource.EXIF_DATE_TIME_ORIGINAL,
                "{\"EXIF_DateTimeOriginal\":\"Capture verified\"}",
                37.808500,
                -122.417200,
                4.2,
                "Samsung",
                "Galaxy S24 Ultra",
                4000,
                3000,
                1,
                "OneUI Camera",
                "image/jpeg",
                5_120_440L,
                "8f434346648f6b96df89dda901c5176b10a6d83961dd3c1ac88b59b2dc327aa4",
                now,
                ExtractionStatus.SUCCESS,
                null,
                now,
                true
            ),

            // 3. Location Match Only (Pre-incident presence / Casing: 2 hours prior to window, right at crime scene!)
            EvidenceRecordEntity(
                "EV-DEMO-003",
                investigation.investigationId,
                "content://simulated/media/photos/EV-DEMO-003.jpg",
                1003L,
                "IMG_20261009_113018_PRIOR_SURVEILLANCE.jpg",
                windowStart - (2 * 3600 * 1000),
                TimestampSource.EXIF_DATE_TIME_ORIGINAL,
                "{\"EXIF_DateTimeOriginal\":\"Capture verified\"}",
                37.774910,
                -122.419400,
                16.1,
                "Apple",
                "iPhone 15 Pro",
                4032,
                3024,
                1,
                "iOS 17.5",
                "image/jpeg",
                3_942_110L,
                "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                now,
                ExtractionStatus.SUCCESS,
                null,
                now,
                true
            ),

            // 4. Incomplete Metadata (GPS Stripped by messaging app, but valid timestamp in window)
            EvidenceRecordEntity(
                "EV-DEMO-004",
                investigation.investigationId,
                "content://simulated/media/photos/EV-DEMO-004.jpg",
                1004L,
                "IMG_20261009_143500_MESSENGER_STRIPPED.jpg",
                windowMid + (10 * 60 * 1000),
                TimestampSource.EXIF_DATE_TIME_ORIGINAL,
                "{\"EXIF_DateTimeOriginal\":\"Timestamp retained, GPS stripped\"}",
                null,
                null,
                null,
                "Google",
                "Pixel 8 Pro",
                1920,
                1080,
                1,
                "SocialMessenger Export",
                "image/jpeg",
                842_190L,
                "4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a",
                now,
                ExtractionStatus.PARTIAL,
                "GPS tags unpopulated or purged during transit",
                now,
                true
            ),

            // 5. Unrelated Control Item (Far away, days before)
            EvidenceRecordEntity(
                "EV-DEMO-005",
                investigation.investigationId,
                "content://simulated/media/photos/EV-DEMO-005.jpg",
                1005L,
                "IMG_20261005_120000_CONTROL_FAMILY.jpg",
                windowStart - (4 * 24 * 3600 * 1000),
                TimestampSource.EXIF_DATE_TIME_ORIGINAL,
                "{\"EXIF_DateTimeOriginal\":\"Historical control\"}",
                37.338200,
                -121.886300,
                25.0,
                "Sony",
                "Xperia 1 V",
                4000,
                3000,
                1,
                "Sony Photography Pro",
                "image/jpeg",
                6_120_900L,
                "ef2d127de37b942baad06145e54b0c619a1f22327b2ebbcfbec78f5564afe39d",
                now,
                ExtractionStatus.SUCCESS,
                null,
                now,
                true
            ),

            // 6. Corrupt / Missing EXIF Header Record
            EvidenceRecordEntity(
                "EV-DEMO-006",
                investigation.investigationId,
                "content://simulated/media/photos/EV-DEMO-006.jpg",
                1006L,
                "DOWNLOAD_UNKNOWN_HEADER_CORRUPT.png",
                null,
                TimestampSource.NONE,
                "{}",
                null,
                null,
                null,
                null,
                null,
                512,
                512,
                0,
                null,
                "image/png",
                245_100L,
                "01ba4719c80b6fe911b091a7c05124b64eeece964e09c058ef8f9805daca546b",
                now,
                ExtractionStatus.NO_EXIF,
                "PNG stream has no EXIF chunks; timestamp unavailable",
                now,
                true
            )
        )
    }

    fun generateAnalysisResults(
        investigation: InvestigationEntity,
        evidenceList: List<EvidenceRecordEntity>
    ): List<AnalysisResultEntity> {
        return evidenceList.map { evidence ->
            CrimeSceneMatcher.analyze(investigation, evidence)
        }
    }

    fun generateAuditTrail(investigationId: String): List<AuditEventEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                AuditActionType.INVESTIGATION_CREATED,
                now - 600_000,
                "Investigation created with parameters: Lat 37.774929, Lon -122.419416, Radius 800m"
            ),
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                AuditActionType.DEMO_DATA_LOADED,
                now - 500_000,
                "Simulated reference forensic dataset ingested (6 records, SHA-256 pre-computed)"
            ),
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                AuditActionType.FILTERS_APPLIED,
                now - 300_000,
                "Automated spatio-temporal match matrix executed across 6 evidence records"
            ),
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                AuditActionType.HASH_VERIFIED,
                now - 120_000,
                "EV-DEMO-001 integrity confirmed (SHA-256: e3b0c442...)"
            ),
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                AuditActionType.REPORT_EXPORTED_PDF,
                now - 60_000,
                "Official Case Brief PDF & JSON export rendered for judicial packaging"
            )
        )
    }
}
