package com.fordflow.ui.screens.commute

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.fordflow.domain.model.AlertSeverity
import com.fordflow.domain.model.TrafficCondition
import com.fordflow.ui.components.*
import com.fordflow.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommuteScreen(
    viewModel: CommuteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        TopAppBar(
            title = {
                Text(
                    text = "Commute",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = { viewModel.refreshRoute() }) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh"
                    )
                }
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add commute"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Route Overview Card
            uiState.currentRoute?.let { route ->
                RouteOverviewCard(
                    route = route,
                    optimalTime = uiState.optimalDepartureTime,
                    isCalculating = uiState.isCalculatingRoute
                )
                
                // AI Recommendation
                route.aiInsight?.let { insight ->
                    AiInsightCard(insight = insight)
                }
                
                // Traffic Alerts
                if (route.alerts.isNotEmpty()) {
                    SectionHeader(title = "Traffic Alerts")
                    route.alerts.forEach { alert ->
                        AlertCard(
                            type = alert.type.name,
                            message = alert.message,
                            severity = alert.severity
                        )
                    }
                }
            }
            
            // Map Placeholder
            MapPlaceholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            
            // Route Details
            SectionHeader(title = "Route Details")
            
            uiState.currentRoute?.let { route ->
                RouteDetailsCard(route = route)
            }
            
            // Saved Commutes
            if (uiState.commutes.size > 1) {
                SectionHeader(title = "Saved Commutes")
                uiState.commutes.forEach { commute ->
                    SavedCommuteCard(
                        commute = commute,
                        isSelected = commute.id == uiState.selectedCommute?.id,
                        onClick = { viewModel.selectCommute(commute) }
                    )
                }
            }
            
            // Start Navigation Button
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FordBlue
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Start Navigation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RouteOverviewCard(
    route: com.fordflow.domain.model.CommuteRoute,
    optimalTime: String?,
    isCalculating: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Estimated Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    
                    if (isCalculating) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .size(32.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${route.estimatedDuration}",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "min",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                }
                
                TrafficBadge(condition = route.trafficCondition)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RouteInfoItem(
                    icon = Icons.Outlined.Route,
                    label = "Distance",
                    value = "${route.estimatedDistance} mi"
                )
                RouteInfoItem(
                    icon = Icons.Outlined.Schedule,
                    label = "Leave by",
                    value = optimalTime ?: route.suggestedDepartureTime,
                    isHighlighted = true
                )
                RouteInfoItem(
                    icon = Icons.Outlined.Flag,
                    label = "Arrive by",
                    value = route.estimatedArrivalTime
                )
            }
        }
    }
}

@Composable
private fun TrafficBadge(condition: TrafficCondition) {
    val (color, label) = when (condition) {
        TrafficCondition.LIGHT -> SuccessGreen to "Light"
        TrafficCondition.MODERATE -> WarningAmber to "Moderate"
        TrafficCondition.HEAVY -> ErrorRed to "Heavy"
        TrafficCondition.SEVERE -> ErrorRed to "Severe"
    }
    
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}

@Composable
private fun RouteInfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    isHighlighted: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = if (isHighlighted) MaterialTheme.colorScheme.primary
                   else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun AlertCard(
    type: String,
    message: String,
    severity: AlertSeverity
) {
    val color = when (severity) {
        AlertSeverity.LOW -> InfoBlue
        AlertSeverity.MEDIUM -> WarningAmber
        AlertSeverity.HIGH -> ErrorRed
        AlertSeverity.CRITICAL -> ErrorRed
    }
    
    val icon = when (type) {
        "TRAFFIC" -> Icons.Default.Traffic
        "ACCIDENT" -> Icons.Default.Warning
        "CONSTRUCTION" -> Icons.Default.Construction
        "WEATHER" -> Icons.Default.WbCloudy
        else -> Icons.Default.Info
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MapPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        FordBlue.copy(alpha = 0.1f),
                        FordBlueLight.copy(alpha = 0.2f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Map,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Map View",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Integration with Google Maps SDK",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun RouteDetailsCard(route: com.fordflow.domain.model.CommuteRoute) {
    GradientCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RouteDetailRow(
                icon = Icons.Outlined.LocalGasStation,
                label = "Fuel Cost (est.)",
                value = route.fuelCost?.let { "$${String.format("%.2f", it)}" } ?: "N/A"
            )
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            RouteDetailRow(
                icon = Icons.Outlined.Toll,
                label = "Tolls",
                value = route.tolls?.let { "$${String.format("%.2f", it)}" } ?: "None"
            )
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            RouteDetailRow(
                icon = Icons.Outlined.Co2,
                label = "Carbon Footprint",
                value = "${(route.estimatedDistance * 0.4).toInt()} kg CO₂"
            )
        }
    }
}

@Composable
private fun RouteDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedCommuteCard(
    commute: com.fordflow.domain.model.Commute,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (commute.name.contains("Work", ignoreCase = true))
                        Icons.Outlined.Work else Icons.Outlined.Home,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column {
                    Text(
                        text = commute.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = commute.destination.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
