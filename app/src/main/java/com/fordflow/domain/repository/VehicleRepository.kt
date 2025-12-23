package com.fordflow.domain.repository

import com.fordflow.domain.model.Vehicle
import com.fordflow.domain.model.VehicleStatus
import kotlinx.coroutines.flow.Flow

interface VehicleRepository {
    fun getVehicles(): Flow<List<Vehicle>>
    fun getVehicleById(id: String): Flow<Vehicle?>
    fun getVehicleStatus(vehicleId: String): Flow<VehicleStatus>
    suspend fun updateVehicleStatus(vehicleId: String, status: VehicleStatus)
    suspend fun lockVehicle(vehicleId: String): Result<Boolean>
    suspend fun unlockVehicle(vehicleId: String): Result<Boolean>
    suspend fun startClimate(vehicleId: String, temperature: Int): Result<Boolean>
    suspend fun stopClimate(vehicleId: String): Result<Boolean>
    suspend fun refreshVehicleData(vehicleId: String)
}
