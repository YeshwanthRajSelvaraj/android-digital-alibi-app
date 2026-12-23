package com.digitalalibi.chronologer.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.model.ForensicClassification
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ResultsUiState(
    val investigation: InvestigationEntity? = null,
    val totalCount: Int = 0,
    val dualMatches: List<Pair<EvidenceRecordEntity, AnalysisResultEntity>> = emptyList(),
    val timeMatches: List<Pair<EvidenceRecordEntity, AnalysisResultEntity>> = emptyList(),
    val locationMatches: List<Pair<EvidenceRecordEntity, AnalysisResultEntity>> = emptyList(),
    val incompleteMetadata: List<Pair<EvidenceRecordEntity, AnalysisResultEntity>> = emptyList(),
    val noMatches: List<Pair<EvidenceRecordEntity, AnalysisResultEntity>> = emptyList()
)

class InvestigationResultsViewModel(
    private val repository: ForensicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultsUiState())
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllInvestigations().collectLatest { list ->
                val current = list.firstOrNull()
                _uiState.update { it.copy(investigation = current) }
                if (current != null) {
                    observeResults(current.investigationId)
                }
            }
        }
    }

    private fun observeResults(investigationId: String) {
        viewModelScope.launch {
            combine(
                repository.getEvidenceForInvestigation(investigationId),
                repository.getAnalysisResults(investigationId)
            ) { evidenceList, resultsList ->
                val resultsMap = resultsList.associateBy { it.evidenceId }

                val dual = mutableListOf<Pair<EvidenceRecordEntity, AnalysisResultEntity>>()
                val timeOnly = mutableListOf<Pair<EvidenceRecordEntity, AnalysisResultEntity>>()
                val locOnly = mutableListOf<Pair<EvidenceRecordEntity, AnalysisResultEntity>>()
                val incomplete = mutableListOf<Pair<EvidenceRecordEntity, AnalysisResultEntity>>()
                val noMatch = mutableListOf<Pair<EvidenceRecordEntity, AnalysisResultEntity>>()

                for (ev in evidenceList) {
                    val res = resultsMap[ev.evidenceId]
                    if (res != null) {
                        when (res.classification) {
                            ForensicClassification.TIME_AND_LOCATION_MATCH -> dual.add(Pair(ev, res))
                            ForensicClassification.TIME_MATCH -> timeOnly.add(Pair(ev, res))
                            ForensicClassification.LOCATION_MATCH -> locOnly.add(Pair(ev, res))
                            ForensicClassification.INCOMPLETE_METADATA -> incomplete.add(Pair(ev, res))
                            ForensicClassification.NO_MATCH -> noMatch.add(Pair(ev, res))
                        }
                    }
                }

                _uiState.update {
                    it.copy(
                        totalCount = evidenceList.size,
                        dualMatches = dual,
                        timeMatches = timeOnly,
                        locationMatches = locOnly,
                        incompleteMetadata = incomplete,
                        noMatches = noMatch
                    )
                }
            }.collect()
        }
    }
}
