package com.digitalalibi.chronologer.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.data.model.LocationMatchStatus
import com.digitalalibi.chronologer.data.model.TimeMatchStatus
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val investigations: List<InvestigationEntity> = emptyList(),
    val activeInvestigation: InvestigationEntity? = null,
    val totalEvidenceCount: Int = 0,
    val withTimestampCount: Int = 0,
    val withGpsCount: Int = 0,
    val timeMatchCount: Int = 0,
    val locationMatchCount: Int = 0,
    val dualMatchCount: Int = 0,
    val recentFindings: List<Pair<EvidenceRecordEntity, AnalysisResultEntity?>> = emptyList(),
    val isDemoLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

class DashboardViewModel(
    private val repository: ForensicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _activeInvestigationId = MutableStateFlow<String?>(null)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllInvestigations().collectLatest { invList ->
                val activeId = _activeInvestigationId.value ?: invList.firstOrNull()?.investigationId
                val activeInv = invList.firstOrNull { it.investigationId == activeId } ?: invList.firstOrNull()

                _uiState.update { it.copy(investigations = invList, activeInvestigation = activeInv) }

                if (activeInv != null) {
                    observeInvestigationDetails(activeInv.investigationId)
                } else {
                    _uiState.update {
                        it.copy(
                            totalEvidenceCount = 0,
                            withTimestampCount = 0,
                            withGpsCount = 0,
                            timeMatchCount = 0,
                            locationMatchCount = 0,
                            dualMatchCount = 0,
                            recentFindings = emptyList()
                        )
                    }
                }
            }
        }
    }

    fun selectInvestigation(id: String) {
        _activeInvestigationId.value = id
        val inv = _uiState.value.investigations.firstOrNull { it.investigationId == id }
        _uiState.update { it.copy(activeInvestigation = inv) }
        observeInvestigationDetails(id)
    }

    private fun observeInvestigationDetails(investigationId: String) {
        viewModelScope.launch {
            combine(
                repository.getEvidenceForInvestigation(investigationId),
                repository.getAnalysisResults(investigationId)
            ) { evidenceList, resultsList ->
                val resultsMap = resultsList.associateBy { it.evidenceId }

                val withTs = evidenceList.count { it.captureTimestamp != null }
                val withGps = evidenceList.count { it.latitude != null && it.longitude != null }
                val timeMatches = resultsList.count { it.timeMatch == TimeMatchStatus.WITHIN_WINDOW }
                val locMatches = resultsList.count { it.locationMatch == LocationMatchStatus.WITHIN_RADIUS }
                val dualMatches = resultsList.count { it.classification == ForensicClassification.TIME_AND_LOCATION_MATCH }

                val recent = evidenceList.take(5).map { evidence ->
                    Pair(evidence, resultsMap[evidence.evidenceId])
                }

                val hasDemo = evidenceList.any { it.isSimulated }

                _uiState.update {
                    it.copy(
                        totalEvidenceCount = evidenceList.size,
                        withTimestampCount = withTs,
                        withGpsCount = withGps,
                        timeMatchCount = timeMatches,
                        locationMatchCount = locMatches,
                        dualMatchCount = dualMatches,
                        recentFindings = recent,
                        isDemoLoaded = hasDemo
                    )
                }
            }.collect()
        }
    }

    fun loadDemoDataset() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                repository.loadDemoDataset()
                _activeInvestigationId.value = "INV-2026-DEMO-01"
                _uiState.update { it.copy(userMessage = "Demo investigation and 6 simulated evidence records loaded successfully.") }
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Failed to load demo: ${e.message}") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _activeInvestigationId.value = null
            _uiState.update { it.copy(userMessage = "All investigation data purged.") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
