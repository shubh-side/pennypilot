package com.pennypilot.transaction.kafka

import com.pennypilot.transaction.entity.Transaction
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import com.fasterxml.jackson.databind.ObjectMapper

@Component
class TransactionEventProducer(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val objectMapper: ObjectMapper
) {
    companion object {
        const val TOPIC_TRANSACTION_CREATED = "transaction.created"
        const val TOPIC_TRANSACTION_DELETED = "transaction.deleted"
    }

    fun sendTransactionCreated(transaction: Transaction) {
        val event = TransactionEvent(
            eventType = "CREATED",
            transactionId = transaction.id.toString(),
            userId = transaction.userId.toString(),
            amount = transaction.amount.toDouble(),
            currency = transaction.currency,
            category = transaction.category,
            type = transaction.type.name,
            createdAt = transaction.createdAt.toString()
        )
        kafkaTemplate.send(TOPIC_TRANSACTION_CREATED, transaction.userId.toString(), objectMapper.writeValueAsString(event))
    }

    fun sendTransactionDeleted(transaction: Transaction) {
        val event = TransactionEvent(
            eventType = "DELETED",
            transactionId = transaction.id.toString(),
            userId = transaction.userId.toString(),
            amount = transaction.amount.toDouble(),
            currency = transaction.currency,
            category = transaction.category,
            type = transaction.type.name,
            createdAt = transaction.createdAt.toString()
        )
        kafkaTemplate.send(TOPIC_TRANSACTION_DELETED, transaction.userId.toString(), objectMapper.writeValueAsString(event))
    }
}

data class TransactionEvent(
    val eventType: String,
    val transactionId: String,
    val userId: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val type: String,
    val createdAt: String
)
