package com.digitalalibi.chronologer.ui.reports

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalalibi.chronologer.data.local.entity.AuditEventEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.AuditActionType
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import com.digitalalibi.chronologer.domain.reporting.ForensicReportGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

data class ReportsUiState(
    val activeInvestigation: InvestigationEntity? = null,
    val auditEvents: List<AuditEventEntity> = emptyList(),
    val isGeneratingPdf: Boolean = false,
    val isGeneratingJson: Boolean = false,
    val lastGeneratedPdf: File? = null,
    val lastGeneratedJson: File? = null,
    val userMessage: String? = null
)

class ReportsViewModel(
    private val context: Context,
    private val repository: ForensicRepository,
    private val reportGenerator: ForensicReportGenerator = ForensicReportGenerator(context)
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllInvestigations().collectLatest { list ->
                val current = list.firstOrNull()
                _uiState.update { it.copy(activeInvestigation = current) }
                if (current != null) {
                    repository.getAuditEvents(current.investigationId).collectLatest { events ->
                        _uiState.update { it.copy(auditEvents = events) }
                    }
                }
            }
        }
    }

    fun generatePdf(onReady: (File) -> Unit) {
        val inv = _uiState.value.activeInvestigation ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val evidenceList = repository.getEvidenceListDirect(inv.investigationId)
                val results = repository.getAnalysisResultsDirect(inv.investigationId).associateBy { it.evidenceId }

                val file = reportGenerator.generatePdfReport(inv, evidenceList, results)

                repository.recordAuditEvent(
                    AuditEventEntity(
                        UUID.randomUUID().toString(),
                        inv.investigationId,
                        null,
                        AuditActionType.REPORT_EXPORTED_PDF.name,
                        System.currentTimeMillis(),
                        "Forensic PDF dossier generated: ${file.name} (${file.length()} bytes)"
                    )
                )

                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        lastGeneratedPdf = file,
                        userMessage = "PDF Report generated: ${file.name}"
                    )
                }
                onReady(file)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        userMessage = "Failed to generate PDF: ${e.message}"
                    )
                }
            }
        }
    }

    fun generateJson(onReady: (File) -> Unit) {
        val inv = _uiState.value.activeInvestigation ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingJson = true) }
            try {
                val evidenceList = repository.getEvidenceListDirect(inv.investigationId)
                val results = repository.getAnalysisResultsDirect(inv.investigationId).associateBy { it.evidenceId }

                val file = reportGenerator.generateJsonReport(inv, evidenceList, results)

                repository.recordAuditEvent(
                    AuditEventEntity(
                        UUID.randomUUID().toString(),
                        inv.investigationId,
                        null,
                        AuditActionType.REPORT_EXPORTED_JSON.name,
                        System.currentTimeMillis(),
                        "Forensic JSON dossier exported: ${file.name} (${file.length()} bytes)"
                    )
                )

                _uiState.update {
                    it.copy(
                        isGeneratingJson = false,
                        lastGeneratedJson = file,
                        userMessage = "JSON Report exported: ${file.name}"
                    )
                }
                onReady(file)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGeneratingJson = false,
                        userMessage = "Failed to generate JSON: ${e.message}"
                    )
                }
            }
        }
    }

    fun shareFile(file: File, mimeType: String) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "com.digitalalibi.chronologer.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Forensic Examination Report - ${file.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Export Forensic Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            _uiState.update { it.copy(userMessage = "Sharing failed: ${e.message}") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
