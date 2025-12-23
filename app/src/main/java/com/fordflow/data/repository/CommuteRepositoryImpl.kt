package com.fordflow.data.repository

import com.fordflow.domain.model.*
import com.fordflow.domain.repository.CommuteRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CommuteRepositoryImpl @Inject constructor() : CommuteRepository {
    
    private val _commutes = MutableStateFlow(listOf(createMockCommute()))
    private val _currentRoute = MutableStateFlow(createMockRoute())
    
    override fun getCommutes(): Flow<List<Commute>> = _commutes.asStateFlow()
    
    override fun getCommuteById(id: String): Flow<Commute?> =
        _commutes.map { commutes -> commutes.find { it.id == id } }
    
    override fun getDefaultCommute(): Flow<Commute?> =
        _commutes.map { commutes -> commutes.find { it.isDefault } }
    
    override suspend fun saveCommute(commute: Commute) {
        val currentCommutes = _commutes.value.toMutableList()
        val index = currentCommutes.indexOfFirst { it.id == commute.id }
        if (index >= 0) {
            currentCommutes[index] = commute
        } else {
            currentCommutes.add(commute)
        }
        _commutes.value = currentCommutes
    }
    
    override suspend fun deleteCommute(id: String) {
        _commutes.value = _commutes.value.filter { it.id != id }
    }
    
    override suspend fun setDefaultCommute(id: String) {
        _commutes.value = _commutes.value.map { commute ->
            commute.copy(isDefault = commute.id == id)
        }
    }
    
    override suspend fun calculateRoute(commute: Commute): Result<CommuteRoute> {
        delay(1500) // Simulate API call
        return Result.success(createMockRoute(commute.id))
    }
    
    override suspend fun getOptimalDepartureTime(commute: Commute): Result<String> {
        delay(800)
        // Simulate AI recommendation
        return Result.success("7:35 AM")
    }
    
    override fun getRouteUpdates(commuteId: String): Flow<CommuteRoute> =
        _currentRoute.asStateFlow()
    
    private fun createMockCommute(): Commute = Commute(
        id = "commute-001",
        name = "Work Commute",
        origin = Location(
            latitude = 42.3601,
            longitude = -71.0589,
            address = "123 Main Street, Boston, MA",
            name = "Home"
        ),
        destination = Location(
            latitude = 42.3554,
            longitude = -71.0655,
            address = "500 Boylston Street, Boston, MA",
            name = "Office"
        ),
        preferredDepartureTime = "08:00",
        preferredArrivalTime = "08:45",
        isDefault = true
    )
    
    private fun createMockRoute(commuteId: String = "commute-001"): CommuteRoute {
        val trafficConditions = listOf(
            TrafficCondition.LIGHT,
            TrafficCondition.MODERATE,
            TrafficCondition.HEAVY
        )
        val traffic = trafficConditions[Random.nextInt(3)]
        
        val baseDuration = when (traffic) {
            TrafficCondition.LIGHT -> 22
            TrafficCondition.MODERATE -> 28
            TrafficCondition.HEAVY -> 38
            TrafficCondition.SEVERE -> 52
        }
        
        return CommuteRoute(
            id = "route-${System.currentTimeMillis()}",
            commuteId = commuteId,
            estimatedDuration = baseDuration + Random.nextInt(-3, 4),
            estimatedDistance = 8.4,
            trafficCondition = traffic,
            suggestedDepartureTime = "7:35 AM",
            estimatedArrivalTime = "8:${(35 + baseDuration) % 60} AM",
            alerts = if (traffic == TrafficCondition.HEAVY) {
                listOf(
                    RouteAlert(
                        type = AlertType.TRAFFIC,
                        message = "Heavy traffic on I-93 South near Exit 18",
                        severity = AlertSeverity.MEDIUM
                    )
                )
            } else emptyList(),
            aiInsight = when (traffic) {
                TrafficCondition.LIGHT -> "Great time to leave! Traffic is lighter than usual."
                TrafficCondition.MODERATE -> "Consider leaving 5 minutes early to avoid building traffic."
                TrafficCondition.HEAVY -> "I recommend taking the alternate route via Surface Road to save 8 minutes."
                TrafficCondition.SEVERE -> "Significant delays expected. Consider delaying departure by 30 minutes."
            }
        )
    }
}
