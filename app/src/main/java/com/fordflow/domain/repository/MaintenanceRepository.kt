package com.fordflow.domain.repository

import com.fordflow.domain.model.MaintenanceHistory
import com.fordflow.domain.model.MaintenanceItem
import com.fordflow.domain.model.ServiceCenter
import kotlinx.coroutines.flow.Flow

interface MaintenanceRepository {
    fun getMaintenanceItems(vehicleId: String): Flow<List<MaintenanceItem>>
    fun getUpcomingMaintenance(vehicleId: String): Flow<List<MaintenanceItem>>
    fun getOverdueMaintenance(vehicleId: String): Flow<List<MaintenanceItem>>
    fun getMaintenanceHistory(vehicleId: String): Flow<List<MaintenanceHistory>>
    
    suspend fun scheduleService(maintenanceId: String, serviceCenter: ServiceCenter, date: String, time: String): Result<Boolean>
    suspend fun markAsComplete(maintenanceId: String, cost: Double, notes: String?): Result<Boolean>
    suspend fun dismissMaintenance(maintenanceId: String)
    
    // Service centers
    suspend fun findNearbyServiceCenters(latitude: Double, longitude: Double): Result<List<ServiceCenter>>
    suspend fun getFordDealers(latitude: Double, longitude: Double): Result<List<ServiceCenter>>
}
