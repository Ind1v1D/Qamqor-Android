package com.example.qamqorapp.presentation.facts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.repository.SettingsRepository
import com.example.qamqorapp.domain.usecase.GetPetFactsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PetFactsUiState {
    data object Loading : PetFactsUiState
    data object Empty : PetFactsUiState
    data class Success(
        val facts: List<PetFact>,
        val isFromCache: Boolean = false,
    ) : PetFactsUiState
    data class Error(val message: String) : PetFactsUiState
}

class PetFactsViewModel(
    private val getPetFacts: GetPetFactsUseCase,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PetFactsUiState>(PetFactsUiState.Loading)
    val uiState: StateFlow<PetFactsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            settings.language.collect { language ->
                loadFactsFor(language)
            }
        }
    }

    fun loadFacts() {
        loadFactsFor(settings.language.value)
    }

    private fun loadFactsFor(language: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = PetFactsUiState.Loading

            try {
                val result = getPetFacts(language)
                _uiState.value = if (result.facts.isEmpty()) {
                    PetFactsUiState.Empty
                } else {
                    PetFactsUiState.Success(
                        facts = result.facts,
                        isFromCache = result.isFromCache,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PetFactsUiState.Error(e.message.orEmpty())
            }
        }
    }
}
