package com.vireon.customs.feature.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vireon.customs.core.analytics.AnalyticsTracker
import com.vireon.customs.core.analytics.Events
import com.vireon.customs.domain.usecase.calculator.CalculateDutyUseCase
import com.vireon.customs.domain.usecase.calculator.CalculationBreakdown
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class CalcViewModel @Inject constructor(
    private val calculateDutyUseCase: CalculateDutyUseCase,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalcUiState())
    val uiState: StateFlow<CalcUiState> = _uiState.asStateFlow()

    init {
        analyticsTracker.log(Events.VIEW_CALC)
    }

    fun onEvent(event: CalcUiEvent) {
        when (event) {
            is CalcUiEvent.UpdateValueUsd -> updateValueUsd(event.value)
            is CalcUiEvent.UpdateCurrency -> updateCurrency(event.currency)
            is CalcUiEvent.UpdateHsCode -> updateHsCode(event.code)
            is CalcUiEvent.UpdateDate -> updateDate(event.date)
            is CalcUiEvent.UpdateIncoterm -> updateIncoterm(event.incoterm)
            is CalcUiEvent.UpdateOriginCountry -> updateOriginCountry(event.country)
            is CalcUiEvent.NextStep -> nextStep()
            is CalcUiEvent.PreviousStep -> previousStep()
            is CalcUiEvent.Calculate -> calculate()
        }
    }

    private fun updateValueUsd(value: String) {
        _uiState.update { it.copy(valueUsd = value) }
    }

    private fun updateCurrency(currency: String) {
        _uiState.update { it.copy(currency = currency) }
    }

    private fun updateHsCode(code: String) {
        _uiState.update { it.copy(hsCode = code) }
    }

    private fun updateDate(date: String) {
        _uiState.update { it.copy(date = date) }
    }

    private fun updateIncoterm(incoterm: String) {
        _uiState.update { it.copy(incoterm = incoterm) }
    }

    private fun updateOriginCountry(country: String) {
        _uiState.update { it.copy(originCountry = country) }
    }

    private fun nextStep() {
        val currentStep = _uiState.value.currentStep
        if (currentStep < 3) {
            _uiState.update { it.copy(currentStep = currentStep + 1) }
        }
    }

    private fun previousStep() {
        val currentStep = _uiState.value.currentStep
        if (currentStep > 1) {
            _uiState.update { it.copy(currentStep = currentStep - 1) }
        }
    }

    private fun calculate() {
        val state = _uiState.value

        if (!validateInputs(state)) {
            _uiState.update { it.copy(error = "Заполните все обязательные поля") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCalculating = true, error = null) }

            try {
                val result = calculateDutyUseCase(
                    hsCode = state.hsCode,
                    valueUsd = state.valueUsd.toDoubleOrNull() ?: 0.0,
                    currency = state.currency,
                    date = state.date
                )

                result.onSuccess { breakdown ->
                    analyticsTracker.log(
                        Events.SUBMIT_CALC,
                        mapOf(
                            "has_hs" to state.hsCode.isNotBlank(),
                            "incoterm" to state.incoterm,
                            "origin" to state.originCountry
                        )
                    )
                    _uiState.update {
                        it.copy(
                            isCalculating = false,
                            breakdown = breakdown,
                            currentStep = 3
                        )
                    }
                }.onError { error ->
                    Timber.e(error, "Calculation failed")
                    _uiState.update {
                        it.copy(
                            isCalculating = false,
                            error = error.message ?: "Ошибка расчёта"
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Calculation failed")
                _uiState.update {
                    it.copy(
                        isCalculating = false,
                        error = e.message ?: "Ошибка расчёта"
                    )
                }
            }
        }
    }

    private fun validateInputs(state: CalcUiState): Boolean {
        return state.valueUsd.toDoubleOrNull() != null &&
                state.valueUsd.toDouble() > 0 &&
                state.currency.isNotBlank() &&
                state.date.isNotBlank() &&
                state.hsCode.isNotBlank()
    }
}

data class CalcUiState(
    val currentStep: Int = 1,
    val valueUsd: String = "",
    val currency: String = "USD",
    val incoterm: String = "CIF",
    val originCountry: String = "",
    val hsCode: String = "",
    val date: String = "",
    val isCalculating: Boolean = false,
    val breakdown: CalculationBreakdown? = null,
    val error: String? = null
)

sealed interface CalcUiEvent {
    data class UpdateValueUsd(val value: String) : CalcUiEvent
    data class UpdateCurrency(val currency: String) : CalcUiEvent
    data class UpdateHsCode(val code: String) : CalcUiEvent
    data class UpdateDate(val date: String) : CalcUiEvent
    data class UpdateIncoterm(val incoterm: String) : CalcUiEvent
    data class UpdateOriginCountry(val country: String) : CalcUiEvent
    object NextStep : CalcUiEvent
    object PreviousStep : CalcUiEvent
    object Calculate : CalcUiEvent
}