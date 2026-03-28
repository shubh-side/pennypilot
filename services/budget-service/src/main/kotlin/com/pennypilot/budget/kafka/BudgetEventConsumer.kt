package com.pennypilot.budget.kafka

import com.fasterxml.jackson.databind.ObjectMapper
import com.pennypilot.budget.service.BudgetService
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.util.UUID

@Component
class BudgetEventConsumer(
    private val budgetService: BudgetService,
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val objectMapper: ObjectMapper
) {
    @KafkaListener(topics = ["transaction.created"], groupId = "budget-service")
    fun onTransactionCreated(message: String) {
        val event = objectMapper.readTree(message)
        val type = event["type"]?.asText() ?: return

        if (type == "EXPENSE") {
            val userId = UUID.fromString(event["userId"].asText())
            val category = event["category"].asText()
            val amount = BigDecimal.valueOf(event["amount"].asDouble())

            val result = budgetService.checkAndUpdateBudget(userId, category, amount)

            if (result.thresholdExceeded || result.limitExceeded) {
                val notification = mapOf(
                    "userId" to userId.toString(),
                    "budgetId" to (result.budgetId ?: ""),
                    "category" to category,
                    "type" to if (result.limitExceeded) "BUDGET_EXCEEDED" else "BUDGET_WARNING",
                    "percentageUsed" to result.percentageUsed,
                    "currentSpent" to result.currentSpent,
                    "limitAmount" to result.limitAmount
                )
                kafkaTemplate.send("budget.alert", userId.toString(), objectMapper.writeValueAsString(notification))
            }
        }
    }
}
