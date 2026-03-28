package com.pennypilot.notification.service

import com.pennypilot.notification.dto.NotificationDto
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class NotificationService {
    private val log = LoggerFactory.getLogger(javaClass)

    fun sendBudgetAlert(notification: NotificationDto) {
        log.info("Budget alert for user ${notification.userId}: ${notification.type} - ${notification.message}")
        // In production: integrate with email (SendGrid free tier), push notifications, or webhooks
        // For now, log and store in Redis for frontend polling
    }

    fun sendWeeklySummary(userId: String, summary: Map<String, Any>) {
        log.info("Weekly summary for user $userId: $summary")
    }

    fun sendDailyDigest(userId: String, digest: Map<String, Any>) {
        log.info("Daily digest for user $userId: $digest")
    }
}
