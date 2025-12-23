package com.fordflow.domain.repository

import com.fordflow.domain.model.Commute
import com.fordflow.domain.model.CommuteRoute
import kotlinx.coroutines.flow.Flow

interface CommuteRepository {
    fun getCommutes(): Flow<List<Commute>>
    fun getCommuteById(id: String): Flow<Commute?>
    fun getDefaultCommute(): Flow<Commute?>
    suspend fun saveCommute(commute: Commute)
    suspend fun deleteCommute(id: String)
    suspend fun setDefaultCommute(id: String)
    
    // Route calculations
    suspend fun calculateRoute(commute: Commute): Result<CommuteRoute>
    suspend fun getOptimalDepartureTime(commute: Commute): Result<String>
    fun getRouteUpdates(commuteId: String): Flow<CommuteRoute>
}
