package com.digitalalibi.chronologer.data.repository

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import com.digitalalibi.chronologer.data.local.DigitalAlibiDatabase
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.AuditEventEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.AuditActionType
import com.digitalalibi.chronologer.data.model.ExtractionStatus
import com.digitalalibi.chronologer.domain.demo.DemoDatasetProvider
import com.digitalalibi.chronologer.domain.extractor.ExifMetadataExtractor
import com.digitalalibi.chronologer.domain.integrity.EvidenceIntegrityService
import com.digitalalibi.chronologer.domain.integrity.IntegrityVerificationResult
import com.digitalalibi.chronologer.domain.matcher.CrimeSceneMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

import androidx.lifecycle.asFlow
import kotlinx.coroutines.flow.flowOn

data class ScanSummary(
    val totalFound: Int,
    val processedCount: Int,
    val successCount: Int,
    val partialCount: Int,
    val skippedDuplicates: Int,
    val failedCount: Int
)

class ForensicRepository(
    private val context: Context,
    private val database: DigitalAlibiDatabase = DigitalAlibiDatabase.getInstance(context),
    private val extractor: ExifMetadataExtractor = ExifMetadataExtractor(context),
    private val integrityService: EvidenceIntegrityService = EvidenceIntegrityService(context)
) {

    val investigationDao = database.investigationDao()
    val evidenceRecordDao = database.evidenceRecordDao()
    val analysisResultDao = database.analysisResultDao()
    val auditEventDao = database.auditEventDao()

    fun getAllInvestigations(): Flow<List<InvestigationEntity>> =
        investigationDao.getAllInvestigations().asFlow()

    fun getInvestigation(id: String): Flow<InvestigationEntity?> =
        investigationDao.observeInvestigationById(id).asFlow()

    suspend fun getInvestigationDirect(id: String): InvestigationEntity? = withContext(Dispatchers.IO) {
        investigationDao.getInvestigationById(id)
    }

    fun getEvidenceForInvestigation(id: String): Flow<List<EvidenceRecordEntity>> =
        evidenceRecordDao.getEvidenceForInvestigation(id).asFlow()

    suspend fun getEvidenceListDirect(id: String): List<EvidenceRecordEntity> = withContext(Dispatchers.IO) {
        evidenceRecordDao.getEvidenceListForInvestigation(id)
    }

    fun getEvidenceById(id: String): Flow<EvidenceRecordEntity?> =
        evidenceRecordDao.observeEvidenceById(id).asFlow()

    suspend fun getEvidenceByIdDirect(id: String): EvidenceRecordEntity? = withContext(Dispatchers.IO) {
        evidenceRecordDao.getEvidenceById(id)
    }

    fun getAnalysisResults(id: String): Flow<List<AnalysisResultEntity>> =
        analysisResultDao.getResultsForInvestigation(id).asFlow()

    suspend fun getAnalysisResultsDirect(id: String): List<AnalysisResultEntity> = withContext(Dispatchers.IO) {
        analysisResultDao.getResultsListForInvestigation(id)
    }

    fun getAuditEvents(id: String): Flow<List<AuditEventEntity>> =
        auditEventDao.getEventsForInvestigation(id).asFlow()

    suspend fun getAnalysisResultForEvidence(investigationId: String, evidenceId: String): AnalysisResultEntity? = withContext(Dispatchers.IO) {
        analysisResultDao.getResultForEvidence(investigationId, evidenceId)
    }

    suspend fun recordAuditEvent(event: AuditEventEntity) = withContext(Dispatchers.IO) {
        auditEventDao.insertEvent(event)
    }

    suspend fun saveInvestigation(investigation: InvestigationEntity) = withContext(Dispatchers.IO) {
        investigationDao.insertInvestigation(investigation)
        auditEventDao.insertEvent(
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigation.investigationId,
                null,
                AuditActionType.INVESTIGATION_CREATED.name,
                System.currentTimeMillis(),
                "Investigation ${investigation.caseReference} saved. Window: ${investigation.incidentStart} to ${investigation.incidentEnd}"
            )
        )
        // If evidence already exists for this investigation, re-analyze against the new parameters
        recalculateAnalysis(investigation.investigationId)
    }

    suspend fun deleteInvestigation(id: String) = withContext(Dispatchers.IO) {
        investigationDao.deleteInvestigation(id)
        evidenceRecordDao.deleteForInvestigation(id)
        analysisResultDao.deleteForInvestigation(id)
        auditEventDao.deleteForInvestigation(id)
    }

    suspend fun recalculateAnalysis(investigationId: String) = withContext(Dispatchers.IO) {
        val investigation = investigationDao.getInvestigationById(investigationId) ?: return@withContext
        val evidenceList = evidenceRecordDao.getEvidenceListForInvestigation(investigationId)
        val results = evidenceList.map { evidence ->
            CrimeSceneMatcher.analyze(investigation, evidence)
        }
        analysisResultDao.insertAll(results)
    }

    suspend fun loadDemoDataset() = withContext(Dispatchers.IO) {
        val demoInv = DemoDatasetProvider.createDemoInvestigation()
        investigationDao.insertInvestigation(demoInv)

        val demoEvidence = DemoDatasetProvider.createDemoEvidence(demoInv)
        evidenceRecordDao.insertAll(demoEvidence)

        val demoResults = DemoDatasetProvider.generateAnalysisResults(demoInv, demoEvidence)
        analysisResultDao.insertAll(demoResults)

        val demoAudit = DemoDatasetProvider.generateAuditTrail(demoInv.investigationId)
        auditEventDao.insertAll(demoAudit)
    }

    suspend fun verifyIntegrity(evidenceId: String): IntegrityVerificationResult = withContext(Dispatchers.IO) {
        val evidence = evidenceRecordDao.getEvidenceById(evidenceId)
            ?: return@withContext IntegrityVerificationResult(
                evidenceId = evidenceId,
                storedHash = null,
                computedHash = null,
                isMatch = false,
                isAccessible = false,
                message = "Evidence record not found in local database."
            )

        val result = integrityService.verifyIntegrity(
            evidenceId = evidence.evidenceId,
            uriString = evidence.mediaUri,
            storedHash = evidence.sha256,
            isSimulated = evidence.isSimulated
        )

        auditEventDao.insertEvent(
            AuditEventEntity(
                UUID.randomUUID().toString(),
                evidence.investigationId,
                evidence.evidenceId,
                (if (result.isMatch) AuditActionType.HASH_VERIFIED else AuditActionType.HASH_MISMATCH).name,
                System.currentTimeMillis(),
                "Integrity Verification for ${evidence.displayName}: ${result.message}"
            )
        )

        result
    }

    suspend fun scanMediaStore(
        investigationId: String,
        onProgress: (processed: Int, total: Int, currentName: String) -> Unit
    ): ScanSummary = withContext(Dispatchers.IO) {
        val investigation = investigationDao.getInvestigationById(investigationId)
            ?: throw IllegalStateException("Active investigation $investigationId not found")

        auditEventDao.insertEvent(
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                null,
                AuditActionType.SCAN_STARTED.name,
                System.currentTimeMillis(),
                "Started live device MediaStore forensic acquisition scan"
            )
        )

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.SIZE
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_MODIFIED} DESC"
        val queryUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val candidateItems = mutableListOf<MediaStoreCandidate>()

        try {
            val cursor: Cursor? = context.contentResolver.query(
                queryUri,
                projection,
                null,
                null,
                sortOrder
            )

            cursor?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN)
                val modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED)
                val mimeCol = c.getColumnIndex(MediaStore.Images.Media.MIME_TYPE)
                val sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE)

                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    val name = c.getString(nameCol) ?: "IMG_$id.jpg"
                    val dateTaken = if (takenCol >= 0) c.getLong(takenCol) else null
                    val dateMod = if (modCol >= 0) c.getLong(modCol) else null
                    val mime = if (mimeCol >= 0) c.getString(mimeCol) ?: "image/jpeg" else "image/jpeg"
                    val size = if (sizeCol >= 0) c.getLong(sizeCol) else 0L

                    val contentUri = ContentUris.withAppendedId(queryUri, id)
                    candidateItems.add(
                        MediaStoreCandidate(
                            id = id,
                            uri = contentUri,
                            displayName = name,
                            dateTaken = dateTaken,
                            dateModified = dateMod,
                            mimeType = mime,
                            fileSize = size
                        )
                    )
                }
            }
        } catch (_: Exception) {}

        val total = candidateItems.size
        var processed = 0
        var success = 0
        var partial = 0
        var skipped = 0
        var failed = 0

        val newEvidenceRecords = mutableListOf<EvidenceRecordEntity>()
        val newAnalysisResults = mutableListOf<AnalysisResultEntity>()

        for (item in candidateItems) {
            processed++
            onProgress(processed, total, item.displayName)

            // Duplicate detection: check if URI already indexed for this investigation
            val existing = evidenceRecordDao.getEvidenceByUri(investigationId, item.uri.toString())
            if (existing != null) {
                skipped++
                continue
            }

            try {
                // 1. Extract EXIF metadata
                val exif = extractor.extract(
                    uri = item.uri,
                    mediaStoreDateTaken = item.dateTaken,
                    mediaStoreDateModified = item.dateModified
                )

                // 2. Compute bitstream SHA-256 hash for forensic integrity
                val hash = integrityService.computeSha256(item.uri)

                val altJson = exif.alternateTimestamps.entries.joinToString(
                    prefix = "{",
                    postfix = "}"
                ) { "\"${it.key}\":\"${it.value}\"" }

                val evidenceRecord = EvidenceRecordEntity(
                    UUID.randomUUID().toString(),
                    investigationId,
                    item.uri.toString(),
                    item.id,
                    item.displayName,
                    exif.captureTimestamp,
                    exif.captureTimestampSource,
                    altJson,
                    exif.latitude,
                    exif.longitude,
                    exif.altitude,
                    exif.cameraMake,
                    exif.cameraModel,
                    exif.imageWidth,
                    exif.imageHeight,
                    exif.orientation,
                    exif.software,
                    item.mimeType,
                    item.fileSize,
                    hash,
                    if (hash != null) System.currentTimeMillis() else null,
                    exif.extractionStatus,
                    exif.extractionError,
                    System.currentTimeMillis(),
                    false
                )

                // 3. Analyze against investigation parameters
                val analysis = CrimeSceneMatcher.analyze(investigation, evidenceRecord)

                newEvidenceRecords.add(evidenceRecord)
                newAnalysisResults.add(analysis)

                when (exif.extractionStatus) {
                    ExtractionStatus.SUCCESS -> success++
                    ExtractionStatus.PARTIAL -> partial++
                    else -> failed++
                }
            } catch (e: Exception) {
                failed++
            }
        }

        if (newEvidenceRecords.isNotEmpty()) {
            evidenceRecordDao.insertAll(newEvidenceRecords)
            analysisResultDao.insertAll(newAnalysisResults)
        }

        auditEventDao.insertEvent(
            AuditEventEntity(
                UUID.randomUUID().toString(),
                investigationId,
                null,
                AuditActionType.SCAN_COMPLETED.name,
                System.currentTimeMillis(),
                "Acquisition completed: $total examined, ${newEvidenceRecords.size} indexed, $skipped skipped duplicates, $failed failed."
            )
        )

        ScanSummary(
            totalFound = total,
            processedCount = processed,
            successCount = success,
            partialCount = partial,
            skippedDuplicates = skipped,
            failedCount = failed
        )
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        investigationDao.clearAll()
        evidenceRecordDao.clearAll()
        analysisResultDao.clearAll()
        auditEventDao.clearAll()
    }

    private data class MediaStoreCandidate(
        val id: Long,
        val uri: Uri,
        val displayName: String,
        val dateTaken: Long?,
        val dateModified: Long?,
        val mimeType: String,
        val fileSize: Long
    )
}
