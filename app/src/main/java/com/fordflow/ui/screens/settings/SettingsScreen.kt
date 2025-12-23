package com.fordflow.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fordflow.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Settings",
                    fontWeight = FontWeight.Bold
                )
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
            // Profile Section
            ProfileCard()
            
            // Vehicle Settings
            SettingsSection(title = "Vehicle") {
                SettingsItem(
                    icon = Icons.Outlined.DirectionsCar,
                    title = "My Vehicles",
                    subtitle = "Manage your connected vehicles",
                    onClick = { }
                )
                SettingsItem(
                    icon = Icons.Outlined.Key,
                    title = "Digital Key",
                    subtitle = "Set up phone as key",
                    onClick = { }
                )
                SettingsItem(
                    icon = Icons.Outlined.LocationOn,
                    title = "Location Services",
                    subtitle = "Manage vehicle tracking",
                    onClick = { }
                )
            }
            
            // AI Settings
            SettingsSection(title = "AI Assistant") {
                var aiEnabled by remember { mutableStateOf(true) }
                var voiceEnabled by remember { mutableStateOf(true) }
                
                SettingsToggleItem(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "AI Recommendations",
                    subtitle = "Get smart driving insights",
                    checked = aiEnabled,
                    onCheckedChange = { aiEnabled = it }
                )
                SettingsToggleItem(
                    icon = Icons.Outlined.Mic,
                    title = "Voice Commands",
                    subtitle = "Control your vehicle with voice",
                    checked = voiceEnabled,
                    onCheckedChange = { voiceEnabled = it }
                )
                SettingsItem(
                    icon = Icons.Outlined.History,
                    title = "Conversation History",
                    subtitle = "View past AI interactions",
                    onClick = { }
                )
            }
            
            // Notifications
            SettingsSection(title = "Notifications") {
                var maintenanceAlerts by remember { mutableStateOf(true) }
                var trafficAlerts by remember { mutableStateOf(true) }
                var securityAlerts by remember { mutableStateOf(true) }
                
                SettingsToggleItem(
                    icon = Icons.Outlined.Build,
                    title = "Maintenance Alerts",
                    subtitle = "Service reminders and warnings",
                    checked = maintenanceAlerts,
                    onCheckedChange = { maintenanceAlerts = it }
                )
                SettingsToggleItem(
                    icon = Icons.Outlined.Traffic,
                    title = "Traffic Updates",
                    subtitle = "Real-time commute alerts",
                    checked = trafficAlerts,
                    onCheckedChange = { trafficAlerts = it }
                )
                SettingsToggleItem(
                    icon = Icons.Outlined.Security,
                    title = "Security Alerts",
                    subtitle = "Lock/unlock notifications",
                    checked = securityAlerts,
                    onCheckedChange = { securityAlerts = it }
                )
            }
            
            // App Settings
            SettingsSection(title = "App") {
                SettingsItem(
                    icon = Icons.Outlined.Palette,
                    title = "Appearance",
                    subtitle = "Theme and display settings",
                    onClick = { }
                )
                SettingsItem(
                    icon = Icons.Outlined.Language,
                    title = "Language",
                    subtitle = "English (US)",
                    onClick = { }
                )
                SettingsItem(
                    icon = Icons.Outlined.Speed,
                    title = "Units",
                    subtitle = "Miles, Fahrenheit",
                    onClick = { }
                )
            }
            
            // Support
            SettingsSection(title = "Support") {
                SettingsItem(
                    icon = Icons.Outlined.Help,
                    title = "Help Center",
                    subtitle = "FAQs and tutorials",
                    onClick = { }
                )
                SettingsItem(
                    icon = Icons.Outlined.Feedback,
                    title = "Send Feedback",
                    subtitle = "Help us improve",
                    onClick = { }
                )
                SettingsItem(
                    icon = Icons.Outlined.Info,
                    title = "About",
                    subtitle = "Version 1.0.0",
                    onClick = { }
                )
            }
            
            // Sign Out
            OutlinedButton(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "JD",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Adaobi Onyekaba",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "adaobi.onyekaba@email.com",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Text(
                    text = "FordPass Member since 2023",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                )
            }
            
            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit profile"
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
