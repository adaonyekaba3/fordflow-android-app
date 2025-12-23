package com.fordflow.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.fordflow.domain.model.FuelType
import com.fordflow.domain.model.MaintenanceStatus
import com.fordflow.domain.model.Vehicle
import com.fordflow.ui.components.*
import com.fordflow.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DashboardHeader(
            greeting = uiState.greeting,
            vehicleName = uiState.vehicle?.name ?: "My Vehicle"
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(
                visible = uiState.aiSuggestion != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                uiState.aiSuggestion?.let { suggestion ->
                    AiInsightCard(
                        insight = suggestion,
                        onDismiss = { viewModel.dismissAiSuggestion() }
                    )
                }
            }
            
            SectionHeader(title = "Vehicle Status")
            
            uiState.vehicle?.let { vehicle ->
                VehicleStatusCard(
                    vehicle = vehicle,
                    isLockLoading = uiState.isLockLoading,
                    onLockToggle = { viewModel.toggleLock() }
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isElectric = vehicle.fuelType == FuelType.ELECTRIC
                    
                    CircularProgressCard(
                        title = if (isElectric) "Battery" else "Fuel",
                        progress = vehicle.status.fuelLevel / 100f,
                        displayValue = "${vehicle.status.fuelLevel}%",
                        progressColor = when {
                            vehicle.status.fuelLevel > 50 -> BatteryGreen
                            vehicle.status.fuelLevel > 25 -> BatteryYellow
                            else -> BatteryRed
                        },
                        subtitle = "${vehicle.status.range} mi range",
                        modifier = Modifier.weight(1f)
                    )
                    
                    CircularProgressCard(
                        title = if (isElectric) "Battery Health" else "Oil Life",
                        progress = vehicle.status.oilLife / 100f,
                        displayValue = "${vehicle.status.oilLife}%",
                        progressColor = when {
                            vehicle.status.oilLife > 50 -> OilLevelGood
                            vehicle.status.oilLife > 25 -> WarningAmber
                            else -> OilLevelLow
                        },
                        subtitle = if (isElectric) "Excellent" else "Good condition",
                        modifier = Modifier.weight(1f)
                    )
                }
                
                TirePressureCard(vehicle = vehicle)
            }
            
            // Commute Section
            SectionHeader(
                title = "Today's Commute",
                action = {
                    TextButton(onClick = { }) {
                        Text("View Routes")
                    }
                }
            )
            
            uiState.currentRoute?.let { route ->
                CommuteOverviewCard(route = route)
            }
            
            // Quick Actions
            SectionHeader(title = "Quick Actions")
            
            QuickActionsRow(
                onLockClick = { viewModel.toggleLock() },
                onClimateClick = { viewModel.toggleClimate() },
                isLockLoading = uiState.isLockLoading,
                isClimateLoading = uiState.isClimateLoading,
                isLocked = uiState.vehicle?.status?.isLocked ?: true
            )
            
            // Maintenance Alerts
            if (uiState.upcomingMaintenance.isNotEmpty()) {
                SectionHeader(
                    title = "Service Alerts",
                    action = {
                        TextButton(onClick = { }) {
                            Text("View All")
                        }
                    }
                )
                
                uiState.upcomingMaintenance.forEach { item ->
                    MaintenanceAlertCard(item = item)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DashboardHeader(
    greeting: String,
    vehicleName: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        FordBlue,
                        FordBlueLight
                    )
                )
            )
            .padding(horizontal = 16.dp)
            .padding(top = 48.dp, bottom = 24.dp)
    ) {
        Column {
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = FordWhite.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = vehicleName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = FordWhite
            )
        }
        
        IconButton(
            onClick = { },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = FordWhite
            )
        }
    }
}

