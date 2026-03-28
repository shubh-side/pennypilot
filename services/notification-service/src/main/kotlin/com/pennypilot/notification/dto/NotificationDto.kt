package com.pennypilot.notification.dto

data class NotificationDto(
    val userId: String,
    val type: String,
    val title: String,
    val message: String,
    val data: Map<String, Any> = emptyMap()
)

data class BudgetAlertEvent(
    val userId: String,
    val budgetId: String,
    val category: String,
    val type: String,
    val percentageUsed: Double,
    val currentSpent: Double,
    val limitAmount: Double
)
