package com.pennypilot.notification.kafka

import com.fasterxml.jackson.databind.ObjectMapper
import com.pennypilot.notification.dto.BudgetAlertEvent
import com.pennypilot.notification.dto.NotificationDto
import com.pennypilot.notification.service.NotificationService
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import java.text.NumberFormat
import java.util.Locale

@Component
class NotificationEventConsumer(
    private val notificationService: NotificationService,
    private val objectMapper: ObjectMapper
) {
    @KafkaListener(topics = ["budget.alert"], groupId = "notification-service")
    fun onBudgetAlert(message: String) {
        val event = objectMapper.readValue(message, BudgetAlertEvent::class.java)
        val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)

        val (title, msg) = when (event.type) {
            "BUDGET_EXCEEDED" -> "Budget Exceeded!" to
                "Your ${event.category} budget of ${currencyFormatter.format(event.limitAmount)} has been exceeded. " +
                "Current spending: ${currencyFormatter.format(event.currentSpent)}"
            "BUDGET_WARNING" -> "Budget Warning" to
                "You've used ${event.percentageUsed.toInt()}% of your ${event.category} budget. " +
                "${currencyFormatter.format(event.currentSpent)} of ${currencyFormatter.format(event.limitAmount)} spent."
            else -> return
        }

        notificationService.sendBudgetAlert(
            NotificationDto(
                userId = event.userId,
                type = event.type,
                title = title,
                message = msg,
                data = mapOf(
                    "budgetId" to event.budgetId,
                    "category" to event.category,
                    "percentageUsed" to event.percentageUsed
                )
            )
        )
    }
}
