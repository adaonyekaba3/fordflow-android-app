package com.fordflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class MaintenanceItem(
    val id: String,
    val vehicleId: String,
    val type: MaintenanceType,
    val status: MaintenanceStatus,
    val title: String,
    val description: String,
    val dueDate: Long? = null,
    val dueMileage: Int? = null,
    val currentMileage: Int? = null,
    val estimatedCost: Double? = null,
    val priority: MaintenancePriority,
    val serviceCenter: ServiceCenter? = null,
    val aiRecommendation: String? = null,
    val lastCompleted: Long? = null
)

@Serializable
enum class MaintenanceType {
    OIL_CHANGE,
    TIRE_ROTATION,
    BRAKE_INSPECTION,
    AIR_FILTER,
    CABIN_FILTER,
    TRANSMISSION_SERVICE,
    COOLANT_FLUSH,
    SPARK_PLUGS,
    BATTERY_CHECK,
    ALIGNMENT,
    TIRE_REPLACEMENT,
    BRAKE_PADS,
    WIPER_BLADES,
    MULTI_POINT_INSPECTION,
    RECALL,
    OTHER
}

@Serializable
enum class MaintenanceStatus {
    UPCOMING,
    DUE_SOON,
    OVERDUE,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED
}

@Serializable
enum class MaintenancePriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

@Serializable
data class ServiceCenter(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val rating: Float,
    val distance: Double, // miles
    val isFordDealer: Boolean = false,
    val availableSlots: List<ServiceSlot> = emptyList()
)

@Serializable
data class ServiceSlot(
    val date: String, // yyyy-MM-dd
    val time: String, // HH:mm
    val available: Boolean = true
)

@Serializable
data class MaintenanceHistory(
    val id: String,
    val vehicleId: String,
    val type: MaintenanceType,
    val completedDate: Long,
    val mileageAtService: Int,
    val cost: Double,
    val serviceCenter: String,
    val notes: String? = null,
    val partsReplaced: List<String> = emptyList()
)
