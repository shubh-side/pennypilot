package com.pennypilot.transaction.service

import com.pennypilot.transaction.dto.*
import com.pennypilot.transaction.entity.Transaction
import com.pennypilot.transaction.entity.TransactionType
import com.pennypilot.transaction.kafka.TransactionEventProducer
import com.pennypilot.transaction.repository.TransactionRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.util.UUID

@Service
class TransactionService(
    private val repository: TransactionRepository,
    private val eventProducer: TransactionEventProducer
) {
    @Transactional
    fun createTransaction(userId: UUID, request: CreateTransactionRequest): TransactionDto {
        val transaction = Transaction(
            userId = userId,
            amount = request.amount,
            currency = request.currency,
            category = request.category,
            description = request.description,
            merchant = request.merchant,
            type = TransactionType.valueOf(request.type.uppercase()),
            tags = request.tags.toMutableMap()
        )

        val saved = repository.save(transaction)

        eventProducer.sendTransactionCreated(saved)

        return saved.toDto()
    }

    fun getTransaction(userId: UUID, transactionId: UUID): TransactionDto {
        val transaction = repository.findById(transactionId)
            .orElseThrow { IllegalArgumentException("Transaction not found") }
        require(transaction.userId == userId && !transaction.isDeleted) { "Transaction not found" }
        return transaction.toDto()
    }

    fun listTransactions(
        userId: UUID,
        category: String?,
        startDate: Instant?,
        endDate: Instant?,
        page: Int,
        pageSize: Int
    ): TransactionPageDto {
        val pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"))

        val result = when {
            category != null -> repository.findByUserIdAndCategoryAndIsDeletedFalse(userId, category, pageable)
            startDate != null && endDate != null -> repository.findByUserIdAndCreatedAtBetweenAndIsDeletedFalse(
                userId, startDate, endDate, pageable
            )
            else -> repository.findByUserIdAndIsDeletedFalse(userId, pageable)
        }

        return TransactionPageDto(
            transactions = result.content.map { it.toDto() },
            totalCount = result.totalElements,
            page = page,
            pageSize = pageSize,
            totalPages = result.totalPages
        )
    }

    @Transactional
    fun updateTransaction(userId: UUID, transactionId: UUID, request: UpdateTransactionRequest): TransactionDto {
        val transaction = repository.findById(transactionId)
            .orElseThrow { IllegalArgumentException("Transaction not found") }
        require(transaction.userId == userId && !transaction.isDeleted) { "Transaction not found" }

        // Create updated entity (transactions are immutable in financial systems — soft update)
        request.tags?.let { transaction.tags = it.toMutableMap() }
        transaction.updatedAt = Instant.now()

        return repository.save(transaction).toDto()
    }

    @Transactional
    fun deleteTransaction(userId: UUID, transactionId: UUID) {
        val transaction = repository.findById(transactionId)
            .orElseThrow { IllegalArgumentException("Transaction not found") }
        require(transaction.userId == userId) { "Transaction not found" }
        transaction.isDeleted = true
        transaction.updatedAt = Instant.now()
        repository.save(transaction)

        eventProducer.sendTransactionDeleted(transaction)
    }

    fun getSpendingSummary(userId: UUID, start: Instant, end: Instant): SpendingSummaryDto {
        val totalIncome = repository.getTotalByType(userId, TransactionType.INCOME, start, end)
        val totalExpense = repository.getTotalByType(userId, TransactionType.EXPENSE, start, end)

        val categorySummary = repository.getCategorySummary(userId, TransactionType.EXPENSE, start, end)
        val categories = categorySummary.map { row ->
            val category = row[0] as String
            val total = row[1] as BigDecimal
            val count = (row[2] as Long)
            val percentage = if (totalExpense > BigDecimal.ZERO) {
                total.multiply(BigDecimal(100)).divide(totalExpense, 2, RoundingMode.HALF_UP).toDouble()
            } else 0.0

            CategorySummaryDto(category, total, count, percentage)
        }

        return SpendingSummaryDto(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            net = totalIncome.subtract(totalExpense),
            categories = categories
        )
    }

    private fun Transaction.toDto() = TransactionDto(
        id = id.toString(),
        userId = userId.toString(),
        amount = amount,
        currency = currency,
        category = category,
        description = description,
        merchant = merchant,
        type = type.name,
        tags = tags,
        createdAt = createdAt.toString()
    )
}
