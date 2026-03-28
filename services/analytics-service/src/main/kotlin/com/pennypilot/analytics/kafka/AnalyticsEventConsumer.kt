package com.pennypilot.analytics.kafka

import com.fasterxml.jackson.databind.ObjectMapper
import com.pennypilot.analytics.dto.TransactionEventDto
import com.pennypilot.analytics.service.AnalyticsService
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class AnalyticsEventConsumer(
    private val analyticsService: AnalyticsService,
    private val objectMapper: ObjectMapper
) {
    @KafkaListener(topics = ["transaction.created", "transaction.deleted"], groupId = "analytics-service")
    fun onTransactionEvent(message: String) {
        val event = objectMapper.readValue(message, TransactionEventDto::class.java)
        analyticsService.recordTransaction(event)
    }
}
