package com.fordflow.data.repository

import com.fordflow.domain.model.*
import com.fordflow.domain.repository.MaintenanceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaintenanceRepositoryImpl @Inject constructor() : MaintenanceRepository {
    
    private val _maintenanceItems = MutableStateFlow(createMockMaintenanceItems())
    private val _maintenanceHistory = MutableStateFlow(createMockHistory())
    
    override fun getMaintenanceItems(vehicleId: String): Flow<List<MaintenanceItem>> =
        _maintenanceItems.map { items -> items.filter { it.vehicleId == vehicleId } }
    
    override fun getUpcomingMaintenance(vehicleId: String): Flow<List<MaintenanceItem>> =
        _maintenanceItems.map { items ->
            items.filter { 
                it.vehicleId == vehicleId && 
                it.status in listOf(MaintenanceStatus.UPCOMING, MaintenanceStatus.DUE_SOON)
            }
        }
    
    override fun getOverdueMaintenance(vehicleId: String): Flow<List<MaintenanceItem>> =
        _maintenanceItems.map { items ->
            items.filter { it.vehicleId == vehicleId && it.status == MaintenanceStatus.OVERDUE }
        }
    
    override fun getMaintenanceHistory(vehicleId: String): Flow<List<MaintenanceHistory>> =
        _maintenanceHistory.asStateFlow()
    
    override suspend fun scheduleService(
        maintenanceId: String,
        serviceCenter: ServiceCenter,
        date: String,
        time: String
    ): Result<Boolean> {
        delay(1500)
        _maintenanceItems.value = _maintenanceItems.value.map { item ->
            if (item.id == maintenanceId) {
                item.copy(
                    status = MaintenanceStatus.SCHEDULED,
                    serviceCenter = serviceCenter
                )
            } else item
        }
        return Result.success(true)
    }
    
    override suspend fun markAsComplete(
        maintenanceId: String,
        cost: Double,
        notes: String?
    ): Result<Boolean> {
        delay(1000)
        val item = _maintenanceItems.value.find { it.id == maintenanceId }
        if (item != null) {
            // Add to history
            val historyEntry = MaintenanceHistory(
                id = "history-${System.currentTimeMillis()}",
                vehicleId = item.vehicleId,
                type = item.type,
                completedDate = System.currentTimeMillis(),
                mileageAtService = item.currentMileage ?: 0,
                cost = cost,
                serviceCenter = item.serviceCenter?.name ?: "Self Service",
                notes = notes
            )
            _maintenanceHistory.value = _maintenanceHistory.value + historyEntry
            
            // Remove from active items
            _maintenanceItems.value = _maintenanceItems.value.filter { it.id != maintenanceId }
        }
        return Result.success(true)
    }
    
    override suspend fun dismissMaintenance(maintenanceId: String) {
        _maintenanceItems.value = _maintenanceItems.value.filter { it.id != maintenanceId }
    }
    
    override suspend fun findNearbyServiceCenters(
        latitude: Double,
        longitude: Double
    ): Result<List<ServiceCenter>> {
        delay(1200)
        return Result.success(createMockServiceCenters())
    }
    
    override suspend fun getFordDealers(
        latitude: Double,
        longitude: Double
    ): Result<List<ServiceCenter>> {
        delay(1000)
        return Result.success(createMockServiceCenters().filter { it.isFordDealer })
    }
    
    private fun createMockMaintenanceItems(): List<MaintenanceItem> = listOf(
        MaintenanceItem(
            id = "maint-001",
            vehicleId = "ford-001",
            type = MaintenanceType.TIRE_ROTATION,
            status = MaintenanceStatus.DUE_SOON,
            title = "Tire Rotation",
            description = "Recommended every 5,000-7,500 miles for even wear",
            dueMileage = 15000,
            currentMileage = 12450,
            estimatedCost = 49.99,
            priority = MaintenancePriority.MEDIUM,
            aiRecommendation = "Based on your driving patterns, I recommend scheduling this within the next 2 weeks. Your front tires show slightly more wear."
        ),
        MaintenanceItem(
            id = "maint-002",
            vehicleId = "ford-001",
            type = MaintenanceType.CABIN_FILTER,
            status = MaintenanceStatus.UPCOMING,
            title = "Cabin Air Filter",
            description = "Replace for optimal air quality",
            dueMileage = 20000,
            currentMileage = 12450,
            estimatedCost = 35.00,
            priority = MaintenancePriority.LOW,
            aiRecommendation = "Your cabin filter is still in good condition. No immediate action needed."
        ),
        MaintenanceItem(
            id = "maint-003",
            vehicleId = "ford-001",
            type = MaintenanceType.BRAKE_INSPECTION,
            status = MaintenanceStatus.DUE_SOON,
            title = "Brake System Inspection",
            description = "Comprehensive brake pad, rotor, and fluid check",
            dueMileage = 13000,
            currentMileage = 12450,
            estimatedCost = 0.00, // Free inspection
            priority = MaintenancePriority.HIGH,
            aiRecommendation = "Your regenerative braking data suggests brake pads are at 72% life. Schedule a free inspection to confirm."
        ),
        MaintenanceItem(
            id = "maint-004",
            vehicleId = "ford-001",
            type = MaintenanceType.MULTI_POINT_INSPECTION,
            status = MaintenanceStatus.UPCOMING,
            title = "Annual Multi-Point Inspection",
            description = "Comprehensive vehicle health check",
            dueDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000), // 30 days
            currentMileage = 12450,
            estimatedCost = 89.99,
            priority = MaintenancePriority.MEDIUM,
            aiRecommendation = "Annual inspection coming up. I've found availability at your preferred dealer next week."
        ),
        MaintenanceItem(
            id = "maint-005",
            vehicleId = "ford-001",
            type = MaintenanceType.WIPER_BLADES,
            status = MaintenanceStatus.OVERDUE,
            title = "Wiper Blade Replacement",
            description = "Replace worn wiper blades for clear visibility",
            dueMileage = 12000,
            currentMileage = 12450,
            estimatedCost = 45.00,
            priority = MaintenancePriority.HIGH,
            aiRecommendation = "I've detected reduced wiper effectiveness during recent rainy conditions. Replacement recommended before winter."
        )
    )
    
    private fun createMockServiceCenters(): List<ServiceCenter> = listOf(
        ServiceCenter(
            id = "sc-001",
            name = "Ford of Boston",
            address = "800 Commonwealth Ave, Boston, MA",
            phone = "(617) 555-0123",
            rating = 4.7f,
            distance = 2.3,
            isFordDealer = true,
            availableSlots = listOf(
                ServiceSlot("2024-12-28", "09:00"),
                ServiceSlot("2024-12-28", "14:00"),
                ServiceSlot("2024-12-30", "10:00")
            )
        ),
        ServiceCenter(
            id = "sc-002",
            name = "AutoCare Plus",
            address = "150 Brighton Ave, Allston, MA",
            phone = "(617) 555-0456",
            rating = 4.5f,
            distance = 3.1,
            isFordDealer = false,
            availableSlots = listOf(
                ServiceSlot("2024-12-27", "08:00"),
                ServiceSlot("2024-12-27", "11:00")
            )
        ),
        ServiceCenter(
            id = "sc-003",
            name = "Expressway Ford",
            address = "1580 VFW Parkway, West Roxbury, MA",
            phone = "(617) 555-0789",
            rating = 4.8f,
            distance = 5.7,
            isFordDealer = true,
            availableSlots = listOf(
                ServiceSlot("2024-12-26", "09:00"),
                ServiceSlot("2024-12-26", "13:00"),
                ServiceSlot("2024-12-28", "08:00")
            )
        )
    )
    
    private fun createMockHistory(): List<MaintenanceHistory> = listOf(
        MaintenanceHistory(
            id = "hist-001",
            vehicleId = "ford-001",
            type = MaintenanceType.TIRE_ROTATION,
            completedDate = System.currentTimeMillis() - (90L * 24 * 60 * 60 * 1000),
            mileageAtService = 7500,
            cost = 49.99,
            serviceCenter = "Ford of Boston",
            notes = "All tires in good condition"
        ),
        MaintenanceHistory(
            id = "hist-002",
            vehicleId = "ford-001",
            type = MaintenanceType.MULTI_POINT_INSPECTION,
            completedDate = System.currentTimeMillis() - (180L * 24 * 60 * 60 * 1000),
            mileageAtService = 5000,
            cost = 0.00,
            serviceCenter = "Ford of Boston",
            notes = "First service inspection - all systems nominal"
        )
    )
}
