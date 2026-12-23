package com.digitalalibi.chronologer.ui.timeline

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

enum class TimelineSortOrder(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First"),
    CLOSEST_DISTANCE("Closest to Scene")
}

data class TimelineUiState(
    val activeInvestigation: InvestigationEntity? = null,
    val allEvidence: List<EvidenceRecordEntity> = emptyList(),
    val filteredEvidence: List<Pair<EvidenceRecordEntity, AnalysisResultEntity?>> = emptyList(),
    val searchQuery: String = "",
    val selectedClassification: ForensicClassification? = null,
    val timeFilter: TimeMatchStatus? = null,
    val locationFilter: LocationMatchStatus? = null,
    val sortOrder: TimelineSortOrder = TimelineSortOrder.NEWEST_FIRST,
    val showFilterSheet: Boolean = false
)

class EvidenceTimelineViewModel(
    private val repository: ForensicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    private var rawEvidence: List<EvidenceRecordEntity> = emptyList()
    private var rawResults: Map<String, AnalysisResultEntity> = emptyMap()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllInvestigations().collectLatest { list ->
                val current = list.firstOrNull()
                _uiState.update { it.copy(activeInvestigation = current) }
                if (current != null) {
                    observeEvidence(current.investigationId)
                }
            }
        }
    }

    private fun observeEvidence(investigationId: String) {
        viewModelScope.launch {
            combine(
                repository.getEvidenceForInvestigation(investigationId),
                repository.getAnalysisResults(investigationId)
            ) { evidenceList, resultsList ->
                rawEvidence = evidenceList
                rawResults = resultsList.associateBy { it.evidenceId }
                applyFilters()
            }.collect()
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setClassificationFilter(classification: ForensicClassification?) {
        _uiState.update { it.copy(selectedClassification = classification) }
        applyFilters()
    }

    fun setTimeFilter(filter: TimeMatchStatus?) {
        _uiState.update { it.copy(timeFilter = filter) }
        applyFilters()
    }

    fun setLocationFilter(filter: LocationMatchStatus?) {
        _uiState.update { it.copy(locationFilter = filter) }
        applyFilters()
    }

    fun setSortOrder(order: TimelineSortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
        applyFilters()
    }

    fun toggleFilterSheet(show: Boolean) {
        _uiState.update { it.copy(showFilterSheet = show) }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedClassification = null,
                timeFilter = null,
                locationFilter = null,
                sortOrder = TimelineSortOrder.NEWEST_FIRST,
                showFilterSheet = false
            )
        }
        applyFilters()
    }

    private fun applyFilters() {
        val q = _uiState.value.searchQuery.lowercase().trim()
        val classFilter = _uiState.value.selectedClassification
        val tFilter = _uiState.value.timeFilter
        val lFilter = _uiState.value.locationFilter
        val sort = _uiState.value.sortOrder

        val filtered = rawEvidence.filter { item ->
            val analysis = rawResults[item.evidenceId]

            // Search query matches filename or camera info
            val matchesQuery = q.isEmpty() ||
                    item.displayName.lowercase().contains(q) ||
                    (item.cameraMake?.lowercase()?.contains(q) == true) ||
                    (item.cameraModel?.lowercase()?.contains(q) == true)

            // Classification filter
            val matchesClass = classFilter == null || analysis?.classification == classFilter

            // Time match filter
            val matchesTime = tFilter == null || analysis?.timeMatch == tFilter

            // Location match filter
            val matchesLoc = lFilter == null || analysis?.locationMatch == lFilter

            matchesQuery && matchesClass && matchesTime && matchesLoc
        }.map { item ->
            Pair(item, rawResults[item.evidenceId])
        }

        val sorted = when (sort) {
            TimelineSortOrder.NEWEST_FIRST -> filtered.sortedByDescending { it.first.captureTimestamp ?: 0L }
            TimelineSortOrder.OLDEST_FIRST -> filtered.sortedBy { it.first.captureTimestamp ?: Long.MAX_VALUE }
            TimelineSortOrder.CLOSEST_DISTANCE -> filtered.sortedBy { it.second?.calculatedDistanceMeters ?: Double.MAX_VALUE }
        }

        _uiState.update {
            it.copy(
                allEvidence = rawEvidence,
                filteredEvidence = sorted
            )
        }
    }
}
