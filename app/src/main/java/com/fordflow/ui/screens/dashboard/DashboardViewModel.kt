package com.fordflow.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fordflow.domain.model.*
import com.fordflow.domain.repository.CommuteRepository
import com.fordflow.domain.repository.MaintenanceRepository
import com.fordflow.domain.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val vehicle: Vehicle? = null,
    val currentRoute: CommuteRoute? = null,
    val upcomingMaintenance: List<MaintenanceItem> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLockLoading: Boolean = false,
    val isClimateLoading: Boolean = false,
    val error: String? = null,
    val greeting: String = "Good morning",
    val aiSuggestion: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val commuteRepository: CommuteRepository,
    private val maintenanceRepository: MaintenanceRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadDashboardData()
        updateGreeting()
    }
    
    private fun loadDashboardData() {
        // Load vehicle data
        viewModelScope.launch {
            vehicleRepository.getVehicles()
                .collect { vehicles ->
                    val vehicle = vehicles.firstOrNull()
                    _uiState.update { it.copy(vehicle = vehicle) }
                    
                    // Generate AI suggestion based on vehicle state
                    vehicle?.let { generateAiSuggestion(it) }
                }
        }
        
        // Load route data
        viewModelScope.launch {
            commuteRepository.getDefaultCommute()
                .filterNotNull()
                .flatMapLatest { commute ->
                    commuteRepository.getRouteUpdates(commute.id)
                }
                .collect { route ->
                    _uiState.update { it.copy(currentRoute = route) }
                }
        }
        
        // Load maintenance data
        viewModelScope.launch {
            val vehicleId = "ford-001" // In production, get from selected vehicle
            maintenanceRepository.getUpcomingMaintenance(vehicleId)
                .collect { items ->
                    _uiState.update { 
                        it.copy(upcomingMaintenance = items.take(3)) 
                    }
                }
        }
    }
    
    private fun updateGreeting() {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        _uiState.update { it.copy(greeting = greeting) }
    }
    
    private fun generateAiSuggestion(vehicle: Vehicle) {
        val suggestions = mutableListOf<String>()
        
        // Check battery/fuel level
        if (vehicle.status.fuelLevel < 25) {
            suggestions.add("Your ${if (vehicle.fuelType == FuelType.ELECTRIC) "battery" else "fuel"} is running low. I found a nearby ${if (vehicle.fuelType == FuelType.ELECTRIC) "charging station" else "gas station"} on your commute route.")
        }
        
        // Check tire pressure
        val tires = vehicle.status.tirePressure
        val lowTire = listOf(tires.frontLeft, tires.frontRight, tires.rearLeft, tires.rearRight)
            .any { it < tires.recommendedPsi - 3 }
        if (lowTire) {
            suggestions.add("One of your tires is slightly low on pressure. Consider checking it before your next trip.")
        }
        
        // Default suggestion
        if (suggestions.isEmpty()) {
            suggestions.add("All systems look good! Your ${vehicle.model} is ready for your commute.")
        }
        
        _uiState.update { it.copy(aiSuggestion = suggestions.first()) }
    }
    
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                val vehicleId = _uiState.value.vehicle?.id ?: return@launch
                vehicleRepository.refreshVehicleData(vehicleId)
                
                // Recalculate route
                commuteRepository.getDefaultCommute().first()?.let { commute ->
                    commuteRepository.calculateRoute(commute)
                }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }
    
    fun toggleLock() {
        viewModelScope.launch {
            val vehicle = _uiState.value.vehicle ?: return@launch
            _uiState.update { it.copy(isLockLoading = true) }
            
            try {
                if (vehicle.status.isLocked) {
                    vehicleRepository.unlockVehicle(vehicle.id)
                } else {
                    vehicleRepository.lockVehicle(vehicle.id)
                }
            } finally {
                _uiState.update { it.copy(isLockLoading = false) }
            }
        }
    }
    
    fun toggleClimate() {
        viewModelScope.launch {
            val vehicle = _uiState.value.vehicle ?: return@launch
            _uiState.update { it.copy(isClimateLoading = true) }
            
            try {
                // Toggle climate (simplified)
                vehicleRepository.startClimate(vehicle.id, 72)
            } finally {
                _uiState.update { it.copy(isClimateLoading = false) }
            }
        }
    }
    
    fun dismissAiSuggestion() {
        _uiState.update { it.copy(aiSuggestion = null) }
    }
}
