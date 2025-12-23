package com.fordflow.ui.screens.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fordflow.domain.model.MaintenanceHistory
import com.fordflow.domain.model.MaintenanceItem
import com.fordflow.domain.model.MaintenanceStatus
import com.fordflow.domain.model.ServiceCenter
import com.fordflow.domain.repository.MaintenanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaintenanceUiState(
    val maintenanceItems: List<MaintenanceItem> = emptyList(),
    val overdueItems: List<MaintenanceItem> = emptyList(),
    val upcomingItems: List<MaintenanceItem> = emptyList(),
    val history: List<MaintenanceHistory> = emptyList(),
    val nearbyServiceCenters: List<ServiceCenter> = emptyList(),
    val selectedItem: MaintenanceItem? = null,
    val isLoading: Boolean = false,
    val isLoadingCenters: Boolean = false,
    val showScheduleDialog: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MaintenanceViewModel @Inject constructor(
    private val maintenanceRepository: MaintenanceRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MaintenanceUiState())
    val uiState: StateFlow<MaintenanceUiState> = _uiState.asStateFlow()
    
    private val vehicleId = "ford-001" // In production, get from selected vehicle
    
    init {
        loadMaintenanceData()
    }
    
    private fun loadMaintenanceData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            maintenanceRepository.getMaintenanceItems(vehicleId)
                .collect { items ->
                    _uiState.update { state ->
                        state.copy(
                            maintenanceItems = items,
                            overdueItems = items.filter { it.status == MaintenanceStatus.OVERDUE },
                            upcomingItems = items.filter { 
                                it.status in listOf(
                                    MaintenanceStatus.DUE_SOON,
                                    MaintenanceStatus.UPCOMING
                                )
                            },
                            isLoading = false
                        )
                    }
                }
        }
        
        viewModelScope.launch {
            maintenanceRepository.getMaintenanceHistory(vehicleId)
                .collect { history ->
                    _uiState.update { it.copy(history = history) }
                }
        }
    }
    
    fun selectItem(item: MaintenanceItem) {
        _uiState.update { it.copy(selectedItem = item, showScheduleDialog = true) }
        loadNearbyServiceCenters()
    }
    
    fun dismissDialog() {
        _uiState.update { it.copy(showScheduleDialog = false, selectedItem = null) }
    }
    
    private fun loadNearbyServiceCenters() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCenters = true) }
            
            // Use mock location (Boston area)
            val result = maintenanceRepository.findNearbyServiceCenters(42.3601, -71.0589)
            
            result.onSuccess { centers ->
                _uiState.update { 
                    it.copy(
                        nearbyServiceCenters = centers,
                        isLoadingCenters = false
                    )
                }
            }.onFailure { error ->
                _uiState.update { 
                    it.copy(
                        error = error.message,
                        isLoadingCenters = false
                    )
                }
            }
        }
    }
    
    fun scheduleService(serviceCenter: ServiceCenter, date: String, time: String) {
        viewModelScope.launch {
            val item = _uiState.value.selectedItem ?: return@launch
            
            val result = maintenanceRepository.scheduleService(
                maintenanceId = item.id,
                serviceCenter = serviceCenter,
                date = date,
                time = time
            )
            
            result.onSuccess {
                dismissDialog()
            }.onFailure { error ->
                _uiState.update { it.copy(error = error.message) }
            }
        }
    }
    
    fun dismissMaintenance(item: MaintenanceItem) {
        viewModelScope.launch {
            maintenanceRepository.dismissMaintenance(item.id)
        }
    }
}
