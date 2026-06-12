package com.vireon.customs.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vireon.customs.core.analytics.AnalyticsTracker
import com.vireon.customs.core.analytics.Events
import com.vireon.customs.domain.model.Declaration
import com.vireon.customs.domain.repository.DeclarationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val declarationRepository: DeclarationRepository,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
        analyticsTracker.log(Events.VIEW_HOME)
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            try {
                // TODO: Get actual user ID from auth
                val userId = "temp-user-id"

                declarationRepository.observeUserDeclarations(userId)
                    .map { declarations ->
                        HomeUiState.Success(
                            recentDeclarations = declarations.take(5),
                            hasDrafts = declarations.any { it.status.name == "DRAFT" }
                        )
                    }
                    .catch { e ->
                        Timber.e(e, "Failed to load home data")
                        _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
                    }
                    .collect { state ->
                        _uiState.value = state
                    }
            } catch (e: Exception) {
                Timber.e(e, "Failed to load home data")
                _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun onQuickCalcClick() {
        analyticsTracker.log(Events.TAP_QUICK_CALC)
    }

    fun onDeclarationClick(declarationId: String) {
        analyticsTracker.log("tap_declaration", mapOf("id" to declarationId))
    }

    fun retry() {
        _uiState.value = HomeUiState.Loading
        loadHomeData()
    }
}

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(
        val recentDeclarations: List<Declaration>,
        val hasDrafts: Boolean
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}