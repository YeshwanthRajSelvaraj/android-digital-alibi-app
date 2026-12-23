package com.digitalalibi.chronologer.domain.reporting

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.ForensicClassification
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

data class GeneratedReport(
    val file: File,
    val mimeType: String,
    val title: String
)

class ForensicReportGenerator(private val context: Context) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US)

    /**
     * Generates a professional multi-page forensic PDF report.
     */
    fun generatePdfReport(
        investigation: InvestigationEntity,
        evidenceList: List<EvidenceRecordEntity>,
        resultsMap: Map<String, AnalysisResultEntity>
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 at 72dpi
        var pageNumber = 1

        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(18, 28, 45)
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val subtitlePaint = Paint().apply {
            color = Color.rgb(80, 95, 115)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val headerBarPaint = Paint().apply {
            color = Color.rgb(20, 30, 48)
            style = Paint.Style.FILL
        }

        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 9f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }

        val bodyBoldPaint = Paint().apply {
            color = Color.rgb(30, 40, 55)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val bodyRegularPaint = Paint().apply {
            color = Color.rgb(50, 60, 75)
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val monoPaint = Paint().apply {
            color = Color.rgb(60, 70, 85)
            textSize = 8f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }

        val accentAlertPaint = Paint().apply {
            color = Color.rgb(200, 35, 35)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = Color.rgb(220, 225, 230)
            strokeWidth = 1f
        }

        var y = 45f

        // Top Banner
        canvas.drawRect(35f, y, 560f, y + 24f, headerBarPaint)
        canvas.drawText("THE DIGITAL ALIBI — DIGITAL FORENSIC EXAMINATION REPORT", 45f, y + 16f, headerTextPaint)
        y += 42f

        // Document Title
        canvas.drawText("CRIME SCENE CHRONOLOGER EVIDENCE DOSSIER", 35f, y, titlePaint)
        y += 15f
        canvas.drawText("Generated: ${dateFormat.format(Date())} | Report ID: REP-${investigation.investigationId.takeLast(8)}", 35f, y, subtitlePaint)
        y += 18f
        canvas.drawLine(35f, y, 560f, y, linePaint)
        y += 18f

        // Case Specifications Section
        canvas.drawText("1. INVESTIGATION PARAMETERS", 35f, y, bodyBoldPaint)
        y += 14f
        canvas.drawText("Case Title: ${investigation.title}", 45f, y, bodyRegularPaint)
        y += 13f
        canvas.drawText("Case Reference: ${investigation.caseReference} | Status: ${investigation.status}", 45f, y, bodyRegularPaint)
        y += 13f
        val startStr = dateFormat.format(Date(investigation.incidentStart))
        val endStr = dateFormat.format(Date(investigation.incidentEnd))
        canvas.drawText("Incident Temporal Window: $startStr to $endStr", 45f, y, bodyRegularPaint)
        y += 13f
        canvas.drawText("Crime Scene Coordinates: Lat ${investigation.crimeSceneLatitude}, Lon ${investigation.crimeSceneLongitude}", 45f, y, bodyRegularPaint)
        y += 13f
        canvas.drawText("Proximity Tolerance Radius: ${investigation.radiusMeters.toInt()} meters", 45f, y, bodyRegularPaint)
        if (investigation.notes.isNotBlank()) {
            y += 13f
            canvas.drawText("Notes: ${investigation.notes.take(85)}", 45f, y, bodyRegularPaint)
        }
        y += 20f

        // Forensic Summary Statistics
        canvas.drawText("2. STATISTICAL METRICS OVERVIEW", 35f, y, bodyBoldPaint)
        y += 14f
        val dualMatches = resultsMap.values.count { it.classification == ForensicClassification.TIME_AND_LOCATION_MATCH }
        val timeMatches = resultsMap.values.count { it.classification == ForensicClassification.TIME_MATCH }
        val locMatches = resultsMap.values.count { it.classification == ForensicClassification.LOCATION_MATCH }
        val incomplete = resultsMap.values.count { it.classification == ForensicClassification.INCOMPLETE_METADATA }

        canvas.drawText("Total Photographic Items Analyzed: ${evidenceList.size}", 45f, y, bodyRegularPaint)
        y += 13f
        canvas.drawText("Dual Spatio-Temporal Matches: $dualMatches | Temporal Matches Only: $timeMatches", 45f, y, bodyRegularPaint)
        y += 13f
        canvas.drawText("Geographic Proximity Matches: $locMatches | Incomplete Metadata Items: $incomplete", 45f, y, bodyRegularPaint)
        y += 20f

        // Detailed Evidence Records Section
        canvas.drawText("3. DETAILED CHRONOLOGICAL EVIDENCE INVENTORY", 35f, y, bodyBoldPaint)
        y += 16f

        for ((index, item) in evidenceList.withIndex()) {
            if (y > 740f) {
                // End current page and start a new one
                canvas.drawText("Page $pageNumber", 520f, 820f, monoPaint)
                pdfDocument.finishPage(page)
                pageNumber++
                val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                page = pdfDocument.startPage(newPageInfo)
                canvas = page.canvas
                y = 45f
                canvas.drawText("THE DIGITAL ALIBI — EVIDENCE INVENTORY (CONT.)", 35f, y, bodyBoldPaint)
                y += 20f
            }

            val analysis = resultsMap[item.evidenceId]
            val classification = analysis?.classification ?: ForensicClassification.INCOMPLETE_METADATA

            canvas.drawRect(35f, y, 560f, y + 15f, Paint().apply { color = Color.rgb(240, 244, 248) })
            canvas.drawText("[Item #${index + 1}] ${item.displayName}", 40f, y + 11f, bodyBoldPaint)
            y += 22f

            val tsStr = item.captureTimestamp?.let { dateFormat.format(Date(it)) } ?: "UNAVAILABLE"
            canvas.drawText("Capture Time: $tsStr (Source: ${item.captureTimestampSource.name})", 45f, y, bodyRegularPaint)
            y += 12f

            val gpsStr = if (item.latitude != null && item.longitude != null) {
                val distStr = analysis?.calculatedDistanceMeters?.let { " (${String.format("%.1f", it)}m from scene)" } ?: ""
                "Lat: ${item.latitude}, Lon: ${item.longitude}$distStr"
            } else {
                "NO EMBEDDED GPS METADATA"
            }
            canvas.drawText("Coordinates: $gpsStr", 45f, y, bodyRegularPaint)
            y += 12f

            canvas.drawText("Forensic Classification: ${classification.label}", 45f, y, accentAlertPaint)
            y += 12f

            val sha = item.sha256?.take(48)?.let { "$it..." } ?: "HASH PENDING"
            canvas.drawText("SHA-256 Digest: $sha", 45f, y, monoPaint)
            y += 16f
        }

        // Forensic Limitations and Methodology
        if (y > 670f) {
            canvas.drawText("Page $pageNumber", 520f, 820f, monoPaint)
            pdfDocument.finishPage(page)
            pageNumber++
            val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
            page = pdfDocument.startPage(newPageInfo)
            canvas = page.canvas
            y = 45f
        }

        y += 10f
        canvas.drawText("4. METHODOLOGY & FORENSIC LIMITATIONS DISCLAIMER", 35f, y, bodyBoldPaint)
        y += 14f
        val disclaimers = listOf(
            "1. Media metadata extracted through Android MediaStore & AndroidX ExifInterface specifications.",
            "2. EXIF timestamp and GPS coordinates correlate device-stored files with spatio-temporal criteria.",
            "3. METADATA CORRELATION DOES NOT PROVE IDENTITY, PHYSICAL POSSESSION, OR GUILT.",
            "4. Embedded EXIF tags may be affected by device clock drift, social media stripping, or intentional tampering.",
            "5. SHA-256 digests establish bitstream integrity at the point of digital acquisition."
        )
        for (line in disclaimers) {
            canvas.drawText(line, 45f, y, bodyRegularPaint)
            y += 12f
        }

        canvas.drawText("Page $pageNumber", 520f, 820f, monoPaint)
        pdfDocument.finishPage(page)

        // Save PDF to cache/reports directory
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val pdfFile = File(reportsDir, "ForensicReport_${investigation.caseReference}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return pdfFile
    }

    /**
     * Generates a fully structured forensic JSON report.
     */
    fun generateJsonReport(
        investigation: InvestigationEntity,
        evidenceList: List<EvidenceRecordEntity>,
        resultsMap: Map<String, AnalysisResultEntity>
    ): File {
        val json = JSONObject().apply {
            put("reportMetadata", JSONObject().apply {
                put("generator", "The Digital Alibi - Crime Scene Chronologer")
                put("version", "1.0.0-FORENSIC")
                put("generatedAtUtc", System.currentTimeMillis())
                put("generatedAtFormatted", dateFormat.format(Date()))
            })

            put("investigation", JSONObject().apply {
                put("id", investigation.investigationId)
                put("title", investigation.title)
                put("caseReference", investigation.caseReference)
                put("notes", investigation.notes)
                put("status", investigation.status)
                put("parameters", JSONObject().apply {
                    put("crimeSceneLatitude", investigation.crimeSceneLatitude)
                    put("crimeSceneLongitude", investigation.crimeSceneLongitude)
                    put("radiusMeters", investigation.radiusMeters)
                    put("incidentStartEpochMs", investigation.incidentStart)
                    put("incidentEndEpochMs", investigation.incidentEnd)
                    put("incidentStartFormatted", dateFormat.format(Date(investigation.incidentStart)))
                    put("incidentEndFormatted", dateFormat.format(Date(investigation.incidentEnd)))
                })
            })

            val evidenceArray = JSONArray()
            for (item in evidenceList) {
                val analysis = resultsMap[item.evidenceId]
                val itemObj = JSONObject()
                itemObj.put("evidenceId", item.evidenceId)
                itemObj.put("displayName", item.displayName)
                itemObj.put("mediaUri", item.mediaUri)
                itemObj.put("isSimulated", item.isSimulated)

                val ts = item.captureTimestamp
                if (ts != null) {
                    itemObj.put("captureTimestamp", ts.toLong())
                    itemObj.put("captureTimestampFormatted", dateFormat.format(Date(ts)))
                } else {
                    itemObj.put("captureTimestamp", JSONObject.NULL)
                    itemObj.put("captureTimestampFormatted", JSONObject.NULL)
                }
                itemObj.put("captureTimestampSource", item.captureTimestampSource.name)

                val lat = item.latitude
                val lon = item.longitude
                if (lat != null && lon != null) {
                    itemObj.put("latitude", lat.toDouble())
                    itemObj.put("longitude", lon.toDouble())
                } else {
                    itemObj.put("latitude", JSONObject.NULL)
                    itemObj.put("longitude", JSONObject.NULL)
                }

                val alt = item.altitude
                if (alt != null) {
                    itemObj.put("altitudeMeters", alt.toDouble())
                } else {
                    itemObj.put("altitudeMeters", JSONObject.NULL)
                }

                itemObj.put("cameraMake", item.cameraMake ?: JSONObject.NULL)
                itemObj.put("cameraModel", item.cameraModel ?: JSONObject.NULL)
                itemObj.put("imageWidth", item.imageWidth)
                itemObj.put("imageHeight", item.imageHeight)
                itemObj.put("sha256", item.sha256 ?: JSONObject.NULL)
                itemObj.put("extractionStatus", item.extractionStatus.name)

                val analysisObj = JSONObject()
                analysisObj.put("timeMatch", analysis?.timeMatch?.name ?: "UNKNOWN")
                analysisObj.put("locationMatch", analysis?.locationMatch?.name ?: "UNKNOWN")
                val dist = analysis?.calculatedDistanceMeters
                if (dist != null) {
                    analysisObj.put("distanceMeters", dist.toDouble())
                } else {
                    analysisObj.put("distanceMeters", JSONObject.NULL)
                }
                analysisObj.put("classification", analysis?.classification?.name ?: "UNKNOWN")
                analysisObj.put("classificationLabel", analysis?.classification?.label ?: "")
                itemObj.put("analysis", analysisObj)

                evidenceArray.put(itemObj)
            }
            put("evidence", evidenceArray)

            put("forensicDisclaimer", "Metadata correlation indicates mathematical satisfaction of time and location queries. It does not establish suspect identity, device custody, or criminal liability.")
        }

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val jsonFile = File(reportsDir, "ForensicReport_${investigation.caseReference}_${System.currentTimeMillis()}.json")
        jsonFile.writeText(json.toString(2))
        return jsonFile
    }
}
