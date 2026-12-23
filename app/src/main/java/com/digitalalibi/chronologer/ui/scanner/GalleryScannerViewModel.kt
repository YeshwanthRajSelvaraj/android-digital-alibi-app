package com.digitalalibi.chronologer.ui.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import com.digitalalibi.chronologer.data.repository.ScanSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ScannerUiState(
    val activeInvestigation: InvestigationEntity? = null,
    val isScanning: Boolean = false,
    val totalFound: Int = 0,
    val processedCount: Int = 0,
    val currentFileName: String = "",
    val scanSummary: ScanSummary? = null,
    val scanError: String? = null
)

class GalleryScannerViewModel(
    private val repository: ForensicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null

    init {
        viewModelScope.launch {
            repository.getAllInvestigations().collectLatest { list ->
                val current = list.firstOrNull()
                _uiState.update { it.copy(activeInvestigation = current) }
            }
        }
    }

    fun startScan() {
        val investigation = _uiState.value.activeInvestigation
        if (investigation == null) {
            _uiState.update { it.copy(scanError = "No active investigation selected. Please create or select an investigation first.") }
            return
        }

        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    totalFound = 0,
                    processedCount = 0,
                    currentFileName = "Initializing MediaStore query...",
                    scanSummary = null,
                    scanError = null
                )
            }

            try {
                val summary = repository.scanMediaStore(
                    investigationId = investigation.investigationId,
                    onProgress = { processed, total, name ->
                        _uiState.update {
                            it.copy(
                                totalFound = total,
                                processedCount = processed,
                                currentFileName = name
                            )
                        }
                    }
                )

                _uiState.update {
                    it.copy(
                        isScanning = false,
                        scanSummary = summary,
                        currentFileName = "Acquisition Complete."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        scanError = "Acquisition error: ${e.message}"
                    )
                }
            }
        }
    }

    fun cancelScan() {
        scanJob?.cancel()
        _uiState.update {
            it.copy(
                isScanning = false,
                currentFileName = "Acquisition aborted by investigator."
            )
        }
    }
}
