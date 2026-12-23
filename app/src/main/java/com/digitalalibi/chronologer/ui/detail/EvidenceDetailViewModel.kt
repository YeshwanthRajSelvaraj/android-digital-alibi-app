package com.digitalalibi.chronologer.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalalibi.chronologer.data.local.entity.AnalysisResultEntity
import com.digitalalibi.chronologer.data.local.entity.EvidenceRecordEntity
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import com.digitalalibi.chronologer.domain.integrity.IntegrityVerificationResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class EvidenceDetailUiState(
    val evidence: EvidenceRecordEntity? = null,
    val analysis: AnalysisResultEntity? = null,
    val investigation: InvestigationEntity? = null,
    val integrityResult: IntegrityVerificationResult? = null,
    val isVerifyingIntegrity: Boolean = false,
    val feedbackMessage: String? = null
)

class EvidenceDetailViewModel(
    private val evidenceId: String,
    private val repository: ForensicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EvidenceDetailUiState())
    val uiState: StateFlow<EvidenceDetailUiState> = _uiState.asStateFlow()

    init {
        loadEvidence()
    }

    private fun loadEvidence() {
        viewModelScope.launch {
            repository.getEvidenceById(evidenceId).collectLatest { ev ->
                _uiState.update { it.copy(evidence = ev) }
                if (ev != null) {
                    val inv = repository.getInvestigationDirect(ev.investigationId)
                    val result = repository.getAnalysisResultForEvidence(ev.investigationId, ev.evidenceId)
                    _uiState.update { it.copy(investigation = inv, analysis = result) }
                }
            }
        }
    }

    fun verifyIntegrity() {
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingIntegrity = true) }
            val res = repository.verifyIntegrity(evidenceId)
            _uiState.update {
                it.copy(
                    isVerifyingIntegrity = false,
                    integrityResult = res,
                    feedbackMessage = res.message
                )
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
