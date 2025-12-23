package com.fordflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Commute(
    val id: String,
    val name: String,
    val origin: Location,
    val destination: Location,
    val preferredDepartureTime: String, // HH:mm format
    val preferredArrivalTime: String? = null,
    val daysActive: List<DayOfWeek> = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    ),
    val isDefault: Boolean = false
)

@Serializable
data class Location(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val name: String? = null,
    val placeId: String? = null
)

@Serializable
enum class DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}

@Serializable
data class CommuteRoute(
    val id: String,
    val commuteId: String,
    val estimatedDuration: Int, // minutes
    val estimatedDistance: Double, // miles
    val trafficCondition: TrafficCondition,
    val suggestedDepartureTime: String,
    val estimatedArrivalTime: String,
    val waypoints: List<RouteWaypoint> = emptyList(),
    val alerts: List<RouteAlert> = emptyList(),
    val fuelCost: Double? = null,
    val tolls: Double? = null,
    val aiInsight: String? = null
)

@Serializable
data class RouteWaypoint(
    val latitude: Double,
    val longitude: Double,
    val instruction: String? = null
)

@Serializable
data class RouteAlert(
    val type: AlertType,
    val message: String,
    val severity: AlertSeverity,
    val location: Location? = null
)

@Serializable
enum class TrafficCondition {
    LIGHT,
    MODERATE,
    HEAVY,
    SEVERE
}

@Serializable
enum class AlertType {
    TRAFFIC,
    ACCIDENT,
    CONSTRUCTION,
    WEATHER,
    ROAD_CLOSURE,
    POLICE,
    HAZARD
}

@Serializable
enum class AlertSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
