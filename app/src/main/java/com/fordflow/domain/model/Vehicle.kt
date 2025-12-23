package com.fordflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Vehicle(
    val id: String,
    val name: String,
    val model: String,
    val year: Int,
    val imageUrl: String? = null,
    val vin: String,
    val licensePlate: String? = null,
    val color: String,
    val fuelType: FuelType = FuelType.GASOLINE,
    val currentMileage: Int = 0,
    val status: VehicleStatus = VehicleStatus()
)

@Serializable
data class VehicleStatus(
    val batteryLevel: Int = 85, // percentage for EVs, health for gas
    val fuelLevel: Int = 72, // percentage
    val tirePressure: TirePressure = TirePressure(),
    val oilLife: Int = 68, // percentage remaining
    val isLocked: Boolean = true,
    val isEngineRunning: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val location: VehicleLocation? = null,
    val range: Int = 285 // miles
)

@Serializable
data class TirePressure(
    val frontLeft: Int = 32,
    val frontRight: Int = 33,
    val rearLeft: Int = 31,
    val rearRight: Int = 32,
    val recommendedPsi: Int = 32
)

@Serializable
data class VehicleLocation(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
enum class FuelType {
    GASOLINE,
    DIESEL,
    ELECTRIC,
    HYBRID,
    PLUG_IN_HYBRID
}
