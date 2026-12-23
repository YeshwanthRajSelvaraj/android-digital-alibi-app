package com.digitalalibi.chronologer.ui.investigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalalibi.chronologer.data.local.entity.InvestigationEntity
import com.digitalalibi.chronologer.data.repository.ForensicRepository
import com.digitalalibi.chronologer.domain.matcher.CrimeSceneMatcher
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class InvestigationUiState(
    val investigations: List<InvestigationEntity> = emptyList(),
    val showCreateDialog: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class InvestigationViewModel(
    private val repository: ForensicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvestigationUiState())
    val uiState: StateFlow<InvestigationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllInvestigations().collectLatest { list ->
                _uiState.update { it.copy(investigations = list) }
            }
        }
    }

    fun openCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = true, errorMessage = null) }
    }

    fun closeCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = false, errorMessage = null) }
    }

    fun createInvestigation(
        title: String,
        caseReference: String,
        notes: String,
        latitudeStr: String,
        longitudeStr: String,
        incidentStart: Long,
        incidentEnd: Long,
        radiusStr: String
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Case title cannot be empty.") }
            return
        }
        if (caseReference.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Case reference identifier is required.") }
            return
        }

        val lat = latitudeStr.toDoubleOrNull()
        val lon = longitudeStr.toDoubleOrNull()
        if (lat == null || lon == null || !CrimeSceneMatcher.isValidCoordinate(lat, lon)) {
            _uiState.update { it.copy(errorMessage = "Coordinates invalid. Latitude must be -90..90 and Longitude -180..180.") }
            return
        }

        if (incidentStart >= incidentEnd) {
            _uiState.update { it.copy(errorMessage = "Incident start timestamp must be strictly earlier than end timestamp.") }
            return
        }

        val radius = radiusStr.toDoubleOrNull()
        if (radius == null || radius <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Proximity radius must be a positive number of meters.") }
            return
        }

        viewModelScope.launch {
            val newInv = InvestigationEntity(
                "INV-${UUID.randomUUID().toString().take(8).uppercase()}",
                title.trim(),
                caseReference.trim(),
                notes.trim(),
                lat,
                lon,
                incidentStart,
                incidentEnd,
                radius,
                System.currentTimeMillis(),
                System.currentTimeMillis(),
                "ACTIVE"
            )
            repository.saveInvestigation(newInv)
            _uiState.update {
                it.copy(
                    showCreateDialog = false,
                    errorMessage = null,
                    successMessage = "Investigation ${newInv.caseReference} created successfully."
                )
            }
        }
    }

    fun deleteInvestigation(id: String) {
        viewModelScope.launch {
            repository.deleteInvestigation(id)
            _uiState.update { it.copy(successMessage = "Investigation deleted.") }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