@Composable
private fun VehicleStatusCard(
    vehicle: Vehicle,
    isLockLoading: Boolean,
    onLockToggle: () -> Unit
) {
    GradientCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${vehicle.year} ${vehicle.model}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = vehicle.color,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format("%,d", vehicle.currentMileage)} miles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            VehicleLockButton(
                isLocked = vehicle.status.isLocked,
                isLoading = isLockLoading,
                onToggle = onLockToggle
            )
        }
        
        if (vehicle.status.location != null) {
            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = vehicle.status.location?.address ?: "Location unavailable",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TirePressureCard(vehicle: Vehicle) {
    GradientCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tire Pressure",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Recommended: ${vehicle.status.tirePressure.recommendedPsi} PSI",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val tires = vehicle.status.tirePressure
            val recommended = tires.recommendedPsi
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TirePressureIndicator(
                    label = "FL",
                    pressure = tires.frontLeft,
                    recommended = recommended
                )
                Spacer(modifier = Modifier.height(12.dp))
                TirePressureIndicator(
                    label = "RL",
                    pressure = tires.rearLeft,
                    recommended = recommended
                )
            }
            
            // Car icon placeholder
            Box(
                modifier = Modifier
                    .size(80.dp, 120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.DirectionsCar,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TirePressureIndicator(
                    label = "FR",
                    pressure = tires.frontRight,
                    recommended = recommended
                )
                Spacer(modifier = Modifier.height(12.dp))
                TirePressureIndicator(
                    label = "RR",
                    pressure = tires.rearRight,
                    recommended = recommended
                )
            }
        }
    }
}

@Composable
private fun TirePressureIndicator(
    label: String,
    pressure: Int,
    recommended: Int
) {
    val color = when {
        pressure >= recommended - 2 && pressure <= recommended + 2 -> TirePressureOk
        pressure < recommended - 2 -> TirePressureLow
        else -> WarningAmber
    }
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$pressure",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun CommuteOverviewCard(route: com.fordflow.domain.model.CommuteRoute) {
    GradientCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Work Commute",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${route.estimatedDuration} min",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${route.estimatedDistance} mi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            TrafficIndicator(condition = route.trafficCondition.name)
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Leave by",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = route.suggestedDepartureTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Arrive by",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = route.estimatedArrivalTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        
        if (route.aiInsight != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = AiPrimary
                )
                Text(
                    text = route.aiInsight,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        if (route.alerts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            route.alerts.forEach { alert ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarningAmber.copy(alpha = 0.1f))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = WarningAmber
                    )
                    Text(
                        text = alert.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onLockClick: () -> Unit,
    onClimateClick: () -> Unit,
    isLockLoading: Boolean,
    isClimateLoading: Boolean,
    isLocked: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickActionButton(
            icon = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
            label = if (isLocked) "Unlock" else "Lock",
            onClick = onLockClick,
            isLoading = isLockLoading
        )
        QuickActionButton(
            icon = Icons.Default.AcUnit,
            label = "Climate",
            onClick = onClimateClick,
            isLoading = isClimateLoading
        )
        QuickActionButton(
            icon = Icons.Default.LocalGasStation,
            label = "Find Fuel",
            onClick = { }
        )
        QuickActionButton(
            icon = Icons.Default.Navigation,
            label = "Navigate",
            onClick = { }
        )
    }
}

@Composable
private fun MaintenanceAlertCard(item: com.fordflow.domain.model.MaintenanceItem) {
    val (backgroundColor, iconColor) = when (item.status) {
        MaintenanceStatus.OVERDUE -> ErrorRed.copy(alpha = 0.1f) to ErrorRed
        MaintenanceStatus.DUE_SOON -> WarningAmber.copy(alpha = 0.1f) to WarningAmber
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.primary
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = when (item.status) {
                        MaintenanceStatus.OVERDUE -> "Overdue"
                        MaintenanceStatus.DUE_SOON -> "Due soon"
                        else -> item.description
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = iconColor
                )
            }
            if (item.estimatedCost != null && item.estimatedCost > 0) {
                Text(
                    text = "$${String.format("%.0f", item.estimatedCost)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
