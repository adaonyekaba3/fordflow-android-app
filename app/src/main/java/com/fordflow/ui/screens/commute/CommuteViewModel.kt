package com.fordflow.ui.screens.commute

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fordflow.domain.model.Commute
import com.fordflow.domain.model.CommuteRoute
import com.fordflow.domain.model.TrafficCondition
import com.fordflow.domain.repository.CommuteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommuteUiState(
    val commutes: List<Commute> = emptyList(),
    val selectedCommute: Commute? = null,
    val currentRoute: CommuteRoute? = null,
    val isLoading: Boolean = false,
    val isCalculatingRoute: Boolean = false,
    val optimalDepartureTime: String? = null,
    val error: String? = null
)

@HiltViewModel
class CommuteViewModel @Inject constructor(
    private val commuteRepository: CommuteRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CommuteUiState())
    val uiState: StateFlow<CommuteUiState> = _uiState.asStateFlow()
    
    init {
        loadCommutes()
    }
    
    private fun loadCommutes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            commuteRepository.getCommutes()
                .collect { commutes ->
                    val selected = commutes.find { it.isDefault } ?: commutes.firstOrNull()
                    _uiState.update { 
                        it.copy(
                            commutes = commutes,
                            selectedCommute = selected,
                            isLoading = false
                        )
                    }
                    
                    selected?.let { calculateRoute(it) }
                }
        }
    }
    
    fun selectCommute(commute: Commute) {
        _uiState.update { it.copy(selectedCommute = commute) }
        calculateRoute(commute)
    }
    
    private fun calculateRoute(commute: Commute) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCalculatingRoute = true) }
            
            try {
                val routeResult = commuteRepository.calculateRoute(commute)
                val timeResult = commuteRepository.getOptimalDepartureTime(commute)
                
                routeResult.onSuccess { route ->
                    _uiState.update { 
                        it.copy(
                            currentRoute = route,
                            isCalculatingRoute = false
                        )
                    }
                }
                
                timeResult.onSuccess { time ->
                    _uiState.update { it.copy(optimalDepartureTime = time) }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = e.message,
                        isCalculatingRoute = false
                    )
                }
            }
        }
    }
    
    fun refreshRoute() {
        _uiState.value.selectedCommute?.let { calculateRoute(it) }
    }
}
