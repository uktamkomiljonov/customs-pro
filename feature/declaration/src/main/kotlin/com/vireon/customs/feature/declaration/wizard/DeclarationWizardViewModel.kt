package com.vireon.customs.feature.declaration.wizard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vireon.customs.core.analytics.AnalyticsTracker
import com.vireon.customs.core.analytics.Events
import com.vireon.customs.domain.model.*
import com.vireon.customs.domain.usecase.declaration.CreateDeclarationUseCase
import com.vireon.customs.domain.usecase.declaration.UpdateDeclarationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DeclarationWizardViewModel @Inject constructor(
    private val createDeclarationUseCase: CreateDeclarationUseCase,
    private val updateDeclarationUseCase: UpdateDeclarationUseCase,
    private val analyticsTracker: AnalyticsTracker,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val declarationId: String? = savedStateHandle.get<String>("declarationId")

    private val _uiState = MutableStateFlow(DeclarationWizardUiState())
    val uiState: StateFlow<DeclarationWizardUiState> = _uiState.asStateFlow()

    init {
        if (declarationId != null) {
            loadDeclaration(declarationId)
        } else {
            createNewDeclaration()
        }
        analyticsTracker.log("${Events.VIEW_DECL_STEP}_1")
    }

    private fun createNewDeclaration() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            createDeclarationUseCase(
                userId = "temp-user-id", // TODO: Get from auth
                direction = Direction.ENTRY,
                hasLuggage = true
            ).onSuccess { declaration ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        declarationId = declaration.id,
                        direction = declaration.direction,
                        hasLuggage = declaration.hasLuggage
                    )
                }
            }.onError { error ->
                Timber.e(error, "Failed to create declaration")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            }
        }
    }

    private fun loadDeclaration(id: String) {
        viewModelScope.launch {
            // TODO: Load existing declaration
            _uiState.update { it.copy(declarationId = id) }
        }
    }

    fun onEvent(event: WizardEvent) {
        when (event) {
            is WizardEvent.NextStep -> nextStep()
            is WizardEvent.PreviousStep -> previousStep()
            is WizardEvent.AddItem -> addItem(event.item)
            is WizardEvent.RemoveItem -> removeItem(event.itemId)
            is WizardEvent.UpdatePersonInfo -> updatePersonInfo(event.person)
            is WizardEvent.UpdateDirection -> updateDirection(event.direction)
            is WizardEvent.UpdatePurpose -> updatePurpose(event.purpose)
            is WizardEvent.UpdateVehicle -> updateVehicle(event.vehicle)
            is WizardEvent.SubmitDeclaration -> submitDeclaration()
        }
    }

    private fun nextStep() {
        val currentStep = _uiState.value.currentStep
        if (currentStep < 6 && validateStep(currentStep)) {
            _uiState.update { it.copy(currentStep = currentStep + 1) }
            analyticsTracker.log("${Events.VIEW_DECL_STEP}_${currentStep + 1}")
        }
    }

    private fun previousStep() {
        val currentStep = _uiState.value.currentStep
        if (currentStep > 1) {
            _uiState.update { it.copy(currentStep = currentStep - 1) }
        }
    }

    private fun validateStep(step: Int): Boolean {
        return when (step) {
            1 -> _uiState.value.items.isNotEmpty()
            2 -> true // Documents are optional
            3 -> _uiState.value.personInfo != null
            4 -> true // Customs data
            5 -> true // Payment
            else -> true
        }
    }

    private fun addItem(item: DeclarationItemDraft) {
        val items = _uiState.value.items.toMutableList()
        items.add(item)
        _uiState.update { it.copy(items = items) }

        analyticsTracker.log(
            "${Events.SUBMIT_DECL_STEP}_1",
            mapOf("action" to "add_item", "hs_code" to item.hsCode)
        )
    }

    private fun removeItem(itemId: String) {
        val items = _uiState.value.items.filterNot { it.id == itemId }
        _uiState.update { it.copy(items = items) }
    }

    private fun updatePersonInfo(person: PersonInfo) {
        _uiState.update { it.copy(personInfo = person) }
    }

    private fun updateDirection(direction: Direction) {
        _uiState.update { it.copy(direction = direction) }
    }

    private fun updatePurpose(purpose: TripPurpose) {
        _uiState.update { it.copy(purpose = purpose) }
    }

    private fun updateVehicle(vehicle: Vehicle?) {
        _uiState.update { it.copy(vehicle = vehicle) }
    }

    private fun submitDeclaration() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }

            try {
                // TODO: Call submit use case
                analyticsTracker.log("submit_declaration", mapOf(
                    "id" to _uiState.value.declarationId,
                    "items_count" to _uiState.value.items.size
                ))

                _uiState.update { it.copy(isSubmitting = false, isSubmitted = true) }
            } catch (e: Exception) {
                Timber.e(e, "Failed to submit declaration")
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = e.message ?: "Ошибка отправки"
                    )
                }
            }
        }
    }

    fun calculateProgress(): Float {
        var completed = 0f
        val total = 6f

        if (_uiState.value.items.isNotEmpty()) completed += 1f
        if (_uiState.value.documents.isNotEmpty()) completed += 1f
        if (_uiState.value.personInfo != null) completed += 1f
        if (_uiState.value.purpose != null) completed += 1f
        // Payment and submit steps

        return completed / total
    }
}

data class DeclarationWizardUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val currentStep: Int = 1,
    val declarationId: String? = null,
    val direction: Direction = Direction.ENTRY,
    val purpose: TripPurpose? = null,
    val hasLuggage: Boolean = true,
    val items: List<DeclarationItemDraft> = emptyList(),
    val documents: List<String> = emptyList(), // Document IDs
    val personInfo: PersonInfo? = null,
    val vehicle: Vehicle? = null,
    val error: String? = null
)

data class DeclarationItemDraft(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val hsCode: String,
    val quantity: Double,
    val unit: String,
    val valueUsd: Double,
    val grossWeightKg: Double? = null,
    val netWeightKg: Double? = null
)

sealed interface WizardEvent {
    object NextStep : WizardEvent
    object PreviousStep : WizardEvent
    data class AddItem(val item: DeclarationItemDraft) : WizardEvent
    data class RemoveItem(val itemId: String) : WizardEvent
    data class UpdatePersonInfo(val person: PersonInfo) : WizardEvent
    data class UpdateDirection(val direction: Direction) : WizardEvent
    data class UpdatePurpose(val purpose: TripPurpose) : WizardEvent
    data class UpdateVehicle(val vehicle: Vehicle?) : WizardEvent
    object SubmitDeclaration : WizardEvent
}