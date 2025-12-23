package com.fordflow.data.repository

import com.fordflow.domain.model.*
import com.fordflow.domain.repository.VehicleRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VehicleRepositoryImpl @Inject constructor() : VehicleRepository {
    
    private val _vehicles = MutableStateFlow(listOf(createMockVehicle()))
    
    override fun getVehicles(): Flow<List<Vehicle>> = _vehicles.asStateFlow()
    
    override fun getVehicleById(id: String): Flow<Vehicle?> = 
        _vehicles.map { vehicles -> vehicles.find { it.id == id } }
    
    override fun getVehicleStatus(vehicleId: String): Flow<VehicleStatus> =
        _vehicles.map { vehicles -> 
            vehicles.find { it.id == vehicleId }?.status ?: VehicleStatus()
        }
    
    override suspend fun updateVehicleStatus(vehicleId: String, status: VehicleStatus) {
        _vehicles.value = _vehicles.value.map { vehicle ->
            if (vehicle.id == vehicleId) vehicle.copy(status = status) else vehicle
        }
    }
    
    override suspend fun lockVehicle(vehicleId: String): Result<Boolean> {
        delay(1500) // Simulate API call
        updateVehicleStatus(
            vehicleId, 
            _vehicles.value.find { it.id == vehicleId }?.status?.copy(isLocked = true) ?: VehicleStatus()
        )
        return Result.success(true)
    }
    
    override suspend fun unlockVehicle(vehicleId: String): Result<Boolean> {
        delay(1500)
        updateVehicleStatus(
            vehicleId,
            _vehicles.value.find { it.id == vehicleId }?.status?.copy(isLocked = false) ?: VehicleStatus()
        )
        return Result.success(true)
    }
    
    override suspend fun startClimate(vehicleId: String, temperature: Int): Result<Boolean> {
        delay(2000)
        return Result.success(true)
    }
    
    override suspend fun stopClimate(vehicleId: String): Result<Boolean> {
        delay(1000)
        return Result.success(true)
    }
    
    override suspend fun refreshVehicleData(vehicleId: String) {
        delay(1000)
        // Simulate refreshing with slightly updated values
        val current = _vehicles.value.find { it.id == vehicleId } ?: return
        val updatedStatus = current.status.copy(
            lastUpdated = System.currentTimeMillis(),
            fuelLevel = (current.status.fuelLevel - 1).coerceAtLeast(0)
        )
        updateVehicleStatus(vehicleId, updatedStatus)
    }
    
    private fun createMockVehicle(): Vehicle = Vehicle(
        id = "ford-001",
        name = "My F-150",
        model = "F-150 Lightning",
        year = 2024,
        vin = "1FTFW1E88NFA00001",
        licensePlate = "FORD EV",
        color = "Antimatter Blue",
        fuelType = FuelType.ELECTRIC,
        currentMileage = 12450,
        status = VehicleStatus(
            batteryLevel = 78,
            fuelLevel = 78, // For EVs, this mirrors battery
            tirePressure = TirePressure(
                frontLeft = 35,
                frontRight = 35,
                rearLeft = 34,
                rearRight = 35,
                recommendedPsi = 35
            ),
            oilLife = 100, // EVs don't need oil changes
            isLocked = true,
            isEngineRunning = false,
            range = 245,
            location = VehicleLocation(
                latitude = 42.3601,
                longitude = -71.0589,
                address = "123 Main Street, Boston, MA"
            )
        )
    )
}
