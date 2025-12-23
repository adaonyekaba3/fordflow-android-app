package com.fordflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AiMessage(
    val id: String,
    val content: String,
    val role: MessageRole,
    val timestamp: Long = System.currentTimeMillis(),
    val actions: List<AiAction> = emptyList(),
    val isProcessing: Boolean = false
)

@Serializable
enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM
}

@Serializable
data class AiAction(
    val type: ActionType,
    val label: String,
    val data: Map<String, String> = emptyMap()
)

@Serializable
enum class ActionType {
    NAVIGATE,
    CALL_SERVICE,
    SCHEDULE_MAINTENANCE,
    CHECK_VEHICLE_STATUS,
    FIND_GAS_STATION,
    FIND_CHARGING_STATION,
    LOCK_VEHICLE,
    UNLOCK_VEHICLE,
    START_CLIMATE,
    STOP_CLIMATE,
    SET_REMINDER,
    OPEN_SETTINGS,
    VIEW_ROUTE,
    NONE
}

@Serializable
data class VoiceCommand(
    val transcript: String,
    val confidence: Float,
    val timestamp: Long = System.currentTimeMillis(),
    val intent: CommandIntent? = null
)

@Serializable
data class CommandIntent(
    val action: ActionType,
    val parameters: Map<String, String> = emptyMap(),
    val confidence: Float
)

// Predefined quick commands for the UI
data class QuickCommand(
    val id: String,
    val label: String,
    val icon: String, // Material icon name
    val command: String,
    val action: ActionType
)

val defaultQuickCommands = listOf(
    QuickCommand(
        id = "1",
        label = "Check Status",
        icon = "DirectionsCar",
        command = "What's my vehicle status?",
        action = ActionType.CHECK_VEHICLE_STATUS
    ),
    QuickCommand(
        id = "2",
        label = "Find Gas",
        icon = "LocalGasStation",
        command = "Find the nearest gas station",
        action = ActionType.FIND_GAS_STATION
    ),
    QuickCommand(
        id = "3",
        label = "Lock Car",
        icon = "Lock",
        command = "Lock my vehicle",
        action = ActionType.LOCK_VEHICLE
    ),
    QuickCommand(
        id = "4",
        label = "Start A/C",
        icon = "AcUnit",
        command = "Start the air conditioning",
        action = ActionType.START_CLIMATE
    ),
    QuickCommand(
        id = "5",
        label = "Navigate Home",
        icon = "Home",
        command = "Navigate to home",
        action = ActionType.NAVIGATE
    ),
    QuickCommand(
        id = "6",
        label = "Maintenance",
        icon = "Build",
        command = "Show maintenance schedule",
        action = ActionType.SCHEDULE_MAINTENANCE
    )
)
